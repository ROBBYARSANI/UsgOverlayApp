# Package pass/fail system differential

The exact-ID minimal probe and alternate-ID minimal probe use the same probe logic, SDK levels, permissions, service type, ImageReader, VirtualDisplay, and signing certificate.

- Alternate package `com.example.projectionprobe`: MediaProjection remains active after HOME.
- Exact production package `com.example.usgandroidapp`: MediaProjection becomes null and `ProjectionProbe` receives `MEDIA_PROJECTION_ON_STOP` around 13–14 seconds after startup/HOME.

The earliest controlled difference is package identity or OS-maintained package state. Because the exact-ID APK was fresh-installed but not compared against a long-lived alternate UID history, the precise state field is not identified.
