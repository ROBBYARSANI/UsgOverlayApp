# MediaProjection regression candidates

## Repository history

| candidate | commit | date | APK | target/compile/min SDK | architecture |
|---|---|---|---|---|---|
| oldest archived candidate | `138e3420c11c0963e148fa35a6396c9db06e05cf` | 2026-10-08 | APK path exists in Git: `app/build/outputs/apk/debug/app-debug.apk`; not physically installed in this audit | 34 / 34 / 26; versionCode 1, versionName 1.0 | `startForegroundService` → started service → `startForeground` → `getMediaProjection` → VirtualDisplay |
| current | `7c8c1e0843260a589e857e5429702a47e4238086` | 2026-11-12 | `app/build/outputs/apk/debug/app-debug.apk` | 34 / 34 / 26; versionCode 1, versionName 1.0 | same fundamental startup path; current code adds frame-source and diagnostic instrumentation |

Only two commits are present. The initial APK was extracted from Git and installed on the same SM-T295 for a controlled HOME test. It also lost MediaProjection after HOME, so it is not a last-known-good background version.

## Historical conclusion

The old APK was physically tested and failed the same HOME projection-survival check. Consequently, no last-known-good version is established.
