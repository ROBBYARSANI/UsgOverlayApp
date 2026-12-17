# Tablet Legacy Application Removal & Clean-ID Preservation Report

**Execution Timestamp:** 2026-12-15  
**Project Directory:** `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp`  
**Scope:** Physical tablet installation management only (zero modifications to Android source code, production configuration, ML models, historical APKs, or research reports).

---

## 1. Device Model and Android Version (Phase 1)

| Property | Command Inspected | Observed Value | Expected Value | Status |
|---|---|---|---|---|
| **ADB Serial / State** | `adb devices -l` | `R9CR50013HJ` (`device`, `product:gtoxx`, `device:gto`) | Physical Samsung tablet | **PASS** |
| **Device Model** | `adb shell getprop ro.product.model` | `SM-T295` | `SM-T295` | **PASS** |
| **Android Release** | `adb shell getprop ro.build.version.release` | `11` | `11` | **PASS** |

---

## 2. Legacy Package ID & 3. Latest Package ID

- **Legacy Package ID (Target for Removal):** `com.example.usgandroidapp`
- **Latest Clean-ID Production Package ID (Preserved):** `com.example.usgandroidapp.v2`
- **Independent Diagnostic Probe Package ID (Preserved):** `com.example.projectionprobe`

> **Safety Note:** Both `com.example.usgandroidapp` and `com.example.usgandroidapp.v2` share the identical Android display label (`USG Vein Detector`). Package identification and removal were executed exclusively by exact `applicationId`, never by display name or launcher icon.

---

## 4. Initial Installation Status of Project Applications (Phase 2)

Inspected via `adb shell pm list packages`, `adb shell pm path`, `adb shell dumpsys package`, `aapt2 dump badging`, and `cmd package resolve-activity`:

| Attribute | Legacy App (`com.example.usgandroidapp`) | Latest Production App (`com.example.usgandroidapp.v2`) | Independent Probe (`com.example.projectionprobe`) |
|---|---|---|---|
| **Initial Status** | Installed (`installed=true`) | Installed (`installed=true`) | Installed (`installed=true`) |
| **Enabled State** | Enabled (`enabled=0` / default enabled) | Enabled (`enabled=0` / default enabled) | Enabled (`enabled=0` / default enabled) |
| **Application Label** | `USG Vein Detector` | `USG Vein Detector` | `Projection Probe` |
| **Linux UID (`userId`)** | `10006` (`u0_a6`) | `10028` (`u0_a28`) | `10026` (`u0_a26`) |
| **`versionCode` / `versionName`** | `1` / `1.0` (`minSdk=26`, `targetSdk=34`) | `1` / `1.0` (`minSdk=26`, `targetSdk=34`) | `1` / `1.0` (`minSdk=26`, `targetSdk=34`) |
| **`firstInstallTime`** | `2026-09-14 13:19:12` | `2026-12-10 18:02:17` | `2026-12-10 16:36:12` |
| **`lastUpdateTime`** | `2026-12-10 17:10:25` | `2026-12-10 18:02:17` | `2026-12-10 17:01:08` |
| **Signing Certificate ID** | `v2, signatures:[5e1733c3]` | `v2, signatures:[5e1733c3]` | `v2, signatures:[5e1733c3]` |
| **Installed Base APK Path** | `/data/app/~~Bs8pZLKG2Fh_Ua_FDjj9xQ==/com.example.usgandroidapp-qTy-HtPPLdXd-0ZvujalgA==/base.apk` | `/data/app/~~Xf6h8ERksAJZqnUMrH6mJw==/com.example.usgandroidapp.v2-dxSzFXauoxSVUV6G-rolRw==/base.apk` | `/data/app/~~gdNSc5pvPv8_w8ZqbuvEcQ==/com.example.projectionprobe-jb53XOqgbhIjKLt9KUZvQQ==/base.apk` |
| **Launcher Activity** | `com.example.usgandroidapp/.MainActivity` | `com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity` | `com.example.projectionprobe/.MainActivity` |

---

## 5. Verification of the Latest APK Identity (Phase 3)

The installed `base.apk` of `com.example.usgandroidapp.v2` (`252,467,915 bytes`) was pulled directly from `/data/app/~~Xf6h8ERksAJZqnUMrH6mJw==/com.example.usgandroidapp.v2-dxSzFXauoxSVUV6G-rolRw==/base.apk` to an external scratch workspace on the host PC and verified without rebuilding or reinstalling:

- **Installed `com.example.usgandroidapp.v2` APK SHA-256 (Host Computed):**  
  `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C`  
  *(100% exact match with expected verified clean-ID production APK hash)*
- **Embedded `assets/YoloV8_320.tflite` SHA-256 inside Installed APK:**  
  `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE`  
  *(100% exact match with expected production FP32 model hash)*

---

## 6. Legacy Data Preservation Result (Phase 4)

Before uninstalling `com.example.usgandroidapp`, both external and internal private directories on the SM-T295 tablet were audited:

