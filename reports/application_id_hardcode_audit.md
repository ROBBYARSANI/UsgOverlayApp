# Application ID hard-code audit

The Java package declarations intentionally remain `com.example.usgandroidapp`; namespace migration was not performed. Runtime-sensitive matches are:

- `MainActivity`/`VeinDetectionService` broadcast action strings: package-scoped diagnostic actions; should be reviewed for dynamic identity if external callers are used.
- ProGuard keep rules: build-time class names, not runtime package identity.
- Gradle `applicationId` and namespace: build configuration.
- Documentation/BAB references: non-runtime.

No FileProvider/content-provider authority or hard-coded `/data/data/...` path was found. Overlay permission uses `getPackageName()` at runtime. The clean flavor uses `com.example.usgandroidapp.v2` while retaining source namespace.
