# Final temporal physical validation

## Harness verdict: SMOKE PASS

The durable smoke run completed 20 inferences on SM-T295. All 20 inference rows and state updates were flushed, the CSV was pulled and parsed, and both `SESSION_START` and `SESSION_END` were present. See [`temporal_validation_smoke.md`](temporal_validation_smoke.md).

## Production temporal verdict: PASS WITH DOCUMENTED LIMITATIONS

The complete temporal pipeline ran on SM-T295 for **631.788 seconds (10.53 minutes)** with 1,700 persisted inference/state rows. The run used `RecordedVideoFrameSource`, FP32 `YoloV8_320.tflite`, and the production `AntiBlinkStateMachine` with coast 344 ms. No model, threshold, temporal parameter, segmentation, depth, or interpolation behavior was changed.

### Measured results

| Metric | Result |
|---|---:|
| Fresh-result p50 / mean / p95 / max | 367.512 / 371.225 / 385.303 / 751.273 ms |
| Accepted-result interval p50 / p95 / max | 367.525 / 380.592 / 751.273 ms |
| State counts SEARCH / LOCKED / COAST / LOST | 47 / 629 / 77 / 947 |
| COAST→LOCKED / COAST→LOST / LOST→LOCKED | 20 / 57 / 56 |
| Bbox/mask mismatch | 0 observed |
| Numeric depth after LOST | 0 observed |
| Thermal status / final battery temperature | 0 / 31.2°C |

### Limitations

- The session was force-stopped after exceeding 10 minutes, so this physical CSV has no `SESSION_END` marker; all rows were durably flushed before termination.
- Blink/ghost events require manual review against target validity. The 56 reacquisition sequences are therefore `AMBIGUOUS`, not falsely labelled as blink or true loss.
- Memory checkpoints, display interpolation step reduction, and diagnostic screen recording were not captured. No values are fabricated for these fields.
- Telemetry confirms state/mask/depth synchronization at sampled state updates, but it does not by itself prove clinical target validity.

Coast decision: **keep 344 ms**. No verified false-blink classification was available, so retuning is not authorized.
