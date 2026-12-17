# Temporal validation harness smoke test

Run: `temporal_smoke_pass` on physical SM-T295 (`R9CR50013HJ`), 30 November 2026.

| Counter/check | Result |
|---|---:|
| decoded frames | 20 |
| inference submitted | 20 |
| inference completed | 20 |
| candidate results | 0 |
| temporal state updates | 20 |
| telemetry rows created | 20 |
| telemetry rows persisted | 20 |
| overlay updates | 20 |
| CSV path | `/storage/emulated/0/Android/data/com.example.usgandroidapp/files/replay_results/temporal_smoke_pass/full_temporal_state_events.csv` |
| parsed telemetry rows | 20 |
| SESSION_START | present |
| SESSION_END | present |
| hard timeout | no |

## Harness verdict: SMOKE PASS

The persisted CSV was pulled from the device and reopened successfully. It contains 20 `INFERENCE` rows with readable state-before/state-after, bbox, mask, overlay, coast-age, depth-validity, and interval fields. The smoke run used the production `AntiBlinkStateMachine` and frozen coast value 344 ms. Zero candidate detections in this short source segment is an observation, not an accuracy claim.
