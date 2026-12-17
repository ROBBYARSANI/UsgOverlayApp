package com.example.usgandroidapp;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * BenchmarkSuite.java
 * ====================
 * Suite pengujian performa runtime TFLite & evaluasi konfigurasi eksekusi
 * pada perangkat target Android (Samsung Galaxy Tab A 8.0 SM-T295).
 */
public class BenchmarkSuite {

    private static final String TAG = "TFLiteBenchmark";

    public static final int WARMUP_FRAMES = 30;
    public static final int MEASURE_FRAMES = 200;

    // Dimensi layar simulasi (sesuai tablet Samsung SM-T295)
    private static final int SCREEN_W = 1280;
    private static final int SCREEN_H = 800;

    // ROI koordinat
    private static final int ROI_LEFT   = (int) (SCREEN_W * 0.20f);
    private static final int ROI_TOP    = (int) (SCREEN_H * 0.07f);
    private static final int ROI_WIDTH  = (int) (SCREEN_W * 0.60f);
    private static final int ROI_HEIGHT = (int) (SCREEN_H * 0.45f);

    // Adaptive EMA konstanta (identik dengan VeinDetectionService)
    private static final float ALPHA_STILL    = 0.20f;
    private static final float ALPHA_FAST     = 1.00f;
    private static final float MOVE_THRESH_PX = 12f;
    private static final float JUMP_THRESH_PX = 70f;
    private static final int   MAX_HOLD       = 6;

    /**
     * Konfigurasi eksperimen
     */
    public static class ExperimentDef {
        public String id;
        public String name;
        public String modelPath;
        public int numThreads;
        public boolean useXnnpack;
        public boolean enableNnapi;
        public boolean enableGpu;

        public ExperimentDef(String id, String name, String modelPath, int numThreads, boolean useXnnpack, boolean enableNnapi, boolean enableGpu) {
            this.id = id;
            this.name = name;
            this.modelPath = modelPath;
            this.numThreads = numThreads;
            this.useXnnpack = useXnnpack;
            this.enableNnapi = enableNnapi;
            this.enableGpu = enableGpu;
        }
    }

    /**
     * Hasil pengukuran satu konfigurasi
     */
    public static class BenchmarkResult {
        public ExperimentDef config;
        public int repetition = 1;
        public double initTimeMs;
        public String runtimeDelegate;
        public long modelSizeBytes;
        public int measuredFrames;

        // Monitoring hardware
        public float batteryTempStartC = -1f;
        public float batteryTempEndC   = -1f;
        public long pssMemMb           = -1;

        // Stage stats (ms)
        public PerformanceProfiler.StageStats sPreprocess;
        public PerformanceProfiler.StageStats sInference;
        public PerformanceProfiler.StageStats sPostprocess;
        public PerformanceProfiler.StageStats sMaskDecode;
        public PerformanceProfiler.StageStats sEma;
        public PerformanceProfiler.StageStats sPipeline;

        public double wallClockSec;
        public double actualFps;
        public double theoreticalFps;

        // Agreement & detection stats
        public int detectedCount;
        public double avgConfidence;
        public double meanCx;
        public double meanCy;
        public double meanW;
        public double meanH;
        public double meanIouWithBaseline;

        // Simpan prediksi bbox per frame untuk evaluasi agreement
        public float[][] bboxes = new float[MEASURE_FRAMES][4]; // [left, top, right, bottom]
        public boolean[] hasDetections = new boolean[MEASURE_FRAMES];
    }

