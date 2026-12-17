package com.example.usgandroidapp;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.WindowManager;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Device-side deterministic RAW replay audit.
 *
 * <p>Launch with adb extras: replay_path, model_asset, run_label, frame_step. The raw MP4
 * decoder bitmap is hashed, optionally saved, and passed to YOLO before a copy reaches the
 * presentation view. MediaProjection is not requested or constructed in this Activity.</p>
 */
public final class ReplayActivity extends Activity {
    private static final String TAG = "ReplayAudit";
    private static final float ROI_WIDTH_RATIO = 0.60f;
    private static final float ROI_HEIGHT_RATIO = 0.45f;
    private static final float ROI_TOP_RATIO = 0.07f;

    private ReplayDisplayView displayView;
    private RecordedVideoFrameSource frameSource;
    private YoloDetector detector;
    private PrintWriter csv;
    private File outputDir;
    private String runLabel;
    private String modelAsset;
    private int completedCount;
    private int detectionCount;
    private long replayStartNs;
    private long lastCompletionNs;
    private boolean previousHadDetection;
    private boolean audit01Saved;
    private boolean audit02Saved;
    private boolean audit03Saved;
    private volatile boolean finished;
    private AntiBlinkStateMachine antiBlink;
    private AntiBlinkStateMachine.State previousState = AntiBlinkStateMachine.State.SEARCH;
    private final AtomicInteger decodedFrames = new AtomicInteger();
    private final AtomicInteger inferenceSubmitted = new AtomicInteger();
    private final AtomicInteger inferenceCompleted = new AtomicInteger();
    private final AtomicInteger candidateResults = new AtomicInteger();
    private final AtomicInteger temporalStateUpdates = new AtomicInteger();
    private final AtomicInteger telemetryRowsCreated = new AtomicInteger();
    private final AtomicInteger telemetryRowsPersisted = new AtomicInteger();
    private final AtomicInteger overlayUpdates = new AtomicInteger();
    private final Object telemetryLock = new Object();
    private boolean telemetryClosed;
    private boolean smokeMode;
    private int targetInferences;
    private long smokeDeadlineMs;
    private android.os.Handler validationHandler;
    private Runnable validationStopTask;
    private volatile boolean headToHeadCancelled = false;
    private volatile RecordedVideoFrameSource activeH2HSource = null;

    private static final class FrameEvalRecord {
        int frameIndex;
        double videoTimestampMs;
        String frameSha256;
        boolean detPresent;
        float confidence;
        float left, top, right, bottom;
        long[] protoMaskBits;
        String stateBefore;
        String stateAfter;
        boolean visible;
        boolean depthValid;
        double displayedDepthMm;
        double freshIntervalMs;
        double preprocessMs;
        double inferenceMs;
        double postprocessMs;
        double maskDecodeMs;
        double totalLatencyMs;
    }

    private static final class PassRunOutcome {
        String modelPath;
        double loadMs;
        double probeMs;
        String coordScaleResolved;
        List<FrameEvalRecord> records = new ArrayList<>();
    }

    private static YoloDetector.CoordScale parseCoordScale(String raw) {
        if (raw == null || raw.trim().isEmpty()) return YoloDetector.CoordScale.AUTO_ON_LOAD;
        String s = raw.trim().toUpperCase(Locale.US);
        if ("NORMALIZED".equals(s) || "NORMALIZED_0_1".equals(s) || "NORM".equals(s)) {
            return YoloDetector.CoordScale.NORMALIZED_0_1;
        }
        if ("PIXEL".equals(s) || "PIXEL_320".equals(s) || "PIXEL_INPUT_SIZE".equals(s)) {
            return YoloDetector.CoordScale.PIXEL_INPUT_SIZE;
        }
        return YoloDetector.CoordScale.AUTO_ON_LOAD;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        displayView = new ReplayDisplayView(this);
        setContentView(displayView);

        String replayPath = getIntent().getStringExtra("replay_path");
        String modelExtra = getIntent().getStringExtra("model_asset");
        String modelPreset = getIntent().getStringExtra("model_preset");
        String coordScaleExtra = getIntent().getStringExtra("coord_scale");
        YoloDetector.CoordScale requestedScale = parseCoordScale(coordScaleExtra);
        boolean headToHead = getIntent().getBooleanExtra("head_to_head", false);
        String candidateExtra = getIntent().getStringExtra("candidate_model_asset");

        if (modelExtra != null && !modelExtra.trim().isEmpty()) {
            modelAsset = YoloDetector.resolveModelAsset(modelExtra);
        } else if (modelPreset != null && !modelPreset.trim().isEmpty()) {
            modelAsset = YoloDetector.resolveModelAsset(modelPreset);
        } else {
            modelAsset = YoloDetector.DEFAULT_MODEL_PATH;
        }
        runLabel = getIntent().getStringExtra("run_label");
        int frameStep = getIntent().getIntExtra("frame_step", 10);
        smokeMode = getIntent().getBooleanExtra("temporal_smoke", false);
        targetInferences = Math.max(1, getIntent().getIntExtra("target_inferences", 20));
        int validationDurationSec = getIntent().getIntExtra("validation_duration_sec", 0);
        int maxFramesExtra = getIntent().getIntExtra("max_frames", 0);
        if (runLabel == null || runLabel.trim().isEmpty()) {
            runLabel = headToHead ? "head_to_head_replay" : "raw_replay";
        }

        if (headToHead) {
            final String candModel = (candidateExtra != null && !candidateExtra.trim().isEmpty())
                    ? YoloDetector.resolveModelAsset(candidateExtra)
                    : YoloDetector.CANDIDATE_MODEL_PATH;
            new Thread(() -> runSequentialTwoPassHeadToHead(
                    replayPath, YoloDetector.DEFAULT_MODEL_PATH, candModel,
                    frameStep, smokeMode ? targetInferences : maxFramesExtra,
                    validationDurationSec, requestedScale),
                    "ReplayHeadToHeadOrchestrator").start();
            return;
        }

        try {
            if (replayPath == null || !new File(replayPath).isFile()) {
                throw new IllegalArgumentException("Replay file not found: " + replayPath);
            }
            File root = new File(getExternalFilesDir(null), "replay_results");
            outputDir = new File(root, safeName(runLabel));
            if (!outputDir.exists() && !outputDir.mkdirs()) {
                throw new IllegalStateException("Cannot create " + outputDir);
            }
            File telemetryFile = new File(outputDir, "full_temporal_state_events.csv");
            csv = new PrintWriter(new FileWriter(telemetryFile, false));
            csv.println("event_type,run_label,model,frame_index,video_timestamp_ms,frame_sha256,"
                    + "completion_elapsed_ms,fresh_inference_interval_ms,"
                    + "detection_present,confidence,left,top,right,bottom,mask_present,"
                    + "mask_foreground_ratio,preprocess_ms,inference_ms,postprocess_ms,"
                    + "mask_decode_ms,total_latency_ms,candidate_accepted,state_before,state_after,"
                    + "time_since_last_accepted_ms,coast_age_ms,overlay_visible,bbox_visible,"
                    + "authoritative_mask_present,depth_valid,displayed_depth_mm");
            writeSessionMarker("SESSION_START", replayPath, rawResolutionUnknown());
            csv.flush();
            Log.i(TAG, "TEMPORAL_CSV_PATH=" + telemetryFile.getAbsolutePath());

            YoloDetector.RuntimeConfig config = new YoloDetector.RuntimeConfig();
            config.modelPath = modelAsset;
            config.numThreads = 4;
            config.useXnnpack = false;
            config.enableGpu = false;
            config.enableNnapi = false;
            config.coordScale = requestedScale;
            detector = new YoloDetector(this, config);
            antiBlink = new AntiBlinkStateMachine(VeinDetectionService.MINIMAL_COAST_MS);
            frameSource = new RecordedVideoFrameSource(replayPath, frameStep);
            if (validationDurationSec > 0) {
                validationHandler = new android.os.Handler(getMainLooper());
                final int duration = validationDurationSec;
                validationStopTask = () -> {
                    if (!finished) {
                        Log.i(TAG, "VALIDATION_DURATION_REACHED seconds=" + duration);
                        if (frameSource != null) frameSource.stop();
                        complete();
                    }
                };
                validationHandler.postDelayed(validationStopTask, duration * 1000L);
            }
            if (smokeMode) {
                smokeDeadlineMs = SystemClock.uptimeMillis() + 45_000L;
                new android.os.Handler(getMainLooper()).postDelayed(() -> {
                    if (!finished && inferenceCompleted.get() < targetInferences) {
                        Log.e(TAG, "TEMPORAL_VALIDATION hard timeout completed=" + inferenceCompleted.get());
                        fail(new IllegalStateException("temporal smoke hard timeout"));
                    }
                }, 45_000L);
            }
            replayStartNs = SystemClock.elapsedRealtimeNanos();
            lastCompletionNs = 0L;
            Log.i(TAG, "START label=" + runLabel + " model=" + modelAsset
                    + " source=" + frameSource.getName());
            frameSource.start(sourceListener);
        } catch (Throwable error) {
            fail(error);
        }
    }

