# Physical Validation of Ultrasound Vein Depth Estimation

Date: 2026-11-30

## Status

**PENDING INDEPENDENT PHYSICAL MEASUREMENTS.** No ultrasound phantom, caliper,
needle fixture, or other independently measured target was present in the
workspace. The CSV is intentionally a measurement template with no fabricated
reference values. Consequently no MAE, median absolute error, RMSE, bias,
standard deviation, maximum error, repeatability, or regression result is
reported.

## Frozen software under test

The validation must use the existing frozen implementation:

```text
profile             : SonoStar D:20mm, source 1280×800
scanOriginY        : 56 px
scanBottomY        : 416 px
skinSurfaceY       : 56 px (manual/session reference)
mmPerPixel         : 0.055556 mm/px
reference points   : mask anterior, mask centroid, mask posterior
```

No YOLO output may be used as a physical ground truth. The reference must come
from an independently measured physical target and must identify the matching
point using one of:

```text
REFERENCE_ANTERIOR
REFERENCE_CENTER
REFERENCE_POSTERIOR
```

For example, a physical measurement of the lumen center must be compared only
with `predicted_center_depth_mm`, not with an anterior or posterior wall value.

## Experimental protocol

1. Prepare a tissue-mimicking ultrasound phantom or another target with a
   reference surface and a known vertical target depth.
2. Set the SonoStar depth control to `D:20mm` and keep the probe, gain, focus,
   and orientation fixed for one experiment block.
3. Independently measure the target depth from the physical reference surface
   using a calibrated ruler, fixture, or phantom specification. Record the
   anatomical/reference point being measured.
4. Acquire at least five independent frames or short acquisitions at each
   physical depth. Suggested target levels are 3, 5, 7, and 10 mm only if the
   physical apparatus actually realizes and verifies those values.
5. Record one row per acquisition in
   `reports/depth_physical_experiment.csv`.
6. Reject a row as `INVALID` if the profile, source resolution, mask, skin
   reference, target geometry, or independent reference is invalid or
   ambiguous.
7. Only rows with a numeric reference and the matching `reference_type` may be
   used for accuracy metrics.

## Required CSV fields

The CSV records the experiment ID, independently measured reference depth,
reference point, source frame/video, SonoStar setting, source geometry, skin
reference, all three mask-wall Y coordinates, all three predicted depths,
confidence, timestamp, and validity status.

## Metrics to calculate after data entry

For each valid row:

```text
error       = predicted_matching_depth_mm - reference_depth_mm
abs_error   = abs(error)
```

For the complete valid set and separately for each physical depth, calculate:

```text
MAE      = mean(abs_error)
Median   = median(abs_error)
RMSE     = sqrt(mean(error²))
Bias     = mean(error)
Std      = standard deviation(error)
Max      = max(abs_error)
```

Repeatability is reported separately for repeated measurements at the same
physical depth using mean, standard deviation, coefficient of variation when
meaningful, and range of the predicted matching depth. Repeatability must not
be described as accuracy: a stable but biased measurement is repeatable, not
necessarily accurate.

If at least three distinct physical depths are populated, fit only a diagnostic
regression:

```text
predicted = slope × reference + intercept
```

Report slope, intercept, and R² without silently changing the production
calibration.

## Skin-reference observation

For every acquisition, record whether the independently observed physical
surface aligns with `skinSurfaceY = scanOriginY`. If a visible interface is
below scan origin, record its pixel offset in the notes and do not silently
change the profile. A systematic depth bias may indicate a skin-reference
offset, but it cannot be corrected from model output alone.

## Current answers

1. **Physical reference used:** none yet; the protocol requires a phantom or
   independently measured target.
2. **Compared point:** the CSV supports anterior, center, and posterior mask
   references; each physical reference must explicitly select one.
3. **MAE:** N/A until valid independent references exist.
4. **RMSE:** N/A until valid independent references exist.
5. **Systematic bias:** cannot be assessed without valid reference rows.
6. **Repeatability:** cannot be assessed without repeated acquisitions.
7. **Error versus depth:** cannot be assessed without at least three measured
   depths.
8. **Scan origin as physical surface:** not experimentally proven; current
   `skinSurfaceY` is an explicit manual/session proxy.
9. **0.055556 mm/px support:** consistent with the D:20mm/360-pixel profile,
   but not independently validated across multiple ruler intervals.
10. **Ready to claim physical depth accuracy:** no. The software is ready for a
    controlled validation experiment, not for a clinical accuracy claim.
