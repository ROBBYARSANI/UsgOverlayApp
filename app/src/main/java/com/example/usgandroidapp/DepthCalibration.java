package com.example.usgandroidapp;

import android.graphics.Bitmap;
import android.util.Log;

import java.util.Locale;

/** Physical SonoStar calibration and mask-derived vessel-wall geometry. */
public final class DepthCalibration {
    private static final String TAG = "DepthCalibration";

    private DepthCalibration() {}

    /** Explicit calibration profile; never infer physical depth from dp/density. */
    public static final class SonoStarCalibrationProfile {
        public final int sourceWidth;
        public final int sourceHeight;
        public final float scanOriginY;
        public final float scanBottomY;
        public final float skinSurfaceY;
        public final float physicalDepthMm;
        public final float mmPerPixel;
        public final String depthSetting;
        public final String calibrationSource;

        public SonoStarCalibrationProfile(int sourceWidth, int sourceHeight,
                                          float scanOriginY, float scanBottomY,
                                          float skinSurfaceY, float physicalDepthMm,
                                          String depthSetting, String calibrationSource) {
            this.sourceWidth = sourceWidth;
            this.sourceHeight = sourceHeight;
            this.scanOriginY = scanOriginY;
            this.scanBottomY = scanBottomY;
            this.skinSurfaceY = skinSurfaceY;
            this.physicalDepthMm = physicalDepthMm;
            this.mmPerPixel = (scanBottomY > scanOriginY && physicalDepthMm > 0f)
                    ? physicalDepthMm / (scanBottomY - scanOriginY) : Float.NaN;
            this.depthSetting = depthSetting;
            this.calibrationSource = calibrationSource;
        }

        public boolean matches(int width, int height) {
            return width == sourceWidth && height == sourceHeight;
        }

        public boolean isValid() {
            return sourceWidth > 0 && sourceHeight > 0
                    && scanBottomY > scanOriginY
                    && skinSurfaceY >= scanOriginY
                    && skinSurfaceY <= scanBottomY
                    && Float.isFinite(mmPerPixel);
        }
    }

    /** First validated profile: SM-T295 landscape capture, SonoStar D:20mm. */
    public static final SonoStarCalibrationProfile SM_T295_D20 =
            new SonoStarCalibrationProfile(
                    1280, 800,
                    56f, 416f,
                    // Explicit manual/session skin reference. Available captures
                    // do not resolve a repeatable offset below scan origin.
                    56f,
                    20f,
                    "D:20mm",
                    "SonoStar ruler + manual skin-line review; skin offset unresolved");

    public static SonoStarCalibrationProfile profileForSource(int width, int height) {
        return SM_T295_D20.matches(width, height) ? SM_T295_D20 : null;
    }

    public static final class Geometry {
        public final SonoStarCalibrationProfile profile;
        public final int sourceWidth;
        public final int sourceHeight;
        public final float scanTopPx;
        public final float scanBottomPx;
        public final float skinY;
        public final float scanHeightPx;
        public final float mmPerPixel;

        private Geometry(SonoStarCalibrationProfile profile, int width, int height) {
            this.profile = profile;
            this.sourceWidth = width;
            this.sourceHeight = height;
            this.scanTopPx = profile == null ? Float.NaN : profile.scanOriginY;
            this.scanBottomPx = profile == null ? Float.NaN : profile.scanBottomY;
            this.skinY = profile == null ? Float.NaN : profile.skinSurfaceY;
            this.scanHeightPx = profile == null ? Float.NaN : profile.scanBottomY - profile.scanOriginY;
            this.mmPerPixel = profile == null ? Float.NaN : profile.mmPerPixel;
        }

        public boolean isValid() {
            return profile != null && profile.isValid()
                    && profile.matches(sourceWidth, sourceHeight);
        }
    }

    public static Geometry fromSourceFrame(int sourceWidth, int sourceHeight) {
        return new Geometry(profileForSource(sourceWidth, sourceHeight), sourceWidth, sourceHeight);
    }

    public static final class MaskGeometry {
        public final boolean valid;
        public final float veinAnteriorY;
        public final float veinCenterY;
        public final float veinPosteriorY;
        /** Short aliases retained for concise call sites. */
        public final float anteriorY;
        public final float centerY;
        public final float posteriorY;
        public final int componentArea;

        private MaskGeometry(boolean valid, float anteriorY, float centerY,
                             float posteriorY, int componentArea) {
            this.valid = valid;
            this.veinAnteriorY = anteriorY;
            this.veinCenterY = centerY;
            this.veinPosteriorY = posteriorY;
            this.anteriorY = anteriorY;
            this.centerY = centerY;
            this.posteriorY = posteriorY;
            this.componentArea = componentArea;
        }

