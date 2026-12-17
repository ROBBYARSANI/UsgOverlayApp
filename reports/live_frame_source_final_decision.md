# Final live frame-source decision for SM-T295

## Required answers

1. Independent MediaProjection probe survives HOME: **YES**, through +120 s.
2. Independent probe survives direct SonoStar: **YES**, through the recorded +120 s checkpoint.
3. Samsung battery exemptions change result: **NOT TESTED**; not required because the clean probe already passes without changes.
4. Split-screen preserves projection: **NOT TESTED**.
5. AccessibilityService capture SonoStar: **NOT TESTED**.
6. Accessibility p50/p95 latency and FPS: **NOT APPLICABLE**.
7. Screenshot contains production overlay: **NOT APPLICABLE**; Accessibility was not used.
8. Total live YOLO latency: **NOT MEASURED** in the probe.
9. Existing depth calibration: unchanged; no new source geometry was introduced.
10. Defensible source: MediaProjection remains technically defensible, but only after the application-specific failure is fixed and physically revalidated.

## Classification

`APPLICATION_SPECIFIC_MEDIAPROJECTION_FAILURE`

The independent probe proves that SM-T295 Android 11 can sustain MediaProjection in background and while SonoStar is foreground. The production app still loses projection, so the main application's capture/overlay/resource interaction must be isolated before declaring live production support.

## Final source decision

`MEDIAPROJECTION_RETAINED`

This means retain MediaProjection as the preferred architecture based on the independent probe—not that the production application is already fixed. `RecordedVideoFrameSource` remains the validated controlled/replay source. No YOLO, temporal, segmentation, depth, or calibration behavior was modified.
