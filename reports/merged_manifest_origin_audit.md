# Merged manifest origin audit

The exact-ID minimal APK used a minimal manifest with only the probe Activity, probe service, projection foreground-service permissions, notification permission, and no overlay permission. It failed after HOME.

The alternate-ID probe used the same minimal manifest and same debug signing certificate and passed. Therefore the failure cannot currently be attributed to an extra production provider, receiver, dependency initializer, or overlay declaration: those were absent from the exact-ID minimal APK and it still failed.

No manifest bisection was started after this identity gate because the required decision gate classified package identity/package state as causal.