        public static MaskGeometry invalid() {
            return new MaskGeometry(false, Float.NaN, Float.NaN, Float.NaN, 0);
        }
    }

    /**
     * Extracts the largest connected foreground component from a decoded mask.
     * All Y values returned are source-frame coordinates. Bounding-box dimensions
     * are used only as the mask-to-source mapping, never as vessel-wall geometry.
     */
    public static MaskGeometry mainMaskGeometry(Bitmap mask, float bboxTop,
                                                float bboxBottom) {
        if (mask == null || mask.isRecycled() || mask.getWidth() <= 0
                || mask.getHeight() <= 0 || bboxBottom <= bboxTop) {
            return MaskGeometry.invalid();
        }
        int width = mask.getWidth();
        int height = mask.getHeight();
        int[] pixels = new int[width * height];
        mask.getPixels(pixels, 0, width, 0, 0, width, height);
        boolean[] foreground = new boolean[pixels.length];
        int total = 0;
        for (int i = 0; i < pixels.length; i++) {
            foreground[i] = ((pixels[i] >>> 24) & 0xff) != 0;
            if (foreground[i]) total++;
        }
        if (total < 4) return MaskGeometry.invalid();

        boolean[] visited = new boolean[pixels.length];
        int[] best = new int[total];
        int bestCount = 0;
        int[] stack = new int[pixels.length];
        int[] component = new int[pixels.length];
        int[] dx = {-1, 0, 1, -1, 1, -1, 0, 1};
        int[] dy = {-1, -1, -1, 0, 0, 1, 1, 1};

        for (int start = 0; start < pixels.length; start++) {
            if (!foreground[start] || visited[start]) continue;
            int sp = 0, count = 0;
            stack[sp++] = start;
            visited[start] = true;
            while (sp > 0) {
                int index = stack[--sp];
                component[count++] = index;
                int x = index % width;
                int y = index / width;
                for (int k = 0; k < 8; k++) {
                    int nx = x + dx[k], ny = y + dy[k];
                    if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
                    int ni = ny * width + nx;
                    if (foreground[ni] && !visited[ni]) {
                        visited[ni] = true;
                        stack[sp++] = ni;
                    }
                }
            }
            if (count > bestCount) {
                bestCount = count;
                System.arraycopy(component, 0, best, 0, count);
            }
        }
        // Reject isolated speckle components even when the largest component is tiny.
        if (bestCount < Math.max(4, total / 20)) return MaskGeometry.invalid();

        float minY = Float.POSITIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        double sumY = 0.0;
        for (int i = 0; i < bestCount; i++) {
            int index = best[i];
            float y = (index / width + 0.5f) / height;
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            sumY += y;
        }
        float span = bboxBottom - bboxTop;
        return new MaskGeometry(true,
                bboxTop + minY * span,
                bboxTop + (float) (sumY / bestCount) * span,
                bboxTop + maxY * span,
                bestCount);
    }

    public static float depthMm(float y, Geometry geometry) {
        if (geometry == null || !geometry.isValid() || !Float.isFinite(y)
                || y < geometry.scanTopPx || y > geometry.scanBottomPx) {
            return Float.NaN;
        }
        float value = (y - geometry.skinY) * geometry.mmPerPixel;
        return Float.isFinite(value) && value >= 0f
                && value <= geometry.profile.physicalDepthMm ? value : Float.NaN;
    }

    public static String debugString(Geometry geometry, MaskGeometry mask,
                                     float anteriorDepth, float centerDepth,
                                     float posteriorDepth) {
        if (geometry == null || !geometry.isValid()) {
            return "unknown calibration: source geometry is not a known profile";
        }
        return String.format(Locale.US,
                "source=%dx%d scanOriginY=%.2f skinSurfaceY=%.2f scanBottomY=%.2f "
                        + "anteriorY=%.2f centerY=%.2f posteriorY=%.2f mmPerPx=%.6f "
                        + "anteriorMm=%s centerMm=%s posteriorMm=%s",
                geometry.sourceWidth, geometry.sourceHeight,
                geometry.scanTopPx, geometry.skinY, geometry.scanBottomPx,
                mask == null ? Float.NaN : mask.anteriorY,
                mask == null ? Float.NaN : mask.centerY,
                mask == null ? Float.NaN : mask.posteriorY,
                geometry.mmPerPixel,
                format(anteriorDepth), format(centerDepth), format(posteriorDepth));
    }

    private static String format(float value) {
        return Float.isFinite(value) ? String.format(Locale.US, "%.3f", value) : "--";
    }

    public static void logDebug(Geometry geometry, MaskGeometry mask,
                                float anteriorDepth, float centerDepth,
                                float posteriorDepth) {
        Log.d(TAG, debugString(geometry, mask, anteriorDepth, centerDepth, posteriorDepth));
    }
}
