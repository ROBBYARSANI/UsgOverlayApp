# MediaProjection startup sequence comparison

## Archived initial source

The initial source contains the expected order: `createScreenCaptureIntent()` in MainActivity; consent result starts the service with `ContextCompat.startForegroundService`; `onStartCommand()` calls `startForeground`; the service obtains `getMediaProjection()` and creates the VirtualDisplay using an ImageReader surface.

## Current source

The current source preserves the same ownership order. Diagnostic tracing confirms physically:

`SERVICE_ON_START_COMMAND` → `START_FOREGROUND_CALLED` → `PROJECTION_CREATED` → `PROJECTION_CALLBACK_REGISTERED` → `VIRTUAL_DISPLAY_CREATED` → `INFERENCE_WORKER_STARTED`.

## Difference relevant to regression

No static startup-order regression was demonstrated. Both versions reached an active baseline projection, then failed at the same later point: HOME → framework stops/revokes MediaProjection → projection dump becomes null. The old APK physical run confirms the failure is not unique to the current startup sequence.
