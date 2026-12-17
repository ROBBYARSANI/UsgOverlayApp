# Final visual temporal evidence audit

## Harness evidence

The replay harness now supports `validation_duration_sec`. A 60-second physical SM-T295 run terminated cleanly, flushed telemetry, wrote `SESSION_END`, closed the writer, and produced a readable 154-inference CSV. The pre-inference regression samples were captured before any detection, while overlay/HUD samples were captured only after inference for presentation evidence.

## 10-minute temporal run

The frozen temporal run lasted **631.788 seconds** with 1,700 persisted rows. Telemetry recorded 77 COAST states, 57 COAST→LOST transitions, and 56 LOST→LOCKED transitions.

| Required classification | Count | Evidence status |
|---|---:|---|
| COAST→LOST true target loss | 0 verified | Manual video review unavailable |
| COAST→LOST false blink | 0 verified | Manual video review unavailable |
| COAST→LOST ambiguous | 57 | Telemetry-only classification |
| LOST→LOCKED true reacquisition | 0 verified | Manual video review unavailable |
| LOST→LOCKED false reacquisition | 0 verified | Manual video review unavailable |
| LOST→LOCKED blink reacquisition | 0 verified | Manual video review unavailable |
| LOST→LOCKED ambiguous | 56 | Telemetry-only classification |

False-blink rate, blink duration, and ghost duration are therefore **NOT MEASURABLE from the available evidence**. They are not reported as zero.

## Synchronization and depth

- Bbox/mask mismatch: 0 in persisted state rows.
- Numeric depth after LOST: 0 in persisted state rows.
- This confirms software state synchronization, but not visual target validity.

## Screen recording

ADB `screenrecord` was attempted as observation-only. The device returned an unusable near-empty MP4 artifact, so no visual blink/ghost classification is claimed. The artifact must not be used as inference input.

## Decision

**PASS WITH DOCUMENTED LIMITATIONS**

Keep coast at **344 ms**. No coast retuning is authorized because no false blink was verified from actual USG imagery. A future evidence pass should record a valid screen/video stream and manually classify all 57 COAST→LOST and 56 LOST→LOCKED windows before claiming a zero-blink rate.
