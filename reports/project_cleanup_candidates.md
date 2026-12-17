# Project Cleanup Candidates Classification

**Project Root:** `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp`  
**Audit Date:** 2026-12-15  
**Policy:** Priority is `DATA INTEGRITY → PROJECT BUILD INTEGRITY → DOCUMENT ORGANIZATION → DIRECTORY CLEANLINESS`. Group C items are **strictly retained** (never deleted automatically).

---

## GROUP A — KEEP (Protected Source, Assets, APKs, & Experimental Evidence)

All items in Group A are mandatory for Android compilation, model inference, runtime reproducibility, physical-device validation, or academic reporting and are **100% preserved**:

1. **Android Source Code, Build Configuration, & Wrapper:**
   - `app/src/main/AndroidManifest.xml`, all 19 Java classes in `app/src/main/java/com/example/usgandroidapp/`, `app/src/main/res/`, `app/build.gradle`.
   - Root `build.gradle`, `settings.gradle`, `gradle.properties`, `local.properties`, `.gitignore`, `gradlew`, `gradlew.bat`, `gradle/wrapper/`.
   - `projection-probe/` diagnostic Android project (`settings.gradle`, `build.gradle`, `app/src/`, `app/build.gradle`, `app/build/outputs/apk/debug/app-debug.apk`).
2. **Machine Learning Models & Assets (`app/src/main/assets/`):**
   - Production FP32 model `YoloV8_320.tflite` (`SHA-256: 778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE`).
   - Historical/comparison assets (`YoloV8_320_clean_hardneg_fp32.tflite`, `YoloV26_320.tflite`, `Mobile_ResUNet_FP16.tflite`, `usg_vein_unet.tflite`, `vena_v1.tflite`, `yoloV8.tflite`, `best.tflite`, `README_model.md`, `benchmark_frames/`).
3. **Verified & Historical APKs:**
   - `reports/clean_identity_production.apk` (`SHA-256: C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C`).
   - `app/build/outputs/apk/clean/debug/app-clean-debug.apk` (`SHA-256: C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C`).
   - `app/build/outputs/apk/debug/app-debug.apk` (`SHA-256: 23F0AB4D97D558E868F3D00028B0163891D6B0C5D2B0A2F5F907636AAF6837B5` — unique historical validation APK cited in `reports/production_package_baseline.md` and `reports/final_device_environment.md`).
   - `reports/old_last_known_apk.apk` (`SHA-256: ED23768D54E7B84341542774A77C233CE5F356471341ED8DECAEDE5E17322E67`).
   - `reports/production_id_minimal_probe.apk` (`SHA-256: 281715871BE7810999624D08774229A6CA223DE32E2C769CD6EBFD7884915196`).
4. **Experimental Evidence Repository (`reports/`) & PA Documents (`Dokumen_PA/`):**
   - All CSV telemetry (`clean_identity_acceptance_matrix.csv`, `full_temporal_state_events.csv`, `final_full_pipeline_performance.csv`, `final_blink_ghost_audit.csv`, `temporal_event_review.csv`, etc.), Markdown validation reports, `dumpsys`/`appops`/`logcat` traces, pre-inference diagnostic PNGs, `blinded_expert_review/` (`REVIEW_001`–`REVIEW_113`), `temporal_event_clips/`, and `temporal_event_contact_sheets/`.
   - All 18 PA Word & PDF documents consolidated in `Dokumen_PA/` + `Dokumen_PA/INDEX_DOKUMEN_PA.md`.
   - Active `cleanDebug` build intermediates (`app/build/intermediates/*/cleanDebug/`) and `.gradle/` cache so incremental `assembleCleanDebug` verification runs cleanly without re-packaging or altering existing APK signatures.

---

## GROUP B — SAFE TO CLEAN (Demonstrably Disposable Items)

Every item below was inspected and verified to contain **zero** unique APKs, AABs, source files, or irreplaceable research data:

| Item / Path | Type | Size | Reason Demonstrably Disposable |
|---|---|---:|---|
| `androguard.log` | Temp Log | 22.11 MB (23,179,461 B) | Verbose debug log produced during one-off inspection of third-party `com.sonostar.wirelessusg` APK (`%TEMP%\wirelessusg_apk\base.apk`); gitignored (`*.log`); findings already documented in `reports/model_input_feedback_audit.md`. |
| `androguard.db`, `androguard.db-shm`, `androguard.db-wal` | Temp SQLite Cache | 0.06 MB (65,736 B) | Temporary SQLite session database files created alongside `androguard.log`; gitignored (`androguard.db*`). |
| `referensi/` | Empty Dir | 0 B | Empty after moving its 3 PA PDF documents into `Dokumen_PA/`. |
| `rendered_logbook/` | Empty Temp Dir | 0 B | Empty temporary render folder in project root (0 files). |
| `tools/` | Empty Dir | 0 B | Empty directory in project root (0 files). |
| `reports/bab1_revision/` | Empty Temp Dir | 0 B | Empty directory superseded by `reports/bab1_alignment_revision/`. |
| `reports/bab4_progress_report/lo_render/` | Empty Temp Dir | 0 B | Empty LibreOffice temporary render directory (0 files). |
| `reports/old_extract/` | Empty Temp Dir | 0 B | Empty temporary extraction directory (0 files). |
| `app/build/intermediates/*/debug*`, `app/build/generated/*/debug*`, `app/build/tmp/compileDebugJavaWithJavac/` | Orphaned Build Intermediates | 500.66 MB (524,975,501 B) | Orphaned un-flavored `debug` compiler intermediates from before `app/build.gradle` introduced `legacy` and `clean` product flavors (`flavorDimensions += "identity"`). Contains only `.class`, `.dex`, `.flat`, merged `.so`, and zip-cache files. Note: `app/build/outputs/` (holding `app-debug.apk` and `app-clean-debug.apk`) is **strictly excluded** from cleanup and preserved intact. |

