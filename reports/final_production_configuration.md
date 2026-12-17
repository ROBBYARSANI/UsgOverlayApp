# Final FP32 production configuration

Audit date: 30 November 2026. The Android debug build compiled successfully after adding startup evidence logging; detector and temporal parameters were not changed.

| Parameter | Frozen value | Evidence |
|---|---|---|
| Model | `YoloV8_320.tflite` | `app/src/main/assets` |
| SHA-256 | `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE` | `reports/fp32_reference_model.md` |
| Input | 320x320 FP32 | TFLite tensor audit |
| Temporal mode | `MINIMAL_ANTIBLINK` | `VeinDetectionService.sTemporalMode` |
| Coast duration | 344 ms | `MINIMAL_COAST_MS` |
| Display interpolation | 75 ms | `OverlayView.DISPLAY_INTERPOLATION_MS` |
| Confidence | start 0.55; continue 0.40 | `START_THRESHOLD`, `CONTINUE_THRESHOLD` |
| Depth profile | `SM_T295_D20` (`D:20mm`) | `DepthCalibration` |
| Production frame source | `MediaProjectionFrameSource` | service runtime |
| Controlled replay source | `RecordedVideoFrameSource` | `ReplayActivity` (no MediaProjection) |

At service detector initialization, the app now logs each required field with the `production_config` prefix, including model filename/hash, temporal mode, coast/interpolation, thresholds, source resolution, depth profile, and frame source.