1. **External App Data (`/storage/emulated/0/Android/data/com.example.usgandroidapp`):** Inspected via `ls -laR` — directory contained **0 files and 0 subdirectories** (all historical replay/smoke CSV pulls were already archived under `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp\reports\`).
2. **Internal Private Sandbox (`run-as com.example.usgandroidapp ls -laR .`):** Inspected `files/`, `cache/`, and `code_cache/` — all three directories contained **0 files**.
3. **Installed Legacy Base APK Hash Check:** On-device `sha256sum` of the installed legacy `base.apk` returned `23F0AB4D97D558E868F3D00028B0163891D6B0C5D2B0A2F5F907636AAF6837B5`, confirming it is already preserved byte-for-byte on the host computer at `app/build/outputs/apk/debug/app-debug.apk` alongside `reports/old_last_known_apk.apk` (`ED23768D54E7B84341542774A77C233CE5F356471341ED8DECAEDE5E17322E67`).

**Result:** Zero unique unarchived files existed in `com.example.usgandroidapp` on the tablet; no additional file export was required prior to uninstall.

---

## 7. Pre-Uninstall Check, Exact Uninstall Command, & 8. Uninstall Result (Phases 5 & 6)

- **Pre-Uninstall Check of `com.example.usgandroidapp.v2`:** Confirmed `dumpsys media_projection` was `null` (no active capture session disturbed), launched `com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity` (`Status: ok`, cold start `2052 ms`, `PID 17998`), verified UI hierarchy rendered normally under `package="com.example.usgandroidapp.v2"`, and confirmed `0` `FATAL EXCEPTION` entries in Logcat.
- **Exact Uninstall Command Executed:**
  ```powershell
  C:\Users\lenovo\AppData\Local\Android\Sdk\platform-tools\adb.exe uninstall com.example.usgandroidapp
  ```
- **Uninstall Output & Exit Status:** `Success` (exit code `0`).

---

## 9. Post-Uninstall Package & Launcher Verification (Phases 7 & 9)

Verified via `adb shell pm list packages`, `adb shell pm path`, `adb shell dumpsys package`, and `adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER`:

| Application | Package ID | Final Tablet Status | Verification Evidence |
|---|---|---|---|
| **Legacy Vein Detector** | `com.example.usgandroidapp` | **Uninstalled** | Absent from `pm list packages`; `pm path` empty; absent from `LAUNCHER` intent query |
| **Latest Vein Detector** | `com.example.usgandroidapp.v2` | **Installed** | `installed=true`, `enabled=0`, `UID 10028`, `versionCode=1`, `versionName=1.0`, `signatures:[5e1733c3]`, `lastUpdateTime=2026-12-10 18:02:17` unchanged; resolves in `LAUNCHER` (`com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity`) |
| **Independent Projection Probe** | `com.example.projectionprobe` | **Preserved** | `installed=true`, `enabled=0`, `UID 10026`, `signatures:[5e1733c3]`; resolves in `LAUNCHER` (`com.example.projectionprobe/.MainActivity`) |

---

## 10. Latest Application Launch Result & 11. Replay Smoke Test Result (Phase 8)

### 10.1 Post-Uninstall `MainActivity` Launch
- Launched `com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity` (`Status: ok`, `PID 17998`).
- Verified `mResumedActivity: ActivityRecord{... com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity}` at `1280×800`, `serviceState=STOPPED`, zero startup crashes, and untouched permissions/configuration.

### 10.2 Lightweight 20-Frame Deterministic Replay Smoke Test
Executed `com.example.usgandroidapp.v2/com.example.usgandroidapp.ReplayActivity` (`run_label=post_uninstall_smoke`, `temporal_smoke=true`, `target_inferences=20`, `frame_step=1`) using `VideoUSG.mp4` inside app-specific external storage (zero permission or production setting changes, zero `MediaProjection` requests):

| Smoke Check | Expected Baseline | Observed Result (`com.example.usgandroidapp.v2`) | Status |
|---|---|---|---|
| **Model Initialization** | `YoloV8_320.tflite` loads cleanly | `YoloDetector ready [YoloV8_320.tflite] CPU (4T, XNNPACK=false)` | **PASS** |
| **Inferences Completed** | `20/20` | `decoded=20 submitted=20 completed=20` | **PASS** |
| **Temporal State Updates** | `20/20` | `state=20 created=20 persisted=20 overlay=20` | **PASS** |
| **`SESSION_START` Marker** | Present | Present (line 2 of `full_temporal_state_events.csv`) | **PASS** |
| **`SESSION_END` Marker** | Present | Present (line 23: `SESSION_END,...,20,20,20,20,20,20,20`, `20` `INFERENCE` rows) | **PASS** |
| **Return to Ready UI** | Normal ready state | `MainActivity` resumed cleanly (`Status: ok`, `0` crashes) | **PASS** |

---

## 12. Confirmation that `projection-probe` Remains Installed

Confirmed via `pm list packages` and `dumpsys package com.example.projectionprobe`:
- `package:com.example.projectionprobe` remains **installed and enabled** (`userId=10026`, `versionCode=1`, `versionName=1.0`, `signatures:[5e1733c3]`, launcher activity `com.example.projectionprobe/.MainActivity`).

---

## 13. Confirmation that Historical APKs and Research Reports Remain Intact (Phase 10)

Zero files were deleted or modified in `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp` during this task (other than adding this report):

- `app/src/main/assets/YoloV8_320.tflite` — **Intact** (`SHA-256: 778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE`)
- `reports/clean_identity_production.apk` & `app/build/outputs/apk/clean/debug/app-clean-debug.apk` — **Intact** (`SHA-256: C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C`)
- `app/build/outputs/apk/debug/app-debug.apk` *(historical legacy APK)* — **Intact** (`SHA-256: 23F0AB4D97D558E868F3D00028B0163891D6B0C5D2B0A2F5F907636AAF6837B5`)
- `reports/old_last_known_apk.apk` — **Intact** (`SHA-256: ED23768D54E7B84341542774A77C233CE5F356471341ED8DECAEDE5E17322E67`)
- Legacy validation reports, package identity comparison reports, MediaProjection failure traces, diagnostic CSV files, source code, and Git history — **100% Intact**.

---

## Final Verdict

`PASS — LEGACY APP REMOVED, LATEST APP PRESERVED`