    public static float getBatteryTemperature(Context context) {
        try {
            android.content.IntentFilter ifilter = new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);
            android.content.Intent b = context.registerReceiver(null, ifilter);
            if (b != null) {
                int t = b.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1);
                if (t > 0) return t / 10.0f;
            }
        } catch (Exception ignored) {}
        return -1f;
    }

    public static long getPssMemMb() {
        try {
            return android.os.Debug.getPss() / 1024;
        } catch (Exception ignored) {}
        return -1;
    }

    /**
     * Jalankan seluruh rangkaian eksperimen.
     */
    public static List<BenchmarkResult> runAll(Context context) {
        Log.i(TAG, "==========================================================================");
        Log.i(TAG, "        MEMULAI EXPERIMENTAL BENCHMARK SUITE — RUNTIME TFLITE             ");
        Log.i(TAG, "==========================================================================");
        Log.i(TAG, "Perangkat: " + Build.MANUFACTURER + " " + Build.MODEL + " (Board: " + Build.BOARD + ")");
        Log.i(TAG, "Hardware : " + Build.HARDWARE + " | Android " + Build.VERSION.RELEASE);
        Log.i(TAG, "Warm-up  : " + WARMUP_FRAMES + " frames | Terukur: " + MEASURE_FRAMES + " frames per config");
        Log.i(TAG, "==========================================================================");

        List<Bitmap> testBitmaps = loadTestFrames(context);
        Log.i(TAG, "Loaded " + testBitmaps.size() + " test frames untuk benchmark.");

        List<ExperimentDef> experiments = new ArrayList<>();
        // Config A: Baseline
        experiments.add(new ExperimentDef("A", "FP32 Baseline (CPU 4T, XNNPACK)", "YoloV8_320.tflite", 4, true, false, false));
        // Config B1: 3 Threads
        experiments.add(new ExperimentDef("B1", "FP32 CPU 3T (XNNPACK)", "YoloV8_320.tflite", 3, true, false, false));
        // Config B2: 2 Threads
        experiments.add(new ExperimentDef("B2", "FP32 CPU 2T (XNNPACK)", "YoloV8_320.tflite", 2, true, false, false));
        // Config B3: No-XNNPACK (Reference CPU)
        experiments.add(new ExperimentDef("B3", "FP32 CPU 4T (No-XNNPACK / Ref)", "YoloV8_320.tflite", 4, false, false, false));
        // Config B4: Model Variant YoloV26_320 (4T)
        experiments.add(new ExperimentDef("B4", "FP32 YoloV26 (CPU 4T, XNNPACK)", "YoloV26_320.tflite", 4, true, false, false));
        // Config B5: Model Variant YoloV26_320 (3T)
        experiments.add(new ExperimentDef("B5", "FP32 YoloV26 (CPU 3T, XNNPACK)", "YoloV26_320.tflite", 3, true, false, false));
        // Config B6: NNAPI Delegate
        experiments.add(new ExperimentDef("B6", "FP32 NNAPI Delegate", "YoloV8_320.tflite", 4, true, true, false));

        List<BenchmarkResult> results = new ArrayList<>();
        BenchmarkResult baselineResult = null;

        for (ExperimentDef exp : experiments) {
            try {
                Log.i(TAG, "\n>>> Menjalankan Eksperimen [" + exp.id + "]: " + exp.name);
                BenchmarkResult res = runSingleExperiment(context, exp, testBitmaps);
                if (res != null) {
                    if (baselineResult == null) {
                        baselineResult = res;
                        res.meanIouWithBaseline = 1.0;
                    } else {
                        res.meanIouWithBaseline = computeAgreementIoU(baselineResult, res);
                    }
                    results.add(res);
                }
            } catch (Throwable t) {
                Log.e(TAG, "Gagal menjalankan eksperimen " + exp.id + ": " + t.getMessage(), t);
            }

            // Istirahat 3 detik antar eksperimen untuk stabilisasi termal
            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
        }

        // Hasilkan laporan akhir
        exportResults(context, results);

        // Bersihkan bitmap
        for (Bitmap b : testBitmaps) {
            if (b != null && !b.isRecycled()) b.recycle();
        }

        return results;
    }

    private static BenchmarkResult runSingleExperiment(Context context, ExperimentDef exp, List<Bitmap> testBitmaps) {
        YoloDetector.RuntimeConfig cfg = new YoloDetector.RuntimeConfig();
        cfg.modelPath   = exp.modelPath;
        cfg.numThreads  = exp.numThreads;
        cfg.useXnnpack  = exp.useXnnpack;
        cfg.enableNnapi = exp.enableNnapi;
        cfg.enableGpu   = exp.enableGpu;

        long tInitStart = SystemClock.elapsedRealtimeNanos();
        YoloDetector detector;
        try {
            detector = new YoloDetector(context, cfg);
        } catch (Exception e) {
            Log.e(TAG, "Init model gagal untuk " + exp.id + ": " + e.getMessage());
            return null;
        }
        long tInitEnd = SystemClock.elapsedRealtimeNanos();
        double initTimeMs = (tInitEnd - tInitStart) / 1_000_000.0;

        BenchmarkResult res = new BenchmarkResult();
        res.config = exp;
        res.initTimeMs = initTimeMs;
        res.runtimeDelegate = detector.getDelegateName();
        res.measuredFrames = MEASURE_FRAMES;
        res.batteryTempStartC = getBatteryTemperature(context);

        // Ambil ukuran model di assets
        try {
            android.content.res.AssetFileDescriptor fd = context.getAssets().openFd(exp.modelPath);
            res.modelSizeBytes = fd.getLength();
            fd.close();
        } catch (Exception ignored) {
            res.modelSizeBytes = 0;
        }

        Log.i(TAG, String.format(Locale.US, "Model %s initialized dalam %.2f ms (Delegate: %s, Size: %.2f MB)",
                exp.modelPath, initTimeMs, res.runtimeDelegate, res.modelSizeBytes / (1024.0 * 1024.0)));

        // State EMA
        float smL = -1f, smT = -1f, smR = -1f, smB = -1f;
        float smCx = -1f, smCy = -1f;
        YoloDetector.Detection lastValid = null;
        int holdCount = 0;

        YoloDetector.StageTimings timings = new YoloDetector.StageTimings();

        // 1. Fase Warm-up (30 frame)
        Log.i(TAG, "Menjalankan warm-up (" + WARMUP_FRAMES + " frames)...");
        for (int i = 0; i < WARMUP_FRAMES; i++) {
            Bitmap bmp = testBitmaps.get(i % testBitmaps.size());
            List<YoloDetector.Detection> dets = detector.detect(bmp, ROI_LEFT, ROI_TOP, ROI_WIDTH, ROI_HEIGHT, timings);
            if (dets != null) {
                for (YoloDetector.Detection d : dets) {
                    if (d.maskBitmap != null && !d.maskBitmap.isRecycled()) d.maskBitmap.recycle();
                }
            }
        }
        Log.i(TAG, "Warm-up selesai. Memulai pengukuran steady-state (" + MEASURE_FRAMES + " frames)...");

        // 2. Steady-state measurement
        long[] preNs  = new long[MEASURE_FRAMES];
        long[] infNs  = new long[MEASURE_FRAMES];
        long[] postNs = new long[MEASURE_FRAMES];
        long[] maskNs = new long[MEASURE_FRAMES];
        long[] emaNs  = new long[MEASURE_FRAMES];
        long[] pipeNs = new long[MEASURE_FRAMES];

        int detectedCount = 0;
        double sumConf = 0.0;
        double sumCx = 0.0, sumCy = 0.0, sumW = 0.0, sumH = 0.0;

        long tBenchmarkStart = SystemClock.elapsedRealtimeNanos();

        for (int i = 0; i < MEASURE_FRAMES; i++) {
            Bitmap bmp = testBitmaps.get(i % testBitmaps.size());
            long tPipeStart = SystemClock.elapsedRealtimeNanos();

            List<YoloDetector.Detection> rawDets = detector.detect(bmp, ROI_LEFT, ROI_TOP, ROI_WIDTH, ROI_HEIGHT, timings);

            // EMA stage
            long tEmaStart = SystemClock.elapsedRealtimeNanos();
            YoloDetector.Detection best = (rawDets != null && !rawDets.isEmpty()) ? rawDets.get(0) : null;
            YoloDetector.Detection smoothedDet = null;

            if (best != null) {
                if (smL < 0) {
                    smL = best.left;  smT = best.top;
                    smR = best.right; smB = best.bottom;
                    smCx = best.cx;   smCy = best.cy;
                } else {
                    float dx = best.cx - smCx;
                    float dy = best.cy - smCy;
                    float disp = (float) Math.sqrt(dx * dx + dy * dy);
                    float t = Math.min(1f, Math.max(0f, (disp - MOVE_THRESH_PX) / (JUMP_THRESH_PX - MOVE_THRESH_PX)));
                    float alpha = ALPHA_STILL + t * (ALPHA_FAST - ALPHA_STILL);

                    smL  += alpha * (best.left   - smL);
                    smT  += alpha * (best.top    - smT);
                    smR  += alpha * (best.right  - smR);
                    smB  += alpha * (best.bottom - smB);
                    smCx += alpha * (best.cx     - smCx);
                    smCy += alpha * (best.cy     - smCy);
                }
                best.left = smL;  best.top = smT;
                best.right = smR; best.bottom = smB;
                best.cx = smCx;   best.cy = smCy;
                lastValid = best;
                holdCount = MAX_HOLD;
                smoothedDet = best;
            } else {
                if (holdCount > 0 && lastValid != null) {
                    holdCount--;
                    smoothedDet = lastValid;
                } else {
                    smL = -1f;
                    lastValid = null;
                }
            }
            long tEmaEnd = SystemClock.elapsedRealtimeNanos();
            long tPipeEnd = SystemClock.elapsedRealtimeNanos();

            preNs[i]  = timings.preprocessNs;
            infNs[i]  = timings.inferenceNs;
            postNs[i] = timings.postprocessNs;
            maskNs[i] = timings.maskDecodeNs;
            emaNs[i]  = tEmaEnd - tEmaStart;
            pipeNs[i] = tPipeEnd - tPipeStart;

            if (smoothedDet != null) {
                detectedCount++;
                sumConf += smoothedDet.confidence;
                sumCx += smoothedDet.cx;
                sumCy += smoothedDet.cy;
                sumW  += (smoothedDet.right - smoothedDet.left);
                sumH  += (smoothedDet.bottom - smoothedDet.top);

                res.hasDetections[i] = true;
                res.bboxes[i][0] = smoothedDet.left;
                res.bboxes[i][1] = smoothedDet.top;
                res.bboxes[i][2] = smoothedDet.right;
                res.bboxes[i][3] = smoothedDet.bottom;
            } else {
                res.hasDetections[i] = false;
            }

            // Bersihkan mask bitmap
            if (rawDets != null) {
                for (YoloDetector.Detection d : rawDets) {
                    if (d.maskBitmap != null && !d.maskBitmap.isRecycled()) d.maskBitmap.recycle();
                }
            }

            if ((i + 1) % 50 == 0) {
                Log.d(TAG, String.format(Locale.US, "  [%s] Progress: %d/%d (Pipe: %.2f ms, Model: %.2f ms)",
                        exp.id, (i + 1), MEASURE_FRAMES, pipeNs[i] / 1_000_000.0, infNs[i] / 1_000_000.0));
            }
        }

        long tBenchmarkEnd = SystemClock.elapsedRealtimeNanos();
        res.wallClockSec = (tBenchmarkEnd - tBenchmarkStart) / 1_000_000_000.0;
        res.actualFps = (res.wallClockSec > 0) ? (MEASURE_FRAMES / res.wallClockSec) : 0;

        res.sPreprocess  = computeStats("Preprocessing", preNs);
        res.sInference   = computeStats("TFLite Model", infNs);
        res.sPostprocess = computeStats("Parsing + NMS", postNs);
        res.sMaskDecode  = computeStats("Mask Decode", maskNs);
        res.sEma         = computeStats("Adaptive EMA", emaNs);
        res.sPipeline    = computeStats("Pipeline Total", pipeNs);

        res.theoreticalFps = (res.sPipeline.medianMs > 0) ? (1000.0 / res.sPipeline.medianMs) : 0;

        res.detectedCount = detectedCount;
        if (detectedCount > 0) {
            res.avgConfidence = sumConf / detectedCount;
            res.meanCx = sumCx / detectedCount;
            res.meanCy = sumCy / detectedCount;
            res.meanW  = sumW  / detectedCount;
            res.meanH  = sumH  / detectedCount;
        }

        detector.close();
        res.batteryTempEndC = getBatteryTemperature(context);
        res.pssMemMb        = getPssMemMb();

        Log.i(TAG, String.format(Locale.US,
                ">>> Hasil [%s]: Med Model=%.2f ms | Med Pipe=%.2f ms | FPS=%.2f (Wall: %.2f s | Temp: %.1fC -> %.1fC | RAM: %d MB)",
                exp.id, res.sInference.medianMs, res.sPipeline.medianMs, res.actualFps, res.wallClockSec,
                res.batteryTempStartC, res.batteryTempEndC, res.pssMemMb));

        return res;
    }

    private static double computeAgreementIoU(BenchmarkResult baseline, BenchmarkResult other) {
        int countBoth = 0;
        double sumIoU = 0.0;
        for (int i = 0; i < MEASURE_FRAMES; i++) {
            if (baseline.hasDetections[i] && other.hasDetections[i]) {
                float[] bA = baseline.bboxes[i];
                float[] bB = other.bboxes[i];

                float xA = Math.max(bA[0], bB[0]);
                float yA = Math.max(bA[1], bB[1]);
                float xB = Math.min(bA[2], bB[2]);
                float yB = Math.min(bA[3], bB[3]);

                float interArea = Math.max(0, xB - xA) * Math.max(0, yB - yA);
                float areaA = Math.max(0, bA[2] - bA[0]) * Math.max(0, bA[3] - bA[1]);
                float areaB = Math.max(0, bB[2] - bB[0]) * Math.max(0, bB[3] - bB[1]);
                float unionArea = areaA + areaB - interArea;

                if (unionArea > 0) {
                    sumIoU += (interArea / unionArea);
                    countBoth++;
                }
            }
        }
        return (countBoth > 0) ? (sumIoU / countBoth) : 0.0;
    }

    private static PerformanceProfiler.StageStats computeStats(String name, long[] rawNs) {
        PerformanceProfiler.StageStats s = new PerformanceProfiler.StageStats();
        s.name = name;
        s.count = rawNs.length;
        if (s.count == 0) return s;

        double[] ms = new double[s.count];
        double sum = 0.0;
        for (int i = 0; i < s.count; i++) {
            double v = rawNs[i] / 1_000_000.0;
            ms[i] = v;
            sum += v;
        }
        Arrays.sort(ms);

        s.minMs  = ms[0];
        s.maxMs  = ms[s.count - 1];
        s.meanMs = sum / s.count;
        s.medianMs = (s.count % 2 == 1) ? ms[s.count / 2] : ((ms[s.count / 2 - 1] + ms[s.count / 2]) / 2.0);

        int p95Idx = (int) Math.ceil(0.95 * s.count) - 1;
        if (p95Idx < 0) p95Idx = 0;
        if (p95Idx >= s.count) p95Idx = s.count - 1;
        s.p95Ms = ms[p95Idx];
        return s;
    }

    private static List<Bitmap> loadTestFrames(Context context) {
        List<Bitmap> bitmaps = new ArrayList<>();
        AssetManager am = context.getAssets();
        String[] sampleNames = {"benchmark_frames/frame_01.png", "benchmark_frames/frame_02.png",
                "benchmark_frames/frame_03.png", "benchmark_frames/frame_04.png", "benchmark_frames/frame_05.png"};

        for (String name : sampleNames) {
            try (InputStream is = am.open(name)) {
                Bitmap decoded = BitmapFactory.decodeStream(is);
                if (decoded != null) {
                    // Masukkan ke kanvas ukuran layar tablet (1280x800)
                    Bitmap screenBmp = Bitmap.createBitmap(SCREEN_W, SCREEN_H, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(screenBmp);
                    canvas.drawColor(Color.BLACK);
                    // Gambar USG di area tengah layar (area ROI)
                    android.graphics.Rect src = new android.graphics.Rect(0, 0, decoded.getWidth(), decoded.getHeight());
                    android.graphics.Rect dst = new android.graphics.Rect(ROI_LEFT, ROI_TOP, ROI_LEFT + ROI_WIDTH, ROI_TOP + ROI_HEIGHT);
                    canvas.drawBitmap(decoded, src, dst, null);
                    bitmaps.add(screenBmp);
                    decoded.recycle();
                }
            } catch (Exception e) {
                Log.w(TAG, "Gagal memuat asset " + name + ": " + e.getMessage());
            }
        }

        if (bitmaps.isEmpty()) {
            Log.w(TAG, "Asset USG tidak ditemukan, membuat synthetic USG frame...");
            Bitmap syn = Bitmap.createBitmap(SCREEN_W, SCREEN_H, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(syn);
            canvas.drawColor(Color.rgb(20, 20, 20));
            Paint p = new Paint();
            p.setColor(Color.rgb(10, 10, 10));
            canvas.drawOval(ROI_LEFT + ROI_WIDTH * 0.4f, ROI_TOP + ROI_HEIGHT * 0.4f,
                    ROI_LEFT + ROI_WIDTH * 0.6f, ROI_TOP + ROI_HEIGHT * 0.6f, p);
            bitmaps.add(syn);
        }

        return bitmaps;
    }

    private static void exportResults(Context context, List<BenchmarkResult> results) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) dir = context.getFilesDir();

        File csvFile = new File(dir, "tflite_benchmark_results.csv");
        File mdFile  = new File(dir, "tflite_benchmark_summary.md");

        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            pw.println("config_id,config_name,model_path,model_size_mb,threads,xnnpack,delegate,init_ms," +
                    "prep_med_ms,model_med_ms,post_med_ms,mask_med_ms,ema_med_ms,pipe_med_ms,pipe_mean_ms,pipe_p95_ms," +
                    "actual_fps,theo_fps,wall_sec,detected_pct,avg_conf,iou_baseline");

            for (BenchmarkResult r : results) {
                pw.printf(Locale.US,
                        "%s,\"%s\",%s,%.2f,%d,%b,\"%s\",%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.1f,%.3f,%.3f\n",
                        r.config.id, r.config.name, r.config.modelPath, r.modelSizeBytes / (1024.0 * 1024.0),
                        r.config.numThreads, r.config.useXnnpack, r.runtimeDelegate, r.initTimeMs,
                        r.sPreprocess.medianMs, r.sInference.medianMs, r.sPostprocess.medianMs,
                        r.sMaskDecode.medianMs, r.sEma.medianMs, r.sPipeline.medianMs,
                        r.sPipeline.meanMs, r.sPipeline.p95Ms, r.actualFps, r.theoreticalFps,
                        r.wallClockSec, (r.detectedCount * 100.0 / r.measuredFrames), r.avgConfidence,
                        r.meanIouWithBaseline);
            }
            Log.i(TAG, "CSV benchmark berhasil disimpan di: " + csvFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Gagal simpan CSV: " + e.getMessage());
        }

        // Print Formatted Table to Logcat
        StringBuilder sb = new StringBuilder();
        sb.append("\n=========================================================================================================\n");
        sb.append("                       RINGKASAN BENCHMARK RUNTIME TFLITE PADA SAMSUNG SM-T295                           \n");
        sb.append("=========================================================================================================\n");
        sb.append(String.format("%-4s | %-28s | %-6s | %-7s | %-8s | %-8s | %-6s | %-6s | %-6s\n",
                "ID", "Konfigurasi", "SizeMB", "Init ms", "Model ms", "Pipe ms", "FPS", "IoU-BL", "Conf"));
        sb.append("---------------------------------------------------------------------------------------------------------\n");
        for (BenchmarkResult r : results) {
            sb.append(String.format(Locale.US,
                    "%-4s | %-28s | %6.2f | %7.1f | %8.2f | %8.2f | %6.2f | %6.3f | %6.3f\n",
                    r.config.id, r.config.name, r.modelSizeBytes / (1024.0 * 1024.0), r.initTimeMs,
                    r.sInference.medianMs, r.sPipeline.medianMs, r.actualFps, r.meanIouWithBaseline, r.avgConfidence));
        }
        sb.append("=========================================================================================================\n");

        Log.i(TAG, sb.toString());
    }

    /**
     * Jalankan suite reproduktibilitas: membandingkan Config A dan Config B3
     * masing-masing 3 pengulangan dengan urutan berselang-seling dan pendinginan termal.
     */
    public static List<BenchmarkResult> runReproducibilitySuite(Context context) {
        final String REP_TAG = "TFLiteReproducibility";
        Log.i(REP_TAG, "==========================================================================");
        Log.i(REP_TAG, "      MEMULAI BENCHMARK REPRODUCIBILITY (CONFIG A vs CONFIG B3)           ");
        Log.i(REP_TAG, "==========================================================================");
        Log.i(REP_TAG, "Perangkat: " + Build.MANUFACTURER + " " + Build.MODEL + " (Hardware: " + Build.HARDWARE + ")");
        Log.i(REP_TAG, "Protokol : 3 Pengulangan (R1: A->B3, R2: B3->A, R3: A->B3)");
        Log.i(REP_TAG, "Warm-up  : " + WARMUP_FRAMES + " frame | Terukur: " + MEASURE_FRAMES + " frame per run");
        Log.i(REP_TAG, "==========================================================================");

        List<Bitmap> testBitmaps = loadTestFrames(context);

        ExperimentDef expA  = new ExperimentDef("A", "FP32 CPU 4T (XNNPACK)", "YoloV8_320.tflite", 4, true, false, false);
        ExperimentDef expB3 = new ExperimentDef("B3", "FP32 CPU 4T (No-XNNPACK)", "YoloV8_320.tflite", 4, false, false, false);

        class RunPlan {
            int rep;
            ExperimentDef exp;
            RunPlan(int r, ExperimentDef e) { this.rep = r; this.exp = e; }
        }
        List<RunPlan> plan = new ArrayList<>();
        plan.add(new RunPlan(1, expA));
        plan.add(new RunPlan(1, expB3));
        plan.add(new RunPlan(2, expB3));
        plan.add(new RunPlan(2, expA));
        plan.add(new RunPlan(3, expA));
        plan.add(new RunPlan(3, expB3));

        List<BenchmarkResult> results = new ArrayList<>();
        BenchmarkResult baselineA = null;

        for (int i = 0; i < plan.size(); i++) {
            RunPlan p = plan.get(i);
            Log.i(REP_TAG, String.format("\n>>> [%d/6] Repetisi %d — Menjalankan Config %s (%s)",
                    (i + 1), p.rep, p.exp.id, p.exp.name));

            BenchmarkResult r = runSingleExperiment(context, p.exp, testBitmaps);
            if (r != null) {
                r.repetition = p.rep;
                if (baselineA == null && "A".equals(p.exp.id)) {
                    baselineA = r;
                    r.meanIouWithBaseline = 1.0;
                } else if (baselineA != null) {
                    r.meanIouWithBaseline = computeAgreementIoU(baselineA, r);
                }
                results.add(r);
            }

            // Pendinginan termal 5 detik antarpengujian
            if (i < plan.size() - 1) {
                Log.i(REP_TAG, "Pendinginan termal 5 detik sebelum run berikutnya...");
                try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            }
        }

        // Export CSV & Log table
        exportReproducibilityResults(context, results);

        // Bersihkan bitmap
        for (Bitmap b : testBitmaps) {
            if (b != null && !b.isRecycled()) b.recycle();
        }

        return results;
    }

    private static void exportReproducibilityResults(Context context, List<BenchmarkResult> results) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) dir = context.getFilesDir();

        File csvFile = new File(dir, "reproducibility_benchmark_results.csv");

        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            pw.println("repetition,config_id,config_name,xnnpack,threads,init_ms,model_med_ms,model_mean_ms,model_p95_ms,pipe_med_ms,pipe_p95_ms,actual_fps,wall_sec,temp_start_c,temp_end_c,pss_mb,iou_baseline");

            for (BenchmarkResult r : results) {
                pw.printf(Locale.US,
                        "%d,%s,\"%s\",%b,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.1f,%.1f,%d,%.3f\n",
                        r.repetition, r.config.id, r.config.name, r.config.useXnnpack, r.config.numThreads,
                        r.initTimeMs, r.sInference.medianMs, r.sInference.meanMs, r.sInference.p95Ms,
                        r.sPipeline.medianMs, r.sPipeline.p95Ms, r.actualFps, r.wallClockSec,
                        r.batteryTempStartC, r.batteryTempEndC, r.pssMemMb, r.meanIouWithBaseline);
            }
            Log.i("TFLiteReproducibility", "CSV Reproducibility tersimpan di: " + csvFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e("TFLiteReproducibility", "Gagal simpan CSV: " + e.getMessage());
        }

        // Print Formatted Summary
        StringBuilder sb = new StringBuilder();
        sb.append("\n======================================================================================================================\n");
        sb.append("                       HASIL UJI REPRODUCIBILITY 3 PENGULANGAN (CONFIG A vs CONFIG B3)                                \n");
        sb.append("======================================================================================================================\n");
        sb.append(String.format("%-4s | %-4s | %-22s | %-7s | %-8s | %-8s | %-8s | %-6s | %-12s | %-6s\n",
                "Rep", "ID", "Konfigurasi", "Init ms", "Model ms", "Pipe ms", "p95 ms", "FPS", "Suhu Baterai", "RAM"));
        sb.append("----------------------------------------------------------------------------------------------------------------------\n");
        for (BenchmarkResult r : results) {
            sb.append(String.format(Locale.US,
                    "%-4d | %-4s | %-22s | %7.1f | %8.2f | %8.2f | %8.2f | %6.2f | %4.1fC -> %4.1fC | %4dMB\n",
                    r.repetition, r.config.id, r.config.name, r.initTimeMs,
                    r.sInference.medianMs, r.sPipeline.medianMs, r.sPipeline.p95Ms, r.actualFps,
                    r.batteryTempStartC, r.batteryTempEndC, r.pssMemMb));
        }
        sb.append("======================================================================================================================\n");

        Log.i("TFLiteReproducibility", sb.toString());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HEAD-TO-HEAD BENCHMARK: BASELINE vs CANDIDATE YOLOv8n-seg 320
    // ─────────────────────────────────────────────────────────────────────────

    public static class HeadToHeadResult {
        public ExperimentDef config;
        public YoloDetector.CoordScale coordScaleMode = YoloDetector.CoordScale.AUTO_ON_LOAD;
        public String resolvedCoordScale = "UNKNOWN";
        public double loadMs;
        public double probeMs;
        public double totalInitMs;
        public String runtimeDelegate;
        public long modelSizeBytes;
        public int measuredFrames;
        public boolean skippedUnsupportedGpu = false;

        public float batteryTempStartC = -1f;
        public float batteryTempEndC   = -1f;
        public long  pssMemMb          = -1;

        public PerformanceProfiler.StageStats sPreprocess;
        public PerformanceProfiler.StageStats sInference;
        public PerformanceProfiler.StageStats sPostprocess;
        public PerformanceProfiler.StageStats sMaskDecode;
        public PerformanceProfiler.StageStats sPipeline;
        public double wallClockSec;
        public double actualFps;

        // Raw YOLO (pre-EMA) per-frame records for exact paired comparison
        public boolean[] rawDetected   = new boolean[MEASURE_FRAMES];
        public float[]   rawConf       = new float[MEASURE_FRAMES];
        public float[][] rawBboxes     = new float[MEASURE_FRAMES][4];
        public long[][]  rawProtoMasks = new long[MEASURE_FRAMES][];
        public boolean[] rawDepthValid = new boolean[MEASURE_FRAMES];
        public float[]   rawAntMm      = new float[MEASURE_FRAMES];
        public float[]   rawCenterMm   = new float[MEASURE_FRAMES];
        public float[]   rawPostMm     = new float[MEASURE_FRAMES];
        public float[]   rawDiamMm     = new float[MEASURE_FRAMES];

        public int rawDetectedCount;
        public double meanRawConf;
        public int depthValidCount;
        public double meanCenterDepthMm;

        // Paired agreement vs baseline reference
        public int pairedBothDetected;
        public double meanRawBboxIoU;
        public double meanProtoMaskIoU;
        public int pairedBothDepthValid;
        public double meanAbsDepthDiffMm = Double.NaN;
        public double maxAbsDepthDiffMm  = Double.NaN;

        // Optional real-USG negative control frames (never synthetic black/noise)
        public String negativeFrameSource = "NOT_PROVIDED_USE_VIDEO_REPLAY";
        public int negativeFramesTested = 0;
        public int negativeFalsePositives = -1;
    }

    /**
     * Memuat citra USG asli dari assets/benchmark_frames secara proporsional (aspect-ratio preserved)
     * ke dalam area ROI kanvas 1280x800 (profil kalibrasi SM_T295_D20) tanpa distorsi aspek.
     */
    private static List<Bitmap> loadAspectPreservedTestFrames(Context context, List<String> outNames) {
        List<Bitmap> bitmaps = new ArrayList<>();
        AssetManager am = context.getAssets();
        String[] sampleNames = {
                "benchmark_frames/frame_01.png",
                "benchmark_frames/frame_02.png",
                "benchmark_frames/frame_03.png",
                "benchmark_frames/frame_04.png",
                "benchmark_frames/frame_05.png"
        };

        for (String name : sampleNames) {
            try (InputStream is = am.open(name)) {
                Bitmap decoded = BitmapFactory.decodeStream(is);
                if (decoded != null) {
                    Bitmap screenBmp = Bitmap.createBitmap(SCREEN_W, SCREEN_H, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(screenBmp);
                    canvas.drawColor(Color.BLACK);

                    float scale = Math.min((float) ROI_WIDTH / decoded.getWidth(),
                            (float) ROI_HEIGHT / decoded.getHeight());
                    int dstW = Math.max(1, Math.round(decoded.getWidth() * scale));
                    int dstH = Math.max(1, Math.round(decoded.getHeight() * scale));
                    int dstL = ROI_LEFT + (ROI_WIDTH - dstW) / 2;
                    int dstT = ROI_TOP + (ROI_HEIGHT - dstH) / 2;

                    android.graphics.Rect src = new android.graphics.Rect(0, 0, decoded.getWidth(), decoded.getHeight());
                    android.graphics.Rect dst = new android.graphics.Rect(dstL, dstT, dstL + dstW, dstT + dstH);
                    canvas.drawBitmap(decoded, src, dst, null);
                    bitmaps.add(screenBmp);
                    if (outNames != null) outNames.add(name);
                    decoded.recycle();
                }
            } catch (Exception e) {
                Log.w("CandidateBenchmark", "Gagal memuat asset " + name + ": " + e.getMessage());
            }
        }
        return bitmaps;
    }

    /**
     * Memuat frame USG negatif ASLI (opsional) jika disediakan pengguna di
     * externalFilesDir/negative_usg_frames/*.png|*.jpg.
     * Sesuai protokol ilmiah, TIDAK PERNAH membuat frame hitam/noise sintetis.
     */
    private static List<Bitmap> loadOptionalRealNegativeUsgFrames(Context context, String[] outSourceDesc) {
        List<Bitmap> negBitmaps = new ArrayList<>();
        File base = context.getExternalFilesDir(null);
        if (base == null) base = context.getFilesDir();
        File negDir = new File(base, "negative_usg_frames");
        if (!negDir.isDirectory()) {
            outSourceDesc[0] = "NOT_PROVIDED_IN_STATIC_BENCHMARK (use 2-pass ReplayActivity on real no-vein USG video segments)";
            return negBitmaps;
        }
        File[] files = negDir.listFiles((d, name) -> {
            String lower = name.toLowerCase(Locale.US);
            return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
        });
        if (files == null || files.length == 0) {
            outSourceDesc[0] = "EMPTY_DIR:" + negDir.getAbsolutePath() + " (use 2-pass ReplayActivity on real no-vein USG video segments)";
            return negBitmaps;
        }
        Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        for (File f : files) {
            Bitmap decoded = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (decoded == null) continue;
            if (decoded.getWidth() == SCREEN_W && decoded.getHeight() == SCREEN_H) {
                negBitmaps.add(decoded);
            } else {
                Bitmap screenBmp = Bitmap.createBitmap(SCREEN_W, SCREEN_H, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(screenBmp);
                canvas.drawColor(Color.BLACK);
                float scale = Math.min((float) ROI_WIDTH / decoded.getWidth(),
                        (float) ROI_HEIGHT / decoded.getHeight());
                int dstW = Math.max(1, Math.round(decoded.getWidth() * scale));
                int dstH = Math.max(1, Math.round(decoded.getHeight() * scale));
                int dstL = ROI_LEFT + (ROI_WIDTH - dstW) / 2;
                int dstT = ROI_TOP + (ROI_HEIGHT - dstH) / 2;
                canvas.drawBitmap(decoded,
                        new android.graphics.Rect(0, 0, decoded.getWidth(), decoded.getHeight()),
                        new android.graphics.Rect(dstL, dstT, dstL + dstW, dstT + dstH), null);
                negBitmaps.add(screenBmp);
                decoded.recycle();
            }
        }
        outSourceDesc[0] = "REAL_USG_DIR:" + negDir.getAbsolutePath() + " (n=" + negBitmaps.size() + ")";
        return negBitmaps;
    }

    /**
     * Benchmark head-to-head antara Baseline (YoloV8_320.tflite) dan Kandidat
     * (YoloV8nSeg_320_candidate_20261217_052213.tflite) pada input yang identik.
     */
    public static List<HeadToHeadResult> runCandidateHeadToHead(Context context) {
        final String H2H_TAG = "CandidateBenchmark";
        Log.i(H2H_TAG, "==========================================================================");
        Log.i(H2H_TAG, "   HEAD-TO-HEAD BENCHMARK: BASELINE vs CANDIDATE YOLOv8n-seg 320 (FP32)   ");
        Log.i(H2H_TAG, "==========================================================================");
        Log.i(H2H_TAG, "Perangkat : " + Build.MANUFACTURER + " " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")");
        Log.i(H2H_TAG, "Baseline  : " + YoloDetector.DEFAULT_MODEL_PATH);
        Log.i(H2H_TAG, "Candidate : " + YoloDetector.CANDIDATE_MODEL_PATH);
        Log.i(H2H_TAG, "Protokol  : " + WARMUP_FRAMES + " warm-up + " + MEASURE_FRAMES + " steady-state frames (1280x800 SM_T295_D20)");

        List<String> frameNames = new ArrayList<>();
        List<Bitmap> testBitmaps = loadAspectPreservedTestFrames(context, frameNames);
        if (testBitmaps.isEmpty()) {
            Log.e(H2H_TAG, "Benchmark dibatalkan: tidak ada frame USG asli di assets/benchmark_frames.");
            return new ArrayList<>();
        }

        String[] negSourceDesc = new String[1];
        List<Bitmap> realNegFrames = loadOptionalRealNegativeUsgFrames(context, negSourceDesc);
        Log.i(H2H_TAG, "Negative frame source: " + negSourceDesc[0]);

        boolean gpuSupported = false;
        try {
            org.tensorflow.lite.gpu.CompatibilityList compat = new org.tensorflow.lite.gpu.CompatibilityList();
            gpuSupported = compat.isDelegateSupportedOnThisDevice();
        } catch (Throwable t) {
            Log.w(H2H_TAG, "GPU CompatibilityList check error: " + t.getMessage());
        }
        Log.i(H2H_TAG, "TFLite GPU Delegate supported on this device: " + gpuSupported);

        List<ExperimentDef> plan = new ArrayList<>();
        // 1. Konfigurasi default produksi: CPU 4T, useXnnpack=false
        plan.add(new ExperimentDef("BL_CPU4_REF", "Baseline CPU 4T (XNNPACK=false)",
                YoloDetector.DEFAULT_MODEL_PATH, 4, false, false, false));
        plan.add(new ExperimentDef("CD_CPU4_REF", "Candidate CPU 4T (XNNPACK=false)",
                YoloDetector.CANDIDATE_MODEL_PATH, 4, false, false, false));
        // 2. Pembanding XNNPACK: CPU 4T, useXnnpack=true
        plan.add(new ExperimentDef("BL_CPU4_XNN", "Baseline CPU 4T (XNNPACK=true)",
                YoloDetector.DEFAULT_MODEL_PATH, 4, true, false, false));
        plan.add(new ExperimentDef("CD_CPU4_XNN", "Candidate CPU 4T (XNNPACK=true)",
                YoloDetector.CANDIDATE_MODEL_PATH, 4, true, false, false));
        // 3. Opsional GPU Delegate (hanya dijalankan penuh bila kompatibel agar tidak menyamarkan fallback CPU)
        plan.add(new ExperimentDef("BL_GPU", "Baseline GPU Delegate (FP16)",
                YoloDetector.DEFAULT_MODEL_PATH, 4, false, false, true));
        plan.add(new ExperimentDef("CD_GPU", "Candidate GPU Delegate (FP16)",
                YoloDetector.CANDIDATE_MODEL_PATH, 4, false, false, true));

        List<HeadToHeadResult> results = new ArrayList<>();
        HeadToHeadResult refBaseline = null;

        for (int idx = 0; idx < plan.size(); idx++) {
            ExperimentDef exp = plan.get(idx);
            if (exp.enableGpu && !gpuSupported) {
                Log.i(H2H_TAG, ">>> Melewati [" + exp.id + "] karena CompatibilityList menyatakan GPU Delegate tidak didukung perangkat ini.");
                HeadToHeadResult skipped = new HeadToHeadResult();
                skipped.config = exp;
                skipped.skippedUnsupportedGpu = true;
                skipped.runtimeDelegate = "GPU_UNSUPPORTED_ON_DEVICE";
                skipped.negativeFrameSource = negSourceDesc[0];
                results.add(skipped);
                continue;
            }

            Log.i(H2H_TAG, "\n>>> Menjalankan Head-to-Head [" + exp.id + "]: " + exp.name);
            HeadToHeadResult r = runSingleHeadToHead(context, exp, testBitmaps, realNegFrames, negSourceDesc[0]);
            if (r != null) {
                if ("BL_CPU4_REF".equals(exp.id)) {
                    refBaseline = r;
                    computePairedHeadToHeadAgreement(refBaseline, r);
                } else if (refBaseline != null) {
                    computePairedHeadToHeadAgreement(refBaseline, r);
                }
                results.add(r);
            }

            if (idx < plan.size() - 1) {
                try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
            }
        }

        exportHeadToHeadResults(context, results, frameNames);

        for (Bitmap b : testBitmaps) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
        for (Bitmap b : realNegFrames) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
        return results;
    }

    private static HeadToHeadResult runSingleHeadToHead(Context context,
                                                        ExperimentDef exp,
                                                        List<Bitmap> testBitmaps,
                                                        List<Bitmap> realNegFrames,
                                                        String negSourceDesc) {
        final String H2H_TAG = "CandidateBenchmark";
        YoloDetector.RuntimeConfig cfg = new YoloDetector.RuntimeConfig(
                exp.modelPath, exp.numThreads, exp.useXnnpack, exp.enableNnapi, exp.enableGpu,
                YoloDetector.CoordScale.AUTO_ON_LOAD);

        long t0 = SystemClock.elapsedRealtimeNanos();
        YoloDetector detector;
        try {
            detector = new YoloDetector(context, cfg);
        } catch (Throwable t) {
            Log.e(H2H_TAG, "Gagal inisialisasi " + exp.id + ": " + t.getMessage(), t);
            return null;
        }
        double totalInitMs = (SystemClock.elapsedRealtimeNanos() - t0) / 1_000_000.0;

        HeadToHeadResult res = new HeadToHeadResult();
        res.config = exp;
        res.coordScaleMode = detector.getCoordScaleMode();
        res.resolvedCoordScale = detector.isCoordsNormalized() ? "NORMALIZED_0_1" : "PIXEL_320";
        res.loadMs = detector.getModelLoadMs();
        res.probeMs = detector.getCoordProbeMs();
        res.totalInitMs = totalInitMs;
        res.runtimeDelegate = detector.getDelegateName();
        res.measuredFrames = MEASURE_FRAMES;
        res.batteryTempStartC = getBatteryTemperature(context);
        res.negativeFrameSource = negSourceDesc;

        try (android.content.res.AssetFileDescriptor fd = context.getAssets().openFd(exp.modelPath)) {
            res.modelSizeBytes = fd.getLength();
        } catch (Exception ignored) {
            res.modelSizeBytes = 0;
        }

        Log.i(H2H_TAG, String.format(Locale.US,
                "[%s] Loaded %s (%.2f MB) | Delegate=%s | Scale=%s | load_ms=%.2f probe_ms=%.2f total_init_ms=%.2f",
                exp.id, exp.modelPath, res.modelSizeBytes / (1024.0 * 1024.0),
                res.runtimeDelegate, res.resolvedCoordScale, res.loadMs, res.probeMs, res.totalInitMs));

        YoloDetector.StageTimings timings = new YoloDetector.StageTimings();

        // Warm-up 30 frames
        for (int i = 0; i < WARMUP_FRAMES; i++) {
            Bitmap bmp = testBitmaps.get(i % testBitmaps.size());
            List<YoloDetector.Detection> dets = detector.detect(bmp, ROI_LEFT, ROI_TOP, ROI_WIDTH, ROI_HEIGHT, timings);
            recycleDetections(dets);
        }

        long[] preNs  = new long[MEASURE_FRAMES];
        long[] infNs  = new long[MEASURE_FRAMES];
        long[] postNs = new long[MEASURE_FRAMES];
        long[] maskNs = new long[MEASURE_FRAMES];
        long[] pipeNs = new long[MEASURE_FRAMES];

        int detCount = 0;
        double sumConf = 0.0;
        int depthCount = 0;
        double sumDepthMm = 0.0;

        long tWall0 = SystemClock.elapsedRealtimeNanos();
        for (int i = 0; i < MEASURE_FRAMES; i++) {
            Bitmap bmp = testBitmaps.get(i % testBitmaps.size());
            long tP0 = SystemClock.elapsedRealtimeNanos();
            List<YoloDetector.Detection> rawDets = detector.detect(bmp, ROI_LEFT, ROI_TOP, ROI_WIDTH, ROI_HEIGHT, timings);
            long tP1 = SystemClock.elapsedRealtimeNanos();

            preNs[i]  = timings.preprocessNs;
            infNs[i]  = timings.inferenceNs;
            postNs[i] = timings.postprocessNs;
            maskNs[i] = timings.maskDecodeNs;
            pipeNs[i] = tP1 - tP0;

            YoloDetector.Detection best = (rawDets != null && !rawDets.isEmpty()) ? rawDets.get(0) : null;
            if (best != null) {
                detCount++;
                sumConf += best.rawConfidence;
                res.rawDetected[i] = true;
                res.rawConf[i] = best.rawConfidence;
                res.rawBboxes[i][0] = best.rawLeft;
                res.rawBboxes[i][1] = best.rawTop;
                res.rawBboxes[i][2] = best.rawRight;
                res.rawBboxes[i][3] = best.rawBottom;
                res.rawProtoMasks[i] = best.protoMaskBits;
                res.rawDepthValid[i] = best.depthValid;
                res.rawAntMm[i] = best.anteriorDepthMm;
                res.rawCenterMm[i] = best.centerDepthMm;
                res.rawPostMm[i] = best.posteriorDepthMm;
                res.rawDiamMm[i] = best.veinDiameterDepthAxisMm;
                if (best.depthValid && Float.isFinite(best.centerDepthMm)) {
                    depthCount++;
                    sumDepthMm += best.centerDepthMm;
                }
            }
            recycleDetections(rawDets);
        }
        res.wallClockSec = (SystemClock.elapsedRealtimeNanos() - tWall0) / 1_000_000_000.0;
        res.actualFps = res.wallClockSec > 0 ? (MEASURE_FRAMES / res.wallClockSec) : 0.0;

        res.sPreprocess  = computeStats("Preprocess", preNs);
        res.sInference   = computeStats("Inference", infNs);
        res.sPostprocess = computeStats("Postprocess", postNs);
        res.sMaskDecode  = computeStats("MaskDecode", maskNs);
        res.sPipeline    = computeStats("Pipeline", pipeNs);

        res.rawDetectedCount = detCount;
        res.meanRawConf = detCount > 0 ? (sumConf / detCount) : 0.0;
        res.depthValidCount = depthCount;
        res.meanCenterDepthMm = depthCount > 0 ? (sumDepthMm / depthCount) : Double.NaN;

        // Evaluasi kontrol negatif USG asli HANYA bila direktori real-USG negative disediakan
        if (!realNegFrames.isEmpty()) {
            int fp = 0;
            for (Bitmap negBmp : realNegFrames) {
                List<YoloDetector.Detection> negDets = detector.detect(negBmp, ROI_LEFT, ROI_TOP, ROI_WIDTH, ROI_HEIGHT, null);
                if (negDets != null && !negDets.isEmpty()) fp++;
                recycleDetections(negDets);
            }
            res.negativeFramesTested = realNegFrames.size();
            res.negativeFalsePositives = fp;
        }

        detector.close();
        res.batteryTempEndC = getBatteryTemperature(context);
        res.pssMemMb = getPssMemMb();

        Log.i(H2H_TAG, String.format(Locale.US,
                ">>> [%s] Done: load=%.2fms probe=%.2fms | Med(prep=%.2f, inf=%.2f, post=%.2f, mask=%.2f, pipe=%.2f)ms | p95=%.2fms | FPS=%.2f | Det=%d/%d (conf=%.3f) | Temp=%.1f->%.1fC | PSS=%dMB",
                exp.id, res.loadMs, res.probeMs,
                res.sPreprocess.medianMs, res.sInference.medianMs, res.sPostprocess.medianMs,
                res.sMaskDecode.medianMs, res.sPipeline.medianMs, res.sPipeline.p95Ms,
                res.actualFps, res.rawDetectedCount, res.measuredFrames, res.meanRawConf,
                res.batteryTempStartC, res.batteryTempEndC, res.pssMemMb));
        return res;
    }

    private static void recycleDetections(List<YoloDetector.Detection> dets) {
        if (dets == null) return;
        for (YoloDetector.Detection d : dets) {
            if (d != null && d.maskBitmap != null && !d.maskBitmap.isRecycled()) {
                d.maskBitmap.recycle();
            }
        }
    }

    private static void computePairedHeadToHeadAgreement(HeadToHeadResult ref, HeadToHeadResult cur) {
        int bothDet = 0;
        double sumBoxIoU = 0.0;
        double sumMaskIoU = 0.0;
        int bothDepth = 0;
        double sumAbsDepth = 0.0;
        double maxAbsDepth = 0.0;

        for (int i = 0; i < MEASURE_FRAMES; i++) {
            if (ref.rawDetected[i] && cur.rawDetected[i]) {
                bothDet++;
                sumBoxIoU += boxIoU4(ref.rawBboxes[i], cur.rawBboxes[i]);
                sumMaskIoU += YoloDetector.computeProtoMaskIoU(ref.rawProtoMasks[i], cur.rawProtoMasks[i]);

                if (ref.rawDepthValid[i] && cur.rawDepthValid[i]
                        && Float.isFinite(ref.rawCenterMm[i]) && Float.isFinite(cur.rawCenterMm[i])) {
                    double diff = Math.abs(ref.rawCenterMm[i] - cur.rawCenterMm[i]);
                    bothDepth++;
                    sumAbsDepth += diff;
                    if (diff > maxAbsDepth) maxAbsDepth = diff;
                }
            }
        }
        cur.pairedBothDetected = bothDet;
        cur.meanRawBboxIoU = bothDet > 0 ? (sumBoxIoU / bothDet) : 0.0;
        cur.meanProtoMaskIoU = bothDet > 0 ? (sumMaskIoU / bothDet) : 0.0;
        cur.pairedBothDepthValid = bothDepth;
        cur.meanAbsDepthDiffMm = bothDepth > 0 ? (sumAbsDepth / bothDepth) : Double.NaN;
        cur.maxAbsDepthDiffMm = bothDepth > 0 ? maxAbsDepth : Double.NaN;
    }

    private static double boxIoU4(float[] a, float[] b) {
        float xA = Math.max(a[0], b[0]);
        float yA = Math.max(a[1], b[1]);
        float xB = Math.min(a[2], b[2]);
        float yB = Math.min(a[3], b[3]);
        float inter = Math.max(0f, xB - xA) * Math.max(0f, yB - yA);
        float areaA = Math.max(0f, a[2] - a[0]) * Math.max(0f, a[3] - a[1]);
        float areaB = Math.max(0f, b[2] - b[0]) * Math.max(0f, b[3] - b[1]);
        float uni = areaA + areaB - inter;
        return uni > 0f ? (inter / uni) : 0.0;
    }

    private static void exportHeadToHeadResults(Context context,
                                                List<HeadToHeadResult> results,
                                                List<String> frameNames) {
        final String H2H_TAG = "CandidateBenchmark";
        File dir = context.getExternalFilesDir(null);
        if (dir == null) dir = context.getFilesDir();

        File csvFile = new File(dir, "candidate_head_to_head_benchmark.csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            pw.println("config_id,config_name,model_path,model_size_mb,delegate,coord_scale,skipped_gpu,"
                    + "load_ms,probe_ms,total_init_ms,"
                    + "prep_p50_ms,inf_p50_ms,inf_mean_ms,inf_p95_ms,post_p50_ms,mask_p50_ms,pipe_p50_ms,pipe_p95_ms,actual_fps,"
                    + "raw_det_count,measured_frames,mean_raw_conf,paired_both_det,mean_bbox_iou_vs_bl,mean_mask_iou_vs_bl,"
                    + "depth_valid_count,mean_center_depth_mm,mean_abs_depth_diff_mm,max_abs_depth_diff_mm,"
                    + "neg_source,neg_frames_tested,neg_fp_count,temp_start_c,temp_end_c,pss_mb");

            for (HeadToHeadResult r : results) {
                if (r.skippedUnsupportedGpu) {
                    pw.printf(Locale.US,
                            "%s,\"%s\",%s,0.00,\"%s\",SKIPPED,true,0.00,0.00,0.00,"
                                    + "0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,0.00,"
                                    + "0,0,0.000,0,0.000,0.000,0,NaN,NaN,NaN,\"%s\",0,-1,-1.0,-1.0,-1%n",
                            r.config.id, r.config.name, r.config.modelPath,
                            r.runtimeDelegate, r.negativeFrameSource);
                    continue;
                }
                pw.printf(Locale.US,
                        "%s,\"%s\",%s,%.2f,\"%s\",%s,false,"
                                + "%.2f,%.2f,%.2f,"
                                + "%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.2f,"
                                + "%d,%d,%.4f,%d,%.4f,%.4f,"
                                + "%d,%.3f,%.3f,%.3f,"
                                + "\"%s\",%d,%d,%.1f,%.1f,%d%n",
                        r.config.id, r.config.name, r.config.modelPath,
                        r.modelSizeBytes / (1024.0 * 1024.0), r.runtimeDelegate, r.resolvedCoordScale,
                        r.loadMs, r.probeMs, r.totalInitMs,
                        r.sPreprocess.medianMs, r.sInference.medianMs, r.sInference.meanMs, r.sInference.p95Ms,
                        r.sPostprocess.medianMs, r.sMaskDecode.medianMs, r.sPipeline.medianMs, r.sPipeline.p95Ms,
                        r.actualFps,
                        r.rawDetectedCount, r.measuredFrames, r.meanRawConf,
                        r.pairedBothDetected, r.meanRawBboxIoU, r.meanProtoMaskIoU,
                        r.depthValidCount, r.meanCenterDepthMm, r.meanAbsDepthDiffMm, r.maxAbsDepthDiffMm,
                        r.negativeFrameSource, r.negativeFramesTested, r.negativeFalsePositives,
                        r.batteryTempStartC, r.batteryTempEndC, r.pssMemMb);
            }
            Log.i(H2H_TAG, "HEAD_TO_HEAD_CSV=" + csvFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(H2H_TAG, "Gagal menulis candidate_head_to_head_benchmark.csv: " + e.getMessage());
        }

        // Ekspor perbandingan sampel unik benchmark_frames pada konfigurasi default (BL_CPU4_REF vs CD_CPU4_REF)
        HeadToHeadResult blDef = null, cdDef = null;
        for (HeadToHeadResult r : results) {
            if ("BL_CPU4_REF".equals(r.config.id) && !r.skippedUnsupportedGpu) blDef = r;
            if ("CD_CPU4_REF".equals(r.config.id) && !r.skippedUnsupportedGpu) cdDef = r;
        }
        if (blDef != null && cdDef != null && !frameNames.isEmpty()) {
            File sampleCsv = new File(dir, "candidate_head_to_head_unique_frames.csv");
            int nUnique = Math.min(frameNames.size(), MEASURE_FRAMES);
            try (PrintWriter pw = new PrintWriter(new FileWriter(sampleCsv))) {
                pw.println("frame_asset,base_det,cand_det,base_conf,cand_conf,bbox_iou,mask_iou,"
                        + "base_center_mm,cand_center_mm,abs_depth_diff_mm,base_diam_mm,cand_diam_mm");
                for (int i = 0; i < nUnique; i++) {
                    double bIou = (blDef.rawDetected[i] && cdDef.rawDetected[i])
                            ? boxIoU4(blDef.rawBboxes[i], cdDef.rawBboxes[i]) : 0.0;
                    double mIou = (blDef.rawDetected[i] && cdDef.rawDetected[i])
                            ? YoloDetector.computeProtoMaskIoU(blDef.rawProtoMasks[i], cdDef.rawProtoMasks[i]) : 0.0;
                    double dDiff = (blDef.rawDepthValid[i] && cdDef.rawDepthValid[i])
                            ? Math.abs(blDef.rawCenterMm[i] - cdDef.rawCenterMm[i]) : Double.NaN;
                    pw.printf(Locale.US, "%s,%b,%b,%.4f,%.4f,%.4f,%.4f,%.3f,%.3f,%.3f,%.3f,%.3f%n",
                            frameNames.get(i), blDef.rawDetected[i], cdDef.rawDetected[i],
                            blDef.rawConf[i], cdDef.rawConf[i], bIou, mIou,
                            blDef.rawCenterMm[i], cdDef.rawCenterMm[i], dDiff,
                            blDef.rawDiamMm[i], cdDef.rawDiamMm[i]);
                }
                Log.i(H2H_TAG, "HEAD_TO_HEAD_SAMPLES_CSV=" + sampleCsv.getAbsolutePath());
            } catch (Exception e) {
                Log.e(H2H_TAG, "Gagal menulis candidate_head_to_head_unique_frames.csv: " + e.getMessage());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n====================================================================================================================================\n");
        sb.append("                          HEAD-TO-HEAD SUMMARY: BASELINE vs CANDIDATE YOLOv8n-seg 320                                               \n");
        sb.append("====================================================================================================================================\n");
        sb.append(String.format(Locale.US, "%-12s | %-7s | %-7s | %-8s | %-8s | %-6s | %-7s | %-6s | %-7s | %-7s | %-8s%n",
                "Config", "LoadMs", "ProbeMs", "InfP50", "PipeP50", "FPS", "Det/200", "Conf", "BoxIoU", "MaskIoU", "|dDepth|"));
        sb.append("------------------------------------------------------------------------------------------------------------------------------------\n");
        for (HeadToHeadResult r : results) {
            if (r.skippedUnsupportedGpu) {
                sb.append(String.format(Locale.US, "%-12s | SKIPPED (GPU Delegate unsupported on device)%n", r.config.id));
                continue;
            }
            sb.append(String.format(Locale.US,
                    "%-12s | %7.2f | %7.2f | %8.2f | %8.2f | %6.2f | %3d/%-3d | %6.3f | %7.3f | %7.3f | %6.3fmm%n",
                    r.config.id, r.loadMs, r.probeMs, r.sInference.medianMs, r.sPipeline.medianMs,
                    r.actualFps, r.rawDetectedCount, r.measuredFrames, r.meanRawConf,
                    r.meanRawBboxIoU, r.meanProtoMaskIoU, r.meanAbsDepthDiffMm));
        }
        sb.append("====================================================================================================================================\n");
        Log.i(H2H_TAG, sb.toString());
    }
}