    private final FrameSource.Listener sourceListener = new FrameSource.Listener() {
        @Override
        public void onFrame(FrameSource.Frame sourceFrame) {
            processFrame(sourceFrame);
        }

        @Override
        public void onCompleted() {
            if (smokeMode && inferenceCompleted.get() < targetInferences) {
                fail(new IllegalStateException("temporal smoke source completed before target: "
                        + inferenceCompleted.get() + "/" + targetInferences));
            } else {
                complete();
            }
        }

        @Override
        public void onError(Throwable error) {
            fail(error);
        }
    };

    private void processFrame(FrameSource.Frame sourceFrame) {
        Bitmap raw = sourceFrame.bitmap;
        try {
            decodedFrames.incrementAndGet();
            String hash = sha256(raw);
            boolean overlayVisibleBeforeInference = previousHadDetection;
            boolean hudVisibleBeforeInference = audit02Saved;

            if (!audit01Saved) {
                saveAudit(raw, "replay_model_input_01.png", sourceFrame,
                        false, false, "before any detection");
                audit01Saved = true;
            } else if (!audit02Saved && overlayVisibleBeforeInference) {
                saveAudit(raw, "replay_model_input_02.png", sourceFrame,
                        true, false, "bbox and mask visible in presentation layer");
                audit02Saved = true;
            } else if (!audit03Saved && overlayVisibleBeforeInference && audit02Saved) {
                saveAudit(raw, "replay_model_input_03.png", sourceFrame,
                        true, true, "bbox, mask, and HUD visible in presentation layer");
                audit03Saved = true;
            }

            int width = raw.getWidth();
            int height = raw.getHeight();
            int roiW = Math.max(1, (int) (width * ROI_WIDTH_RATIO));
            int roiH = Math.max(1, (int) (height * ROI_HEIGHT_RATIO));
            int roiL = (width - roiW) / 2;
            int roiT = (int) (height * ROI_TOP_RATIO);

            YoloDetector.StageTimings timings = new YoloDetector.StageTimings();
            inferenceSubmitted.incrementAndGet();
            long totalStart = SystemClock.elapsedRealtimeNanos();
            List<YoloDetector.Detection> results = detector.detect(raw, roiL, roiT,
                    roiW, roiH, timings, sourceFrame.captureTimestampNs);
            long totalNs = SystemClock.elapsedRealtimeNanos() - totalStart;
            long completionNs = SystemClock.elapsedRealtimeNanos();
            inferenceCompleted.incrementAndGet();
            double completionElapsedMs = (completionNs - replayStartNs) / 1_000_000.0;
            double freshIntervalMs = lastCompletionNs == 0L
                    ? 0.0 : (completionNs - lastCompletionNs) / 1_000_000.0;
            lastCompletionNs = completionNs;

            YoloDetector.Detection best = highestConfidence(results);
            if (best != null) candidateResults.incrementAndGet();
            recycleUnselectedMasks(results, best);
            boolean present = best != null;
            completedCount++;
            if (present) detectionCount++;

            AntiBlinkStateMachine.State stateBefore = previousState;
            AntiBlinkStateMachine.Snapshot snapshot = antiBlink.onFreshInference(best, completionNs);
            temporalStateUpdates.incrementAndGet();
            previousState = snapshot.state;

            writeCsv(sourceFrame, hash, best, timings, totalNs,
                    completionElapsedMs, freshIntervalMs, stateBefore, snapshot);
            previousHadDetection = snapshot.isVisible();
            overlayUpdates.incrementAndGet();

            Bitmap displayFrame = raw.copy(Bitmap.Config.ARGB_8888, false);
            YoloDetector.Detection displayDetection = copyForDisplay(snapshot.isVisible()
                    ? snapshot.authoritativeDetection : null);
            boolean hud = audit02Saved;
            runOnUiThread(() -> displayView.setPresentation(displayFrame, displayDetection,
                    hud, sourceFrame.frameIndex, sourceFrame.mediaTimestampUs));

            if (best != null && best.maskBitmap != null && !best.maskBitmap.isRecycled()) {
                best.maskBitmap.recycle();
            }
            if (completedCount % 25 == 0) {
                synchronized (telemetryLock) { csv.flush(); telemetryRowsPersisted.set(telemetryRowsCreated.get()); }
                Log.i(TAG, "PROGRESS label=" + runLabel + " completed=" + completedCount
                        + " detections=" + detectionCount);
            }
            if (smokeMode && inferenceCompleted.get() >= targetInferences) {
                frameSource.stop();
                complete();
            }
        } catch (Throwable error) {
            fail(error);
        } finally {
            if (raw != null && !raw.isRecycled()) raw.recycle();
        }
    }

