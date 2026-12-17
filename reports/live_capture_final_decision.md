# Live capture final decision

## Answers

1. Direct SonoStar without HOME: **fails**; projection is null by the later checkpoints.
2. Recents switch: **fails**; projection is null immediately after selecting SonoStar.
3. Minimal third-party probe: **not run**.
4. Runtime service type: **confirmed** as `mediaProjection` in source and manifest.
5. Projection created after foreground service activation: **confirmed** by runtime trace.
6. HOME AppOp revocation: **no clear AppOp transition observed**.
7. Samsung battery exemption: **not tested as an A/B**.
8. Split-screen: **not tested**.
9. SonoStar itself: direct and Recents transitions both fail, but no second MediaProjection session was proven.
10. Reliable SonoStar raw/stream source: **none documented in workspace**.
11. Alternative Android capture FPS: **not established**; accessibility probe not built.
12. Recommended architecture: retain `RecordedVideoFrameSource` for controlled validation; do not claim live background production support on this SM-T295 until an independently tested source exists.

## Decision

`MEDIAPROJECTION_PLATFORM_LIMITATION_CONFIRMED` for the tested full application workflow, with the explicit limitation that the isolated minimal probe and split-screen/battery A/B experiments remain outstanding. No production ML, temporal, segmentation, or depth behavior was modified.
