# Background capture lifecycle audit

## Findings before remediation

- `MainActivity.onStop()` only unregisters its UI broadcast receiver. It does not call `stopService`, `stopSelf`, `MediaProjection.stop`, `VirtualDisplay.release`, or `ImageReader.close`.
- `MainActivity.onPause()` only changes overlay visibility. It does not shut down capture or inference.
- The capture owner is `VeinDetectionService`; it creates `MediaProjectionFrameSource`, the processing thread, inference executor, and `TYPE_APPLICATION_OVERLAY` view.
- The previous resource-stop path was `MediaProjectionFrameSource`'s `MediaProjection.Callback.onStop()` → listener completion → service cleanup. This is a genuine system/user projection termination path, not normal Activity backgrounding.
- Explicit UI/notification STOP invokes `VeinDetectionService.ACTION_STOP`, which is the intended normal shutdown path.

## Remediation applied

- Added an idempotent projection callback unregister in `MediaProjectionFrameSource.stop()`.
- Added explicit lifecycle/state logs and `ServiceState` (`STOPPED`, `STARTING`, `RUNNING`, `PROJECTION_STOPPED`, `ERROR`).
- Duplicate START requests are ignored while the service is already active.
- `onTaskRemoved()` deliberately leaves an active foreground projection running.
- Activity lifecycle logs explicitly record that capture is left untouched in `onPause`, `onStop`, and `onDestroy`.
- Manifest already declares `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `android:foregroundServiceType="mediaProjection"`; the app targets SDK 34 and uses `ContextCompat.startForegroundService()`.

The FP32 model, thresholds, temporal state machine, 344 ms coast, 75 ms interpolation, segmentation, and depth configuration were not changed.
