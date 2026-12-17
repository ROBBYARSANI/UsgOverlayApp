# Physical Vein Depth Validation & Vessel Wall Geometry v2

Date: 2026-11-30

## Scope and invariant pipeline

This phase changes only physical depth geometry and calibration metadata. YOLO
weights, confidence thresholds, anti-blink, EMA, Kalman, Lucas-Kanade, temporal
interpolation, and deployment configuration were not changed.

## 1. Scan origin versus skin surface

The concepts are now separate in code:

```text
scanOriginY   = profile.scanOriginY
skinSurfaceY  = profile.skinSurfaceY
veinAnteriorY = mask component minimum Y
veinCenterY   = mask component centroid Y
veinPosteriorY= mask component maximum Y
```

The inspected SonoStar frames show a superficial bright interface close to the
top of the scan window, but the available captures do not provide enough stable
contrast to estimate a repeatable sub-pixel offset below the scan origin. The
profile therefore uses an explicit manual/session skin reference equal to the
scan origin (`56 px` for the validated 1280×800 layout), with the limitation
recorded in the profile metadata. This is no longer an implicit assumption: a
future calibration can change `skinSurfaceY` independently without changing
`scanOriginY`.

Conclusion: **scanOriginY and skinSurfaceY are distinct concepts; they happen to
have the same value in the first profile because no reliable offset was
measurable from the available frames.**

## 2. Mask-derived vessel wall geometry

For each decoded mask, the implementation:

1. Builds an alpha foreground map.
2. Finds 8-connected components.
3. Keeps the largest component and rejects a component smaller than the noise
   minimum.
4. Maps that component from mask-local coordinates into source-frame Y using
   the detection box only as the mask placement transform.
5. Calculates anterior, centroid, and posterior Y from mask pixels.

Bounding-box top and bottom are not used as vessel-wall measurements.

The physical values are:

```text
anteriorDepthMm  = (veinAnteriorY  - skinSurfaceY) * mmPerPixel
centerDepthMm    = (veinCenterY    - skinSurfaceY) * mmPerPixel
posteriorDepthMm = (veinPosteriorY - skinSurfaceY) * mmPerPixel
diameterDepthAxisMm = posteriorDepthMm - anteriorDepthMm
```

The production label continues to show center depth. All three depths are kept
on the detector result and are printed by depth debug mode.

## 3. Explicit calibration profile

`DepthCalibration.SonoStarCalibrationProfile` currently contains:

| Field | First profile |
|---|---:|
| sourceWidth | 1280 px |
| sourceHeight | 800 px |
| scanOriginY | 56 px |
| scanBottomY | 416 px |
| physicalDepthMm | 20.0 mm |
| depthSetting | D:20mm |
| mmPerPixel | 0.055556 mm/px |
| calibrationSource | SonoStar ruler + manual skin-line review |

The profile is selected by exact source-frame geometry. An unknown width/height
does not reuse this profile; all depth values become invalid and the UI shows
`Depth: --`.

## 4. D:20mm and ruler check

The inspected capture visibly contains the SonoStar `D:20mm` setting and a
vertical ruler with a midpoint `10` label. The scan interval used by the first
profile is 360 px, so the ruler-derived interpretation is:

```text
20.0 mm / 360 px = 0.055556 mm/px
```

The repository does not contain a raw, high-resolution ruler annotation with
multiple independently measurable tick-pair coordinates. Therefore a robust
multi-interval linearity estimate and percentage difference cannot be claimed.
The profile is accepted as a D:20mm calibration, not as a completed clinical
ruler validation. A future calibration capture must record at least two or
three known ruler intervals and compare each interval's mm/px to 0.055556.

## 5. Physical validation status

No independent physical depth reference (phantom, caliper, ruler measurement, or
manually recorded anatomical depth) exists in the repository. The physical
validation CSV therefore contains reference columns but leaves them empty. MAE,
median absolute error, RMSE, maximum error, standard deviation, and bias are
reported as `N/A`; model-derived pseudo-ground-truth is not used.

## 6. Temporal stability status

Depth geometry is calculated on each fresh valid mask. No smoothed depth is fed
back into detector/tracker coordinates. When a target is lost or geometry is
invalid, all depth fields become `NaN` and the UI renders `Depth: --`.

The existing replay artifacts do not preserve decoded mask pixels or the new
three wall-depth channels, so raw/median-3/responsive-EMA standard deviations
cannot be measured retrospectively. This is recorded separately in
`depth_temporal_stability.csv` rather than being confused with physical
accuracy.

## Answers to required questions

1. **Is scanTop equivalent to skin surface?** Not proven universally. In the
   first profile it is an explicit manual skin proxy because the visible offset
   was not reliably measurable.
2. **What are anterior, center, and posterior depths?** They are derived from
   the largest connected segmentation-mask component, relative to the explicit
   skin reference; invalid geometry produces `--`.
3. **How stable are they?** A numeric temporal stability result requires a
   replay containing mask geometry channels; the current artifacts do not.
4. **Is mm/px linear across the visible ruler?** The D:20mm interpretation is
   consistent with 0.055556 mm/px over the calibrated interval, but multiple
   tick-pair linearity has not been independently measured.
5. **What if SonoStar changes from 20 mm?** The 20-mm profile is rejected as
   physically valid for that session; a new profile with the new depth setting
   and scan boundaries is required.
6. **What is required for live use?** Source width/height, scan origin and
   bottom, SonoStar depth setting, measured ruler scale, and a skin-surface
   reference (manual/session or reliably detected).
7. **What is the physical MAE?** `N/A`: no independent reference measurements
   are present.
