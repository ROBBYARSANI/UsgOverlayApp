# Service started vs bound audit

## Static result

`started_service = true`.

`MainActivity.startDetectionService()` calls `ContextCompat.startForegroundService(...)` with `ACTION_START`. There is no `bindService()` or `unbindService()` call in the application. `VeinDetectionService.onStartCommand()` receives the start intent, calls `startForeground(...)`, creates `MediaProjection`, then starts the capture source. Therefore the service is not bound-only and Activity receiver/lifecycle changes cannot be the service's ownership mechanism.

`bound_clients = 0` in the current source design. Diagnostic `onBind`, `onUnbind`, and `onRebind` traces were added for physical confirmation; `onBind()` returns null.

The foreground service declaration is:

```xml
<service
    android:name=".VeinDetectionService"
    android:exported="false"
    android:foregroundServiceType="mediaProjection" />
```

The manifest requests `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `POST_NOTIFICATIONS`. The app uses compile/target SDK 34 and the primary device is Android 11.

## Physical confirmation

The SM-T295 trace confirmed the static result. At T0 the service had `startForegroundCount=1`, `isForeground=true`, `startRequested=true`, and process PID 21691. After HOME, T1 and T2 still showed the same started service/process and PID, while `dumpsys media_projection` was `null`. Therefore the failure is not a bound-only service or process death; the MediaProjection session stopped independently.
