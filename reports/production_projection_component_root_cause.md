# Production MediaProjection component isolation

## Decisive result

The independent probe passes HOME and direct SonoStar for at least 120 seconds. The same production package in `MP_MODE_CAPTURE_ONLY`—production foreground service, production consent flow, production MediaProjectionFrameSource, ImageReader and VirtualDisplay, but **no YOLO, no temporal processing, no overlay, no HUD and no depth**—fails after HOME.

Therefore the first failing boundary is:

`EXTERNAL_PROBE PASS → SAME-PACKAGE MP_MODE_CAPTURE_ONLY FAIL`

This is a same-package/service/frame-source failure, not an overlay or ML failure. A fresh-state repeat (`pm clear` followed by new consent) reproduced the failure with PID 32283 and callback at `16:54:23.117`, so persisted app data alone is not sufficient. The exact internal subcomponent is not yet distinguished between production service implementation, package state/AppOps, or production frame-source threading/configuration. No destructive application call precedes the callback in the trace; framework callback occurs first and cleanup follows it.

## Required classification

`FAIL — SAME-PACKAGE CAPTURE-ONLY FAILURE`

No minimum production fix was applied. Overlay modes and inference modes were not pursued after the decisive boundary.