**Total Recoverable Disk Space in Group B:** **522.83 MB (548,220,698 bytes)**.

---

## GROUP C — REVIEW BEFORE DELETION (Retained — NOT Deleted)

The following items occupy noticeable disk space or appear redundant, but carry potential historical, model-provenance, or audit value. Per safety rules, **none of Group C was deleted**:

| Candidate Path | Size (MB) | Why Flagged as Potentially Redundant | Why Retained for Manual Review |
|---|---:|---|---|
| `runs/` (`runs/segment/...`) | 105.03 MB | Contains local Ultralytics YOLOv8 training/validation plots and intermediate exported weights (`yolov8_clean_hardneg`: `best.pt`, `last.pt`, `best.onnx`, `best_saved_model*`), which are gitignored (`runs/`). | Holds experimental model artifacts and PR/F1 confusion-matrix curves supporting the Phase 12 hard-negative retraining comparison report. Confirm external backup in `UsgDetection` before deleting. |
| `runs/calibration_image_sample_data_20x128x128x3_float32.npy` *(relocated from root)* | 3.75 MB | Auto-generated dummy `20×128×128×3` float32 array downloaded by `onnx2tf` during the Nov 10 SavedModel/TFLite export; gitignored (`*.npy`). | Relocated out of project root into `runs/` to declutter root without deleting conversion provenance files until user confirms `runs/` cleanup. |
| `app/src/main/assets/` non-production `.tflite` models (`best.tflite`, `vena_v1.tflite`, `yoloV8.tflite`, `usg_vein_unet.tflite`, `Mobile_ResUNet_FP16.tflite`, `YoloV26_320.tflite`, `YoloV8_320_clean_hardneg_fp32.tflite`) | 68.82 MB | Only `YoloV8_320.tflite` (12.60 MB) is active in production; bundling 7 extra models enlarges debug APKs. | Strictly protected by ML asset preservation rules; used by `BenchmarkSuite.java`, `UNetDetector.java`, `ResUNetDetector.java`, and A/B replay tests. |
| `app/src/main/java/.../UNetDetector.java`, `ResUNetDetector.java`, `VeinOpticalFlowTracker.java`, `ProbeLikeProjectionService.java` | 0.06 MB | Non-default detectors/trackers/diagnostic services not active in `MINIMAL_ANTIBLINK` + `YoloV8_320.tflite` production path. | Protected Java source code; required for historical comparison modes (`TemporalMode.LK_EXPERIMENTAL`, etc.) and diagnostic reproducibility. |
| Rendered document page PNG caches in `reports/` (`reports/bab3_diagram_revision/render_pages/`, `reports/bab4_progress_report/render_pages/`, `reports/final_academic_audit/work/render_pages*`, `reports/progress_report_revision/_word_render/pages*`) | ~56.40 MB | Per-page PNG renders created during automated visual formatting audits of the `.docx`/`.pdf` PA reports (whose final `.docx`/`.pdf` deliverables are now in `Dokumen_PA/`). | Located inside `reports/` audit subdirectories alongside QA contact sheets and audit Markdown logs; retained to preserve full visual audit trail. |
| Duplicate pull snapshots in `reports/*_pull/` (`temporal_smoke_pull`, `temporal_smoke_durable_pull*`, `temporal_long_pull`, `temporal_long_final_pull`, etc.) | ~4.20 MB | Intermediate ADB pull folders from iterative smoke and long-run validation trials before `temporal_long_final2_pull`. | Protected experimental telemetry inside `reports/`; documents the chronological device-testing progression on SM-T295. |
| `Dokumen_PA/Progres_PA.docx` vs `Dokumen_PA/Progres_PA_Final_Revisi.docx` | 3.75 MB each | Byte-for-byte identical SHA-256 (`004BAE11F375EAC1...`). | Both represent named milestones (`Progres_PA.docx` root baseline vs `Progres_PA_Final_Revisi.docx` academic audit output); retained under original filenames so neither milestone reference breaks. |

