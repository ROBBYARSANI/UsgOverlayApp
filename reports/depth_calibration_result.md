# Depth Calibration Result

Date: 2026-11-30

## Calibration source

The reviewed SonoStar source image contains the on-screen depth setting
`D:20mm` and a superficial-to-deep horizontal ruler. The first explicit profile
is for the validated SM-T295 landscape source geometry (1280×800). It stores the
measured source-frame boundaries directly; it does not derive a calibration from
Android density or an arbitrary runtime percentage.

```text
sourceWidth       = 1280 px
sourceHeight      = 800 px
scanOriginY       = 56 px
scanBottomY       = 416 px
skinSurfaceY      = 56 px (manual/session proxy)
scanDepth         = 20.0 mm
```

For a 1280×800 source frame this gives:

```text
scanTop    = 56 px
scanBottom = 416 px
scanHeight = 360 px
mmPerPixel = 20 / 360 = 0.055556 mm/px
```

The actual runtime selects this profile only when the source frame is exactly
1280×800. Unknown source geometry is rejected and produces `Depth: --`. It does
not use Android dp, density, OverlayView size, or the 320×320 model input for
the physical conversion.

## Skin reference

The skin reference is explicitly defined as the calibrated superficial scan
boundary (`skinY = scanTop`). The inspected frames show the superficial bright
boundary approximately horizontal at that boundary. This is a fixed calibration
choice, not an automatic neural skin detector. A new session with a different
SonoStar layout, crop, depth setting, or probe view must recalibrate the scan
fractions and skin line.

## Vein reference

The displayed depth now uses the alpha-weighted centroid of the decoded mask,
mapped back into source-frame pixels through the detection bounding box. The
old bbox center is not used for millimetre conversion.

## Acceptance checks

| Check | Result |
|---|---|
| No Android display coordinates in depth conversion | PASS |
| Letterbox offsets reversed before depth | PASS; depth uses post-inverse-map source coordinates |
| Explicit skin reference | PASS; calibrated scan top |
| Explicit vein reference | PASS; decoded mask centroid |
| Physical mm/px calibration | PASS for the inspected D:20 mm SonoStar layout |
| Invalid geometry produces no fabricated number | PASS; `Depth: --` |
| Tracking algorithms changed | PASS; only depth propagation/display fields touched |

## Validation status

No independent physical depth measurement or manually annotated 20–30-frame
depth set was present in the repository. Therefore this calibration is a
geometric/source-ruler calibration, not a clinical accuracy validation. The
validation CSV records that limitation explicitly. MAE, median absolute error,
standard deviation, and maximum absolute error are `N/A` until an external
reference depth is supplied for each frame.

## Remaining limitations

1. A screen capture can contain UI/cropping changes; the calibration is valid
only while the source frame matches the profile and the SonoStar scan window
remains at the calibrated boundaries.
2. `D:20mm` is read from the inspected capture; changing the SonoStar depth
   control requires a new calibration.
3. A mask centroid is a geometric proxy and has not been compared with a
   manually traced lumen center or phantom depth.
4. No clinical accuracy claim should be made from this result alone.
