# MediaProjection regression root-cause update

The independent `projection-probe` was built and physically tested on the same SM-T295 Android 11.

## New evidence

- Probe PID 19350 receives frames and remains active after HOME through the recorded +120 s checkpoint.
- Probe PID 19350 remains active when SonoStar is launched directly, through the recorded +120 s checkpoint.
- No probe `MEDIA_PROJECTION_ON_STOP` occurred in the clean run.
- The production app still loses MediaProjection after HOME/direct SonoStar.

## Decision

The earlier device-wide classification is superseded. SM-T295 can sustain a normal MediaProjection session. The failure is now classified as:

`APPLICATION_SPECIFIC_MEDIAPROJECTION_FAILURE`

The probe differs from production by having no production overlay, YOLO/TFLite work, temporal state machine, depth, segmentation, or application-specific resource ownership. These interactions remain candidates, not proven causes. No production fix was applied.
