# Depth Formula Audit

Date: 2026-11-30

## Scope

The active production path is `VeinDetectionService` → `YoloDetector` →
`OverlayView`. The detector receives a captured source frame, crops a SonoStar
ROI, letterboxes it to 320×320, and inverse-maps YOLO coordinates back to source
frame coordinates.

## Formula before this correction

In `YoloDetector.buildDetections()` the previous implementation was:

```text
cyRel   = det.cy - roiTop
depthMm = clamp((cyRel / roiHeight) * 20.0, 0.0, 20.0)
```

`det.cy` is the center Y of the YOLO bounding box. During proposal parsing,
`det.cy` had already been inverse-letterboxed and translated by `roiTop`, so it
was in captured source/screen-frame pixel coordinates. The formula therefore
used the bbox center relative to the ROI top, not a lumen/mask reference.

The constant `20.0` was `DEPTH_SCALE_MM`. It was not derived in code from a
SonoStar ruler measurement or a stored scan-window calibration. It was an
assumption that the ROI height represented 20 mm. Consequently the old value
could look plausible while being wrong if the ROI did not exactly equal the
physical ultrasound scan window, if the skin line was offset, or if the bbox
was asymmetric around the lumen.

## Coordinate trace

```text
captured source frame (screen bitmap)
  → ROI crop: roiLeft, roiTop, roiWidth, roiHeight
  → letterbox to 320×320
  → YOLO output/model coordinates
  → inverse letterbox: ROI coordinates
  → add ROI offset: source-frame coordinates
  → OverlayView: display coordinates for drawing only
```

The depth calculation must stop at source-frame coordinates. Android view
coordinates are used only to draw the overlay and are not used for millimetre
conversion.

## Formula after this correction

The calibrated geometry is stored in `DepthCalibration`:

```text
profile = SonoStarCalibrationProfile(1280, 800,
                                     scanOriginY=56,
                                     scanBottomY=416,
                                     skinSurfaceY=56,
                                     physicalDepthMm=20.0)
mmPerPixel = profile.physicalDepthMm
              / (profile.scanBottomY - profile.scanOriginY)
```

The primary vein reference is the centroid of the largest connected component
of the decoded foreground mask. The component's anterior and posterior Y
boundaries are also retained. Because the decoded mask is rendered exactly into
the source bounding box, its measurements are mapped as:

```text
yVein = bboxTop + maskYNormalized * (bboxBottom - bboxTop)
anteriorDepthMm = (veinAnteriorY - skinSurfaceY) * mmPerPixel
centerDepthMm = (veinCenterY - skinSurfaceY) * mmPerPixel
posteriorDepthMm = (veinPosteriorY - skinSurfaceY) * mmPerPixel
diameterDepthAxisMm = posteriorDepthMm - anteriorDepthMm
```

The result is invalid (`NaN`) when the mask is empty, the primary component is
too small, the calibration profile is unknown, the vein is above the skin line,
or a reference is outside the calibrated scan interval. `OverlayView` displays
`Depth: --` for invalid depth.

## Reference-point decision

The bbox center remains available for detection and tracking, but is no longer
used for physical depth. The mask centroid is preferred because it represents
the segmented lumen/foreground rather than the arbitrary extent of a box.
The mask centroid is a geometric proxy; it is not a clinical lumen centerline
unless validated against manually reviewed annotations.

## Other code paths

- `VeinKalmanTracker` and `VeinOpticalFlowTracker` carry the detector's depth
  value forward during their existing temporal states; their tracking math was
  not changed.
- `OverlayView` formats the value and now hides invalid values.
- `UNetDetector` contains an older inactive path using
  `((cyScreen - roiTop) / roiHeight) * SONOSTAR_DEPTH_MM`.
- `ResUNetDetector` contains an older inactive path using the same bbox-center
  conversion. Neither class is instantiated by `VeinDetectionService`; changing
  them would not change the displayed depth in the shipped YOLO path. They are
  retained as legacy alternatives and are explicitly excluded from the active
  depth result until those model paths are reactivated and calibrated separately.

## Debug mode

Launch `MainActivity` with:

```bash
adb shell am start -n com.example.usgandroidapp/.MainActivity --ez depth_debug true
```

When enabled, Logcat tag `DepthCalibration` prints source size, scan top and
bottom, skin Y, mask-reference Y, pixel distance, mm/px, and final depth.

## Calibration limitation

The captured SonoStar frames inspected in this repository show `D:20mm` and a
horizontal depth ruler. The current calibration records the 1280×800 source
profile and 20-mm setting. If the SonoStar depth setting, layout, zoom, crop,
or source dimensions change, the calibration must be repeated; the code
intentionally rejects unknown geometry instead of reusing this profile.
