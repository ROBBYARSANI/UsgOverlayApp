# Passing independent probe reference configuration

- applicationId: `com.example.projectionprobe`
- targetSdk: 34
- compileSdk: 34
- minSdk: 26
- permissions: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, `POST_NOTIFICATIONS`
- service: `ProbeService`, `exported=false`, `foregroundServiceType=mediaProjection`
- runtime call: three-argument `startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)`
- startup: consent → foreground service → `getMediaProjection` → callback → ImageReader → VirtualDisplay
- ImageReader: `RGBA_8888`, `maxImages=2`, `acquireLatestImage`, image closed in finally
- VirtualDisplay: `VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR`
- dimensions: device `DisplayMetrics.widthPixels` × `heightPixels`; density `DisplayMetrics.densityDpi`
- Surface: `ImageReader.getSurface()`
- Handler: main looper Handler for callback/listener
- notification: low-importance channel `probe`
- overlay: none
- inference/executor/display listeners: none

This module is the passing physical control and was not modified during production isolation.
