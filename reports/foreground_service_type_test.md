# Foreground service type test

Static/runtime source audit confirms that on API 29+ the current service calls:

```java
startForeground(NOTIFICATION_ID, notif,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
```

The manifest also declares `android:foregroundServiceType="mediaProjection"`. The physical baseline showed `startForegroundCount=1`, `isForeground=true`, and an active MediaProjection before the app switch. Therefore the failure is not explained by omission of the runtime foreground-service type. No A/B production build was made.
