# Capture shutdown call-site audit

| Call site | Condition / owner | Expected meaning |
|---|---|---|
| `MainActivity.java:302` `startForegroundService` | Start button after permission | Starts the capture owner |
| `VeinDetectionService.java:246` `stopSelf` + `stopForeground` | Explicit `ACTION_STOP` | Intended user stop |
| `VeinDetectionService.java:414-415` `stopSelf` + `stopForeground` | Frame source completion / projection callback | Genuine projection termination |
| `VeinDetectionService.java:218,226,231,236-237` | Invalid permission, projection, overlay, or capture startup failure | Fatal startup cleanup |
| `VeinDetectionService.cleanup()` | Called by explicit stop, fatal startup, callback, or service destroy | Idempotent resource release |
| `MediaProjectionFrameSource.java:117` `ImageReader.close` | `FrameSource.stop()` | Capture resource release |
| `MediaProjectionFrameSource.java:121` `VirtualDisplay.release` | `FrameSource.stop()` | Capture resource release |

No `MainActivity.onPause()`, `onStop()`, `onDestroy()`, task visibility callback, or `unbindService()` call invokes cleanup. `onTaskRemoved()` now logs and leaves an active foreground service running.

The first cleanup caller is now recorded as `CLEANUP_CALLER=<class.method>` in service logs. Physical failure logcat must be used to identify the first runtime caller; no active projection was available during this automated audit.
