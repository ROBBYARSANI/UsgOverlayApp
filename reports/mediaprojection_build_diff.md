# MediaProjection build comparison

## Static comparison

The archived initial commit and current commit both use:

- compileSdk 34
- targetSdk 34
- minSdk 26
- versionCode 1
- versionName 1.0
- foreground service type `mediaProjection`
- `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PROJECTION` permissions

The current build adds the OpenCV dependency and accuracy/diagnostic code, but no targetSdk increase or manifest foreground-service-type change was found. The production ML and temporal configuration was not changed by this audit.

## Physical comparison

The archived APK was installed on the same SM-T295. It had an active baseline projection, PID 6150, then `dumpsys media_projection` became `null` immediately after HOME and remained null at +10 seconds. The current APK independently showed the same failure with PID 21691. This matched result does not support an application-only regression.
