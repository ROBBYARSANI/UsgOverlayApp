# Minimal projection probe result

## Probe scope

The independent `projection-probe` module contains only Activity → MediaProjection consent → mediaProjection foreground service → ImageReader → VirtualDisplay → frame counter. It does not import the production app, YOLO, TFLite, OpenCV, overlay, depth, segmentation, or temporal code.

## Physical result

On SM-T295 Android 11, clean probe session PID 19350:

- Foreground baseline: MediaProjection active and frames received.
- HOME: MediaProjection remained active at immediate, +10 s, +60 s, and +120 s checkpoints; frames continued.
- Direct SonoStar launch: MediaProjection remained active through the recorded +120 s checkpoint; frames continued.
- No `MEDIA_PROJECTION_ON_STOP` occurred in the clean probe run.

## Gate decision

`APPLICATION_SPECIFIC_MEDIAPROJECTION_FAILURE`

The device can sustain an independent MediaProjection session. The production application's failure must therefore be isolated to application-specific behavior, such as its capture/overlay/resource interaction. No production fix was applied in this probe task.
