# Background capture validation v2

## Code-level result

The APK builds successfully after adding diagnostic lifecycle tracing and explicit service state. The FP32 model, thresholds, AntiBlinkStateMachine, 344 ms coast, 75 ms interpolation, segmentation, and depth calibration were not changed.

The clean `RecordedVideoFrameSource` smoke regression still passes: 20/20 inference rows, 20/20 temporal updates, and `SESSION_END` persisted.

## Physical acceptance

Status: **NOT VERIFIED**.

No active MediaProjection session was present at the start of this turn, and no interactive Home→SonoStar session was executed. Therefore this report does not claim PID survival, notification persistence, VirtualDisplay survival, inference continuity, overlay visibility, or live self-capture safety.

The next valid test must capture the exact sequence on SM-T295 and classify the outcome using `background_projection_failure_logcat.txt` plus the T0–T4 dumpsys snapshots. A PASS verdict cannot be derived from code inspection alone.