    private static YoloDetector.Detection highestConfidence(List<YoloDetector.Detection> list) {
        if (list == null || list.isEmpty()) return null;
        return Collections.max(list, Comparator.comparingDouble(d -> d.confidence));
    }

    private static void recycleUnselectedMasks(List<YoloDetector.Detection> list,
                                               YoloDetector.Detection selected) {
        if (list == null) return;
        for (YoloDetector.Detection item : list) {
            if (item != selected && item.maskBitmap != null && !item.maskBitmap.isRecycled()) {
                item.maskBitmap.recycle();
            }
        }
    }

    private void writeCsv(FrameSource.Frame frame, String hash, YoloDetector.Detection det,
                          YoloDetector.StageTimings t, long totalNs,
                          double completionElapsedMs, double freshIntervalMs,
                          AntiBlinkStateMachine.State stateBefore,
                          AntiBlinkStateMachine.Snapshot snapshot) {
        boolean present = det != null;
        YoloDetector.Detection authoritative = snapshot.authoritativeDetection;
        boolean visible = snapshot.isVisible();
        double depth = authoritative != null && authoritative.depthValid
                ? authoritative.depthMm : Double.NaN;
        synchronized (telemetryLock) {
        csv.printf(Locale.US,
                "INFERENCE,%s,%s,%d,%.3f,%s,%.3f,%.3f,%s,%.6f,%.3f,%.3f,%.3f,%.3f,%s,%.6f,"
                        + "%.3f,%.3f,%.3f,%.3f,%.3f,%s,%s,%s,%.3f,%.3f,%s,%s,%s,%s,%.3f%n",
                runLabel, modelAsset, frame.frameIndex, frame.mediaTimestampUs / 1000.0,
                hash, completionElapsedMs, freshIntervalMs,
                Boolean.toString(present), present ? det.confidence : 0f,
                present ? det.left : 0f, present ? det.top : 0f,
                present ? det.right : 0f, present ? det.bottom : 0f,
                Boolean.toString(present && det.maskBitmap != null), maskRatio(det),
                nsToMs(t.preprocessNs), nsToMs(t.inferenceNs), nsToMs(t.postprocessNs),
                nsToMs(t.maskDecodeNs), nsToMs(totalNs), Boolean.toString(present),
                stateBefore.name(), snapshot.state.name(), snapshot.ageMs, snapshot.ageMs,
                Boolean.toString(visible), Boolean.toString(visible),
                Boolean.toString(visible && authoritative != null && authoritative.maskBitmap != null),
                Boolean.toString(authoritative != null && authoritative.depthValid), depth);
        telemetryRowsCreated.incrementAndGet();
        if (smokeMode) { csv.flush(); telemetryRowsPersisted.set(telemetryRowsCreated.get()); }
        }
    }

    private String rawResolutionUnknown() { return "unknown_until_first_frame"; }

    private void writeSessionMarker(String marker, String source, String resolution) {
        synchronized (telemetryLock) {
            if (csv == null || telemetryClosed) return;
            csv.printf(Locale.US, "%s,%s,%s,,,,,,,,,,,,,,,,,,,,,,%s,%d,%d,%d,%d,%d,%d,%d,%s%n",
                    marker, runLabel, modelAsset, source, System.currentTimeMillis(),
                    decodedFrames.get(), inferenceSubmitted.get(), inferenceCompleted.get(),
                    temporalStateUpdates.get(), telemetryRowsCreated.get(),
                    telemetryRowsPersisted.get(), overlayUpdates.get(), resolution);
            csv.flush();
        }
    }

    private void logCounters(String reason) {
        Log.i(TAG, "TEMPORAL_VALIDATION reason=" + reason
                + " decoded=" + decodedFrames.get()
                + " submitted=" + inferenceSubmitted.get()
                + " completed=" + inferenceCompleted.get()
                + " candidate=" + candidateResults.get()
                + " state=" + temporalStateUpdates.get()
                + " created=" + telemetryRowsCreated.get()
                + " persisted=" + telemetryRowsPersisted.get()
                + " overlay=" + overlayUpdates.get());
    }

    private static double maskRatio(YoloDetector.Detection det) {
        if (det == null || det.maskBitmap == null || det.maskBitmap.isRecycled()) return 0.0;
        Bitmap mask = det.maskBitmap;
        int[] pixels = new int[mask.getWidth() * mask.getHeight()];
        mask.getPixels(pixels, 0, mask.getWidth(), 0, 0, mask.getWidth(), mask.getHeight());
        int foreground = 0;
        for (int pixel : pixels) if ((pixel >>> 24) != 0) foreground++;
        return pixels.length == 0 ? 0.0 : (double) foreground / pixels.length;
    }

    private static YoloDetector.Detection copyForDisplay(YoloDetector.Detection src) {
        if (src == null) return null;
        YoloDetector.Detection dst = new YoloDetector.Detection();
        dst.left = src.left; dst.top = src.top; dst.right = src.right; dst.bottom = src.bottom;
        dst.cx = src.cx; dst.cy = src.cy; dst.confidence = src.confidence;
        if (src.maskBitmap != null && !src.maskBitmap.isRecycled()) {
            dst.maskBitmap = src.maskBitmap.copy(Bitmap.Config.ARGB_8888, false);
        }
        return dst;
    }

