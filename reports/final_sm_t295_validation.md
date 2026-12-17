# Final SM-T295 validation

The exact frozen APK installed successfully on `SM-T295` (Android 11). The FP32 SHA-256 matched before testing. A clean MP4 was replayed through `RecordedVideoFrameSource` for **641.977 seconds (10.70 minutes)** and 1,525 fresh inference events. MediaProjection was not used. The run was stopped after exceeding 10 minutes; `ReplayActivity` does not emit temporal state transitions or record a diagnostic video.

| Metric | Result |
|---|---:|
| Inference median | 340.372 ms |
| Inference mean | 387.898 ms |
| Inference p95 | 560.177 ms |
| Inference maximum | 2,173.600 ms |
| Pipeline median | 349.288 ms |
| Pipeline p95 | 569.370 ms |
| Fresh inference FPS | 2.375 |
| Mean fresh interval | 420.067 ms |
| p95 fresh interval | 590.753 ms |
| Detections / frames | 573 / 1,525 |

Memory checkpoints were not captured while the process was alive, so RAM/heap growth is `NOT_AVAILABLE`. Final battery temperature was 31.3°C and thermal status was 0; this alone does not establish absence of throttling.

## Acceptance status

- Model hash: **PASS**.
- Ten-minute direct replay: **PASS (10.70 min)**, but manually stopped without a completed summary.
- Blink/ghost: **NOT_VERIFIED**; this replay surface is RAW-only and does not expose `SEARCH/LOCKED/COAST/LOST`.
- Smoothness: **NOT_VERIFIED**; 75 ms presentation interpolation is not exercised by RAW telemetry.
- Segmentation/depth synchronization: **NOT_VERIFIED**.
- Crash/ANR: none observed before controlled stop.
- Diagnostic MP4: **NOT_CREATED**; no recording path exists in the validation surface.

Final decision: **PENDING PHYSICAL VALIDATION** for temporal, rendering, segmentation, depth, and memory acceptance. Measured FP32 throughput is approximately 2.38 fresh inferences/s with high latency variance.

## Remaining issues

| Category | Timestamp | Observation | Severity | Reproducibility | Likely source |
|---|---|---|---|---|---|
| PERFORMANCE | During 10:42 run | Median inference 340 ms; p95 560 ms; max 2,174 ms | High | Observed in 1,525 events | SM-T295 CPU/runtime load |
| MEMORY | Checkpoints unavailable | No evidence either way for progressive growth | Medium | Unknown | Missing live dumpsys sampling |
| BLINK/GHOST | N/A | Temporal state not emitted by replay surface | Medium | Requires service run | Validation instrumentation gap |
| SEGMENTATION | N/A | Bbox/mask state synchronization not measured | Medium | Requires service run | Validation instrumentation gap |
| DEPTH | N/A | LOST-to-`Depth: --` not measured | Medium | Requires service run | Validation instrumentation gap |
| THERMAL | Final snapshot | Thermal status 0; no frequency trace | Low | Device snapshot | Insufficient thermal telemetry |