    private void saveAudit(Bitmap raw, String fileName, FrameSource.Frame frame,
                           boolean overlayVisible, boolean hudVisible, String context)
            throws Exception {
        File output = new File(outputDir, fileName);
        try (FileOutputStream stream = new FileOutputStream(output)) {
            if (!raw.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                throw new IllegalStateException("PNG encode failed for " + output);
            }
        }
        File contextFile = new File(outputDir, "replay_model_input_context.csv");
        boolean writeHeader = !contextFile.exists();
        try (PrintWriter out = new PrintWriter(new FileWriter(contextFile, true))) {
            if (writeHeader) {
                out.println("file,frame_index,video_timestamp_ms,overlay_visible,hud_visible,context");
            }
            out.printf(Locale.US, "%s,%d,%.3f,%s,%s,%s%n", fileName, frame.frameIndex,
                    frame.mediaTimestampUs / 1000.0, overlayVisible, hudVisible, context);
        }
        Log.i(TAG, "AUDIT_SAVED " + output.getAbsolutePath());
    }

    private static String sha256(Bitmap bitmap) throws Exception {
        ByteBuffer pixels = ByteBuffer.allocate(bitmap.getRowBytes() * bitmap.getHeight());
        bitmap.copyPixelsToBuffer(pixels);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] value = digest.digest(pixels.array());
        StringBuilder result = new StringBuilder(value.length * 2);
        for (byte b : value) result.append(String.format(Locale.US, "%02x", b & 0xff));
        return result.toString();
    }

    private synchronized void complete() {
        if (finished) return;
        finished = true;
        if (validationHandler != null && validationStopTask != null) {
            validationHandler.removeCallbacks(validationStopTask);
        }
        double loadMsSnapshot = detector != null ? detector.getModelLoadMs() : Double.NaN;
        double probeMsSnapshot = detector != null ? detector.getCoordProbeMs() : Double.NaN;
        String scaleSnapshot = detector != null
                ? (detector.isCoordsNormalized() ? "NORMALIZED_0_1" : "PIXEL_320") : "UNKNOWN";
        writeSessionMarker("SESSION_END", "", "");
        logCounters("normal_completion");
        closeResources(false);
        try {
            JSONObject summary = new JSONObject();
            summary.put("status", "complete");
            summary.put("run_label", runLabel);
            summary.put("model", modelAsset);
            summary.put("coord_scale", scaleSnapshot);
            summary.put("model_load_ms", loadMsSnapshot);
            summary.put("coord_probe_ms", probeMsSnapshot);
            summary.put("frame_source", "RecordedVideoFrameSource");
            summary.put("media_projection_used", false);
            summary.put("completed_inferences", completedCount);
            summary.put("detections", detectionCount);
            summary.put("audit_samples", (audit01Saved ? 1 : 0) + (audit02Saved ? 1 : 0)
                    + (audit03Saved ? 1 : 0));
            try (PrintWriter out = new PrintWriter(new FileWriter(
                    new File(outputDir, "run_summary.json"), false))) {
                out.println(summary.toString(2));
            }
        } catch (Exception error) {
            Log.e(TAG, "Cannot save summary", error);
        }
        Log.i(TAG, "REPLAY_AUDIT_COMPLETE label=" + runLabel + " output=" + outputDir);
        runOnUiThread(() -> displayView.postDelayed(this::finish, 800L));
    }

    private synchronized void fail(Throwable error) {
        if (finished) return;
        finished = true;
        Log.e(TAG, "REPLAY_AUDIT_FAILED label=" + runLabel, error);
        if (outputDir != null) {
            try (PrintWriter out = new PrintWriter(new FileWriter(
                    new File(outputDir, "run_error.txt"), false))) {
                error.printStackTrace(out);
            } catch (Exception ignored) {}
        }
        writeSessionMarker("SESSION_END", "", "");
        logCounters("failure");
        closeResources(true);
        runOnUiThread(this::finish);
    }

    private void closeResources(boolean stopSource) {
        if (stopSource && frameSource != null) frameSource.stop();
        synchronized (telemetryLock) {
            if (!telemetryClosed && csv != null) {
                csv.flush();
                telemetryRowsPersisted.set(telemetryRowsCreated.get());
                csv.close();
                csv = null;
                telemetryClosed = true;
            }
        }
        if (detector != null) { detector.close(); detector = null; }
    }

    @Override
    protected void onDestroy() {
        headToHeadCancelled = true;
        RecordedVideoFrameSource h2hSrc = activeH2HSource;
        if (h2hSrc != null) {
            try { h2hSrc.stop(); } catch (Exception ignored) {}
        }
        if (frameSource != null) frameSource.stop();
        closeResources(false);
        if (displayView != null) displayView.release();
        super.onDestroy();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEQUENTIAL 2-PASS HEAD-TO-HEAD REPLAY (PASS 1 BASELINE -> PASS 2 CANDIDATE)
    // ─────────────────────────────────────────────────────────────────────────

    private void runSequentialTwoPassHeadToHead(String replayPath,
                                                String baseModelPath,
                                                String candModelPath,
                                                int frameStep,
                                                int maxFramesLimit,
                                                int pass1DurationSec,
                                                YoloDetector.CoordScale coordScale) {
        try {
            if (replayPath == null || !new File(replayPath).isFile()) {
                throw new IllegalArgumentException("Replay file not found: " + replayPath);
            }
            File root = new File(getExternalFilesDir(null), "replay_results");
            outputDir = new File(root, safeName(runLabel));
            if (!outputDir.exists() && !outputDir.mkdirs()) {
                throw new IllegalStateException("Cannot create " + outputDir);
            }

            Log.i(TAG, "HEAD_TO_HEAD_START label=" + runLabel
                    + " mode=SEQUENTIAL_TWO_PASS"
                    + " baseline=" + baseModelPath
                    + " candidate=" + candModelPath
                    + " step=" + frameStep);

            // PASS 1: Baseline berjalan penuh sendirian agar interval fresh inference & COAST 344ms autentik
            File pass1Dir = new File(outputDir, "pass1_baseline");
            PassRunOutcome pass1 = executeSequentialPass(
                    "pass1_baseline", pass1Dir, replayPath, baseModelPath,
                    frameStep, maxFramesLimit, pass1DurationSec, coordScale);
            if (headToHeadCancelled) return;
            if (pass1.records.isEmpty()) {
                throw new IllegalStateException("Pass 1 (baseline) produced 0 frames");
            }

            // Jeda singkat antar-pass untuk pelepasan memori & stabilisasi termal sebelum Pass 2
            try { Thread.sleep(1500L); } catch (InterruptedException ignored) {}
            if (headToHeadCancelled) return;

            // PASS 2: Kandidat berjalan penuh sendirian pada jumlah & urutan frame_index yang persis sama
            File pass2Dir = new File(outputDir, "pass2_candidate");
            PassRunOutcome pass2 = executeSequentialPass(
                    "pass2_candidate", pass2Dir, replayPath, candModelPath,
                    frameStep, pass1.records.size(), 0, coordScale);
            if (headToHeadCancelled) return;

            writeHeadToHeadComparison(outputDir, replayPath, frameStep, pass1, pass2);

            finished = true;
            Log.i(TAG, "REPLAY_AUDIT_COMPLETE label=" + runLabel + " output=" + outputDir);
            runOnUiThread(() -> displayView.postDelayed(this::finish, 800L));
        } catch (Throwable error) {
            Log.e(TAG, "HEAD_TO_HEAD_REPLAY_FAILED label=" + runLabel, error);
            if (outputDir != null) {
                try (PrintWriter out = new PrintWriter(new FileWriter(
                        new File(outputDir, "run_error.txt"), false))) {
                    error.printStackTrace(out);
                } catch (Exception ignored) {}
            }
            runOnUiThread(this::finish);
        }
    }

    private PassRunOutcome executeSequentialPass(String passTag,
                                                 File passDir,
                                                 String replayPath,
                                                 String passModelAsset,
                                                 int frameStep,
                                                 int maxFrames,
                                                 int durationLimitSec,
                                                 YoloDetector.CoordScale coordScale) throws Exception {
        if (!passDir.exists() && !passDir.mkdirs()) {
            throw new IllegalStateException("Cannot create pass dir: " + passDir);
        }
        PassRunOutcome outcome = new PassRunOutcome();
        outcome.modelPath = passModelAsset;

        File telemetryFile = new File(passDir, "full_temporal_state_events.csv");
        YoloDetector.RuntimeConfig cfg = new YoloDetector.RuntimeConfig(
                passModelAsset, 4, false, false, false, coordScale);

        YoloDetector passDetector = null;
        PrintWriter passCsv = null;
        RecordedVideoFrameSource src = null;
        final Throwable[] workerError = new Throwable[1];

        try {
            passDetector = new YoloDetector(this, cfg);
            outcome.loadMs = passDetector.getModelLoadMs();
            outcome.probeMs = passDetector.getCoordProbeMs();
            outcome.coordScaleResolved = passDetector.isCoordsNormalized() ? "NORMALIZED_0_1" : "PIXEL_320";

            final AntiBlinkStateMachine passAntiBlink =
                    new AntiBlinkStateMachine(VeinDetectionService.MINIMAL_COAST_MS);
            final AntiBlinkStateMachine.State[] prevState =
                    new AntiBlinkStateMachine.State[]{AntiBlinkStateMachine.State.SEARCH};

            passCsv = new PrintWriter(new FileWriter(telemetryFile, false));
            passCsv.println("event_type,run_label,model,frame_index,video_timestamp_ms,frame_sha256,"
                    + "completion_elapsed_ms,fresh_inference_interval_ms,"
                    + "detection_present,confidence,left,top,right,bottom,mask_present,"
                    + "mask_foreground_ratio,preprocess_ms,inference_ms,postprocess_ms,"
                    + "mask_decode_ms,total_latency_ms,candidate_accepted,state_before,state_after,"
                    + "time_since_last_accepted_ms,coast_age_ms,overlay_visible,bbox_visible,"
                    + "authoritative_mask_present,depth_valid,displayed_depth_mm");
            final String passLabel = runLabel + "_" + passTag;
            passCsv.printf(Locale.US,
                    "SESSION_START,%s,%s,,,,,,,,,,,,,,,,,,,,,,%s,%d,0,0,0,0,0,0,0,unknown_until_first_frame%n",
                    passLabel, passModelAsset, replayPath, System.currentTimeMillis());
            passCsv.flush();

            final YoloDetector detRef = passDetector;
            final PrintWriter csvRef = passCsv;
            final RecordedVideoFrameSource passSource = new RecordedVideoFrameSource(replayPath, frameStep);
            src = passSource;
            activeH2HSource = passSource;

            final CountDownLatch doneLatch = new CountDownLatch(1);
            final AtomicBoolean passStopped = new AtomicBoolean(false);
            final long passStartNs = SystemClock.elapsedRealtimeNanos();
            final long deadlineNs = durationLimitSec > 0
                    ? (passStartNs + durationLimitSec * 1_000_000_000L) : Long.MAX_VALUE;
            final long[] lastCompNs = new long[]{0L};
            final int[] counts = new int[7]; // decoded, submitted, completed, state, created, persisted, overlay

            Log.i(TAG, "PASS_START tag=" + passTag + " model=" + passModelAsset
                    + " load_ms=" + String.format(Locale.US, "%.2f", outcome.loadMs)
                    + " probe_ms=" + String.format(Locale.US, "%.2f", outcome.probeMs));

            passSource.start(new FrameSource.Listener() {
                @Override
                public void onFrame(FrameSource.Frame sourceFrame) {
                    Bitmap raw = sourceFrame.bitmap;
                    try {
                        if (headToHeadCancelled || passStopped.get()) return;
                        counts[0]++;
                        String hash = sha256(raw);
                        int width = raw.getWidth();
                        int height = raw.getHeight();
                        int roiW = Math.max(1, (int) (width * ROI_WIDTH_RATIO));
                        int roiH = Math.max(1, (int) (height * ROI_HEIGHT_RATIO));
                        int roiL = (width - roiW) / 2;
                        int roiT = (int) (height * ROI_TOP_RATIO);

                        YoloDetector.StageTimings timings = new YoloDetector.StageTimings();
                        counts[1]++;
                        long t0 = SystemClock.elapsedRealtimeNanos();
                        List<YoloDetector.Detection> dets = detRef.detect(
                                raw, roiL, roiT, roiW, roiH, timings, sourceFrame.captureTimestampNs);
                        long totalNs = SystemClock.elapsedRealtimeNanos() - t0;
                        long compNs = SystemClock.elapsedRealtimeNanos();
                        counts[2]++;

                        double compElapsedMs = (compNs - passStartNs) / 1_000_000.0;
                        double freshIntMs = lastCompNs[0] == 0L
                                ? 0.0 : (compNs - lastCompNs[0]) / 1_000_000.0;
                        lastCompNs[0] = compNs;

                        YoloDetector.Detection best = highestConfidence(dets);
                        recycleUnselectedMasks(dets, best);
                        boolean present = (best != null);

                        AntiBlinkStateMachine.State sBefore = prevState[0];
                        AntiBlinkStateMachine.Snapshot snap = passAntiBlink.onFreshInference(best, compNs);
                        counts[3]++;
                        prevState[0] = snap.state;

                        YoloDetector.Detection auth = snap.authoritativeDetection;
                        boolean vis = snap.isVisible();
                        boolean dValid = (auth != null && auth.depthValid);
                        double dispDepth = dValid ? auth.depthMm : Double.NaN;
                        double mRatio = maskRatio(best);

                        csvRef.printf(Locale.US,
                                "INFERENCE,%s,%s,%d,%.3f,%s,%.3f,%.3f,%s,%.6f,%.3f,%.3f,%.3f,%.3f,%s,%.6f,"
                                        + "%.3f,%.3f,%.3f,%.3f,%.3f,%s,%s,%s,%.3f,%.3f,%s,%s,%s,%s,%.3f%n",
                                passLabel, passModelAsset, sourceFrame.frameIndex,
                                sourceFrame.mediaTimestampUs / 1000.0, hash, compElapsedMs, freshIntMs,
                                Boolean.toString(present), present ? best.confidence : 0f,
                                present ? best.left : 0f, present ? best.top : 0f,
                                present ? best.right : 0f, present ? best.bottom : 0f,
                                Boolean.toString(present && best.maskBitmap != null), mRatio,
                                nsToMs(timings.preprocessNs), nsToMs(timings.inferenceNs),
                                nsToMs(timings.postprocessNs), nsToMs(timings.maskDecodeNs),
                                nsToMs(totalNs), Boolean.toString(present),
                                sBefore.name(), snap.state.name(), snap.ageMs, snap.ageMs,
                                Boolean.toString(vis), Boolean.toString(vis),
                                Boolean.toString(vis && auth != null && auth.maskBitmap != null),
                                Boolean.toString(dValid), dispDepth);
                        counts[4]++;
                        counts[6]++;

                        FrameEvalRecord rec = new FrameEvalRecord();
                        rec.frameIndex = sourceFrame.frameIndex;
                        rec.videoTimestampMs = sourceFrame.mediaTimestampUs / 1000.0;
                        rec.frameSha256 = hash;
                        rec.detPresent = present;
                        rec.confidence = present ? best.confidence : 0f;
                        rec.left = present ? best.left : 0f;
                        rec.top = present ? best.top : 0f;
                        rec.right = present ? best.right : 0f;
                        rec.bottom = present ? best.bottom : 0f;
                        rec.protoMaskBits = present ? best.protoMaskBits : null;
                        rec.stateBefore = sBefore.name();
                        rec.stateAfter = snap.state.name();
                        rec.visible = vis;
                        rec.depthValid = dValid;
                        rec.displayedDepthMm = dispDepth;
                        rec.freshIntervalMs = freshIntMs;
                        rec.preprocessMs = nsToMs(timings.preprocessNs);
                        rec.inferenceMs = nsToMs(timings.inferenceNs);
                        rec.postprocessMs = nsToMs(timings.postprocessNs);
                        rec.maskDecodeMs = nsToMs(timings.maskDecodeNs);
                        rec.totalLatencyMs = nsToMs(totalNs);
                        outcome.records.add(rec);

                        Bitmap dispFrame = raw.copy(Bitmap.Config.ARGB_8888, false);
                        YoloDetector.Detection dispDet = copyForDisplay(vis ? auth : null);
                        runOnUiThread(() -> displayView.setPresentation(
                                dispFrame, dispDet, true, sourceFrame.frameIndex, sourceFrame.mediaTimestampUs));

                        if (best != null && best.maskBitmap != null && !best.maskBitmap.isRecycled()) {
                            best.maskBitmap.recycle();
                        }

                        if (counts[2] % 20 == 0) {
                            csvRef.flush();
                            counts[5] = counts[4];
                            Log.i(TAG, "PASS_PROGRESS tag=" + passTag + " completed=" + counts[2]);
                        }

                        boolean reachedMaxFrames = (maxFrames > 0 && counts[2] >= maxFrames);
                        boolean reachedDuration = (compNs >= deadlineNs);
                        if (headToHeadCancelled || reachedMaxFrames || reachedDuration) {
                            if (passStopped.compareAndSet(false, true)) {
                                passSource.stop();
                                doneLatch.countDown();
                            }
                        }
                    } catch (Throwable t) {
                        workerError[0] = t;
                        if (passStopped.compareAndSet(false, true)) {
                            passSource.stop();
                            doneLatch.countDown();
                        }
                    } finally {
                        if (raw != null && !raw.isRecycled()) raw.recycle();
                    }
                }

                @Override
                public void onCompleted() {
                    if (passStopped.compareAndSet(false, true)) {
                        doneLatch.countDown();
                    }
                }

                @Override
                public void onError(Throwable error) {
                    workerError[0] = error;
                    if (passStopped.compareAndSet(false, true)) {
                        doneLatch.countDown();
                    }
                }
            });

            doneLatch.await();
            activeH2HSource = null;
            passSource.stop();

            if (workerError[0] != null) {
                throw new RuntimeException("Pass " + passTag + " failed", workerError[0]);
            }

            counts[5] = counts[4];
            passCsv.printf(Locale.US,
                    "SESSION_END,%s,%s,,,,,,,,,,,,,,,,,,,,,,,%d,%d,%d,%d,%d,%d,%d,%d,%n",
                    passLabel, passModelAsset, System.currentTimeMillis(),
                    counts[0], counts[1], counts[2], counts[3], counts[4], counts[5], counts[6]);
            passCsv.flush();
            Log.i(TAG, "PASS_COMPLETE tag=" + passTag + " frames=" + outcome.records.size()
                    + " csv=" + telemetryFile.getAbsolutePath());
        } finally {
            activeH2HSource = null;
            if (src != null) {
                try { src.stop(); } catch (Exception ignored) {}
            }
            if (passCsv != null) {
                try { passCsv.flush(); passCsv.close(); } catch (Exception ignored) {}
            }
            if (passDetector != null) {
                try { passDetector.close(); } catch (Exception ignored) {}
            }
        }
        return outcome;
    }

    private void writeHeadToHeadComparison(File outDir,
                                           String replayPath,
                                           int frameStep,
                                           PassRunOutcome base,
                                           PassRunOutcome cand) throws Exception {
        int n = Math.min(base.records.size(), cand.records.size());
        File compCsv = new File(outDir, "head_to_head_replay_comparison.csv");

        boolean allHashMatch = (base.records.size() == cand.records.size());
        int baseDetCnt = 0, candDetCnt = 0, bothDetCnt = 0, baseOnlyCnt = 0, candOnlyCnt = 0, neitherCnt = 0;
        int baseVisCnt = 0, candVisCnt = 0;
        int baseTrans = 0, candTrans = 0;
        int baseCoastEntries = 0, candCoastEntries = 0;
        int baseLostEntries = 0, candLostEntries = 0;

        List<Double> boxIous = new ArrayList<>();
        List<Double> maskIous = new ArrayList<>();
        List<Double> depthDiffs = new ArrayList<>();
        List<Double> baseInfList = new ArrayList<>();
        List<Double> candInfList = new ArrayList<>();
        List<Double> baseIntList = new ArrayList<>();
        List<Double> candIntList = new ArrayList<>();
        boolean[] baseVisArr = new boolean[n];
        boolean[] candVisArr = new boolean[n];

        try (PrintWriter pw = new PrintWriter(new FileWriter(compCsv, false))) {
            pw.println("frame_index,video_timestamp_ms,frame_sha256,sha256_match,"
                    + "base_det,cand_det,base_conf,cand_conf,bbox_iou,mask_iou,"
                    + "base_state_before,base_state_after,cand_state_before,cand_state_after,"
                    + "base_visible,cand_visible,base_depth_valid,cand_depth_valid,"
                    + "base_depth_mm,cand_depth_mm,abs_depth_diff_mm,"
                    + "base_fresh_interval_ms,cand_fresh_interval_ms,"
                    + "base_infer_ms,cand_infer_ms,base_total_ms,cand_total_ms");

            for (int i = 0; i < n; i++) {
                FrameEvalRecord b = base.records.get(i);
                FrameEvalRecord c = cand.records.get(i);
                boolean shaMatch = (b.frameIndex == c.frameIndex)
                        && b.frameSha256 != null && b.frameSha256.equals(c.frameSha256);
                if (!shaMatch) allHashMatch = false;

                if (b.detPresent) baseDetCnt++;
                if (c.detPresent) candDetCnt++;
                if (b.detPresent && c.detPresent) bothDetCnt++;
                else if (b.detPresent) baseOnlyCnt++;
                else if (c.detPresent) candOnlyCnt++;
                else neitherCnt++;

                if (b.visible) baseVisCnt++;
                if (c.visible) candVisCnt++;
                baseVisArr[i] = b.visible;
                candVisArr[i] = c.visible;

                if (!b.stateBefore.equals(b.stateAfter)) {
                    baseTrans++;
                    if ("COAST".equals(b.stateAfter)) baseCoastEntries++;
                    if ("LOST".equals(b.stateAfter)) baseLostEntries++;
                }
                if (!c.stateBefore.equals(c.stateAfter)) {
                    candTrans++;
                    if ("COAST".equals(c.stateAfter)) candCoastEntries++;
                    if ("LOST".equals(c.stateAfter)) candLostEntries++;
                }

                double bIou = 0.0;
                double mIou = 0.0;
                if (b.detPresent && c.detPresent) {
                    bIou = rectIoU(b.left, b.top, b.right, b.bottom, c.left, c.top, c.right, c.bottom);
                    mIou = YoloDetector.computeProtoMaskIoU(b.protoMaskBits, c.protoMaskBits);
                    boxIous.add(bIou);
                    maskIous.add(mIou);
                }

                double dDiff = Double.NaN;
                if (b.depthValid && c.depthValid
                        && Double.isFinite(b.displayedDepthMm) && Double.isFinite(c.displayedDepthMm)) {
                    dDiff = Math.abs(b.displayedDepthMm - c.displayedDepthMm);
                    depthDiffs.add(dDiff);
                }

                baseInfList.add(b.inferenceMs);
                candInfList.add(c.inferenceMs);
                if (i > 0) {
                    baseIntList.add(b.freshIntervalMs);
                    candIntList.add(c.freshIntervalMs);
                }

                pw.printf(Locale.US,
                        "%d,%.3f,%s,%b,%b,%b,%.6f,%.6f,%.4f,%.4f,%s,%s,%s,%s,%b,%b,%b,%b,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f%n",
                        b.frameIndex, b.videoTimestampMs, b.frameSha256, shaMatch,
                        b.detPresent, c.detPresent, b.confidence, c.confidence, bIou, mIou,
                        b.stateBefore, b.stateAfter, c.stateBefore, c.stateAfter,
                        b.visible, c.visible, b.depthValid, c.depthValid,
                        b.displayedDepthMm, c.displayedDepthMm, dDiff,
                        b.freshIntervalMs, c.freshIntervalMs,
                        b.inferenceMs, c.inferenceMs, b.totalLatencyMs, c.totalLatencyMs);
            }
        }

        int baseFlicker = countShortDropFlickers(baseVisArr, 3);
        int candFlicker = countShortDropFlickers(candVisArr, 3);

        JSONObject summary = new JSONObject();
        summary.put("status", "complete");
        summary.put("execution_mode", "SEQUENTIAL_TWO_PASS");
        summary.put("run_label", runLabel);
        summary.put("replay_path", replayPath);
        summary.put("frame_step", frameStep);
        summary.put("coast_duration_ms", VeinDetectionService.MINIMAL_COAST_MS);
        summary.put("paired_frames", n);
        summary.put("pass1_total_frames", base.records.size());
        summary.put("pass2_total_frames", cand.records.size());
        summary.put("all_frame_sha256_matched", allHashMatch);

        summary.put("baseline_model", base.modelPath);
        summary.put("baseline_coord_scale", base.coordScaleResolved);
        summary.put("baseline_load_ms", base.loadMs);
        summary.put("baseline_probe_ms", base.probeMs);
        summary.put("baseline_infer_p50_ms", percentile(baseInfList, 0.50));
        summary.put("baseline_infer_p95_ms", percentile(baseInfList, 0.95));
        summary.put("baseline_fresh_interval_p50_ms", percentile(baseIntList, 0.50));

        summary.put("candidate_model", cand.modelPath);
        summary.put("candidate_coord_scale", cand.coordScaleResolved);
        summary.put("candidate_load_ms", cand.loadMs);
        summary.put("candidate_probe_ms", cand.probeMs);
        summary.put("candidate_infer_p50_ms", percentile(candInfList, 0.50));
        summary.put("candidate_infer_p95_ms", percentile(candInfList, 0.95));
        summary.put("candidate_fresh_interval_p50_ms", percentile(candIntList, 0.50));

        summary.put("baseline_raw_detections", baseDetCnt);
        summary.put("candidate_raw_detections", candDetCnt);
        summary.put("both_raw_detected_frames", bothDetCnt);
        summary.put("baseline_only_detected_frames", baseOnlyCnt);
        summary.put("candidate_only_detected_frames", candOnlyCnt);
        summary.put("neither_detected_frames", neitherCnt);

        summary.put("mean_bbox_iou", meanOf(boxIous));
        summary.put("median_bbox_iou", percentile(boxIous, 0.50));
        summary.put("mean_mask_iou", meanOf(maskIous));
        summary.put("median_mask_iou", percentile(maskIous, 0.50));

        summary.put("both_depth_valid_frames", depthDiffs.size());
        summary.put("mean_abs_depth_diff_mm", meanOf(depthDiffs));
        summary.put("median_abs_depth_diff_mm", percentile(depthDiffs, 0.50));
        summary.put("max_abs_depth_diff_mm", maxOf(depthDiffs));

        summary.put("baseline_visible_frames", baseVisCnt);
        summary.put("candidate_visible_frames", candVisCnt);
        summary.put("baseline_state_transitions", baseTrans);
        summary.put("candidate_state_transitions", candTrans);
        summary.put("baseline_coast_entries", baseCoastEntries);
        summary.put("candidate_coast_entries", candCoastEntries);
        summary.put("baseline_lost_entries", baseLostEntries);
        summary.put("candidate_lost_entries", candLostEntries);
        summary.put("baseline_flicker_episodes", baseFlicker);
        summary.put("candidate_flicker_episodes", candFlicker);

        File summaryFile = new File(outDir, "head_to_head_replay_summary.json");
        try (PrintWriter out = new PrintWriter(new FileWriter(summaryFile, false))) {
            out.println(summary.toString(2));
        }

        Log.i(TAG, String.format(Locale.US,
                "HEAD_TO_HEAD_SUMMARY frames=%d shaMatch=%b | BL(infP50=%.2fms,det=%d,vis=%d,flicker=%d) vs CD(infP50=%.2fms,det=%d,vis=%d,flicker=%d) | meanBoxIoU=%.3f meanMaskIoU=%.3f mean|dDepth|=%.3fmm | csv=%s",
                n, allHashMatch,
                percentile(baseInfList, 0.50), baseDetCnt, baseVisCnt, baseFlicker,
                percentile(candInfList, 0.50), candDetCnt, candVisCnt, candFlicker,
                meanOf(boxIous), meanOf(maskIous), meanOf(depthDiffs),
                compCsv.getAbsolutePath()));
    }

    private static double rectIoU(float l1, float t1, float r1, float b1,
                                  float l2, float t2, float r2, float b2) {
        float iL = Math.max(l1, l2), iT = Math.max(t1, t2);
        float iR = Math.min(r1, r2), iB = Math.min(b1, b2);
        float inter = Math.max(0f, iR - iL) * Math.max(0f, iB - iT);
        float a1 = Math.max(0f, r1 - l1) * Math.max(0f, b1 - t1);
        float a2 = Math.max(0f, r2 - l2) * Math.max(0f, b2 - t2);
        float uni = a1 + a2 - inter;
        return uni > 0f ? (inter / uni) : 0.0;
    }

    /** Menghitung episode kedip singkat: visible -> hidden (1..maxGapFrames) -> visible kembali. */
    private static int countShortDropFlickers(boolean[] vis, int maxGapFrames) {
        int flickers = 0;
        int i = 0;
        while (i < vis.length) {
            if (vis[i]) {
                int j = i + 1;
                while (j < vis.length && !vis[j]) j++;
                int gap = j - (i + 1);
                if (gap >= 1 && gap <= maxGapFrames && j < vis.length && vis[j]) {
                    flickers++;
                }
                i = j;
            } else {
                i++;
            }
        }
        return flickers;
    }

    private static double meanOf(List<Double> values) {
        if (values == null || values.isEmpty()) return Double.NaN;
        double s = 0.0;
        for (double v : values) s += v;
        return s / values.size();
    }

    private static double maxOf(List<Double> values) {
        if (values == null || values.isEmpty()) return Double.NaN;
        double m = Double.NEGATIVE_INFINITY;
        for (double v : values) if (v > m) m = v;
        return m;
    }

    private static double percentile(List<Double> values, double q) {
        if (values == null || values.isEmpty()) return Double.NaN;
        double[] arr = new double[values.size()];
        for (int i = 0; i < values.size(); i++) arr[i] = values.get(i);
        Arrays.sort(arr);
        if (q <= 0.50) {
            return (arr.length % 2 == 1)
                    ? arr[arr.length / 2]
                    : ((arr[arr.length / 2 - 1] + arr[arr.length / 2]) / 2.0);
        }
        int idx = (int) Math.ceil(q * arr.length) - 1;
        if (idx < 0) idx = 0;
        if (idx >= arr.length) idx = arr.length - 1;
        return arr[idx];
    }

    private static double nsToMs(long ns) { return ns / 1_000_000.0; }

    private static String safeName(String value) {
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
