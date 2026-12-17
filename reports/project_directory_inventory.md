# Project Directory Inventory (Pre-Cleanup Baseline)

**Project Root:** `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp`  
**Inventory Timestamp:** 2026-12-15  
**Phase Status:** Pre-cleanup read-only snapshot (no files moved, modified, or deleted prior to this report).

---

## 1. Global Summary Metrics

| Metric | Excluding `.git/` | Including `.git/` |
|---|---:|---:|
| **Total Files** | **2,897** | **5,589** |
| **Total Directories** | **920** | *N/A (Git internal)* |
| **Total Disk Usage (Bytes)** | **2,652,061,125 B** | **3,615,146,953 B** |
| **Total Disk Usage (MB)** | **2,529.20 MB** | **3,447.67 MB** |
| **Git Tracked Files (`git ls-files`)** | **104** | — |
| **Word Documents (`.docx`)** | **8** (26.40 MB) | — |
| **PDF Documents (`.pdf`)** | **10** (15.87 MB) | — |
| **Other Word Formats (`.doc/.docm/.dot*`)** | **0** | — |
| **APK Files (`.apk`)** | **6** (809.34 MB) | — |
| **Empty Directories** | **130** (5 non-build, 125 build/cache) | — |
| **Duplicate Filename Groups** | **765** (0 among PA Word/PDF docs) | — |

---

## 2. Current Top-Level Directory & Root File Structure

### 2.1 Top-Level Directories (10)

| Directory | Files | Size (MB) | Size (Bytes) | Assessment |
|---|---:|---:|---:|---|
| `.git/` | 2,692 | 918.47 | 963,085,828 | Git repository metadata — **MUST PRESERVE** |
| `.gradle/` | 16 | 3.07 | 3,214,327 | Local Gradle 8.9 task/checksum cache |
| `app/` | 1,387 | 1,565.44 | 1,641,482,901 | Primary Android app module (`src/`, `build.gradle`, `build/`) |
| `gradle/` | 2 | 0.06 | 63,625 | Gradle Wrapper (`gradle-wrapper.jar`, `gradle-wrapper.properties`) — **MUST PRESERVE** |
| `projection-probe/` | 90 | 0.26 | 272,052 | Minimal MediaProjection diagnostic Android project — **MUST PRESERVE** |
| `referensi/` | 3 | 7.54 | 7,903,107 | Contains 3 PA reference/proposal/guide PDFs -> consolidate into `Dokumen_PA/` |
| `rendered_logbook/` | 0 | 0.00 | 0 | Empty temporary directory -> candidate for safe cleanup |
| `reports/` | 1,244 | 811.55 | 850,975,097 | Central experimental & device validation evidence repository — **MUST PRESERVE** |
| `runs/` | 132 | 105.03 | 110,129,089 | Ultralytics YOLOv8 segmentation training/validation outputs — retain for review |
| `tools/` | 0 | 0.00 | 0 | Empty directory -> candidate for safe cleanup |

### 2.2 Files Located Directly in Project Root (23)

| Filename | Size (Bytes) | Git Tracked | Logical Classification |
|---|---:|:---:|---|
| `.gitignore` | 703 | Yes | Core repository config — keep in root |
| `build.gradle` | 174 | Yes | Root Gradle build script — keep in root |
| `gradle.properties` | 105 | Yes | Gradle JVM/AndroidX config — keep in root |
| `gradlew` | 8,762 | Yes | Unix Gradle wrapper script — keep in root |
| `gradlew.bat` | 2,966 | Yes | Windows Gradle wrapper script — keep in root |
| `local.properties` | 243 | Yes | Local Android SDK path config — keep in root |
| `settings.gradle` | 332 | Yes | Gradle settings (`include ':app'`) — keep in root |
| `Panduan_Progres_PA_SarjanaTerapan_A4 (1).docx` | 2,322,461 | No | **PA Document** (Draft Progres PA) -> move to `Dokumen_PA/` |
| `Panduan_Progres_PA_SarjanaTerapan_A4 (1).pdf` | 1,092,821 | No | **PA Document** (PDF export Draft Progres PA) -> move to `Dokumen_PA/` |
| `Panduan_Progres_PA_SarjanaTerapan_A4 (1)_revisi_laporan_progres.docx` | 2,854,825 | No | **PA Document** (Revisi Laporan Progres PA) -> move to `Dokumen_PA/` |
| `Progres_PA.docx` | 3,932,692 | No | **PA Document** (Laporan Progres PA) -> move to `Dokumen_PA/` |
| `BAB_2_REVISI_FINAL.md` | 44,457 | No | Misplaced PA Markdown draft -> move to `reports/pa_markdown_drafts/` |
| `BAB_3_REVISI_FINAL.md` | 28,843 | No | Misplaced PA Markdown draft -> move to `reports/pa_markdown_drafts/` |
| `LAPORAN_AUDIT_BAB2.md` | 15,435 | No | Misplaced PA audit Markdown -> move to `reports/pa_markdown_drafts/` |
| `LAPORAN_AUDIT_BAB3.md` | 10,974 | No | Misplaced PA audit Markdown -> move to `reports/pa_markdown_drafts/` |
| `MATERI_SLIDE_PRESENTASI.md` | 57,896 | No | Misplaced PA presentation Markdown -> move to `reports/pa_markdown_drafts/` |
| `diagram_desain_sistem_revisi.png` | 458,802 | No | Misplaced Bab 3 system diagram PNG -> move to `reports/bab3_diagram_revision/` |
| `create_logbook.py` | 10,951 | No | Misplaced helper script for PA logbook `.docx` -> move to `reports/pa_markdown_drafts/` |
| `androguard.db` | 4,096 | No | Temporary Androguard SQLite session DB (gitignored) -> safe cleanup |
| `androguard.db-shm` | 32,768 | No | Temporary Androguard SQLite shared-memory file (gitignored) -> safe cleanup |
| `androguard.db-wal` | 28,872 | No | Temporary Androguard SQLite write-ahead log (gitignored) -> safe cleanup |
| `androguard.log` | 23,179,461 | No | Temporary Androguard debug log (22.11 MB, gitignored) -> safe cleanup |
| `calibration_image_sample_data_20x128x128x3_float32.npy` | 3,932,288 | No | Auto-generated `onnx2tf` dummy sample array (gitignored) -> retain in Group C / move out of root if needed |

---

## 3. File Extensions Breakdown (Top 25, Excl. `.git/`)

| Extension | File Count | Total Size (MB) | Primary Location / Role |
|---|---:|---:|---|
| `.png` | 501 | 124.05 | `reports/` contact sheets, pre-inference frames, rendered doc pages, `assets/` |
| `.json` | 292 | 5.75 | Build metadata & `reports/` experiment summaries |
| `.xml` | 289 | 7.44 | Android Manifests, layouts, resources, merged build manifests |
| `.jpg` | 272 | 53.54 | `reports/blinded_expert_review/`, `runs/segment/` |
| `.flat` | 249 | 3.51 | AAPT2 compiled resource intermediates (`app/build/intermediates/`) |
| `.mp4` | 231 | 287.03 | `reports/temporal_event_clips/`, `reports/blinded_expert_review/`, replay outputs |
| `(no_ext)` | 151 | 17.76 | Gradle incremental zip-cache entries & `gradlew` |
| `.md` | 133 | 0.63 | `reports/` validation/audit reports & root PA drafts |
| `.txt` | 133 | 12.11 | `reports/` ADB `dumpsys`, `appops`, `logcat`, thermal/battery snapshots |
| `.dex` | 130 | 22.68 | Compiled Dalvik bytecode intermediates (`build/intermediates/`) |
| `.class` | 120 | 0.58 | Compiled Java bytecode intermediates (`build/intermediates/`) |
| `.csv` | 83 | 2.50 | `reports/` device benchmark, temporal state, & review telemetry |
| `.so` | 64 | 623.03 | Native libraries (`libopencv_java4.so`, `libtensorflowlite_jni.so`) in `build/intermediates/` |
| `.jar` | 46 | 162.23 | Gradle wrapper JAR & compressed asset/dex JARs in `build/intermediates/` |
| `.bin` | 39 | 3.30 | Gradle file hash & desugar graph caches |
| `.tflite` | 28 | 272.43 | `app/src/main/assets/` models, `runs/` weights, & `build/intermediates/` copies |
| `.java` | 22 | 0.32 | Android application & `projection-probe` Java source code |
| `.properties` | 21 | 0.00 | Gradle & Android build metadata |
| `.py` | 10 | 1.35 | Analysis/audit Python scripts (`reports/`, `runs/`, root) |
| `.pdf` | 10 | 15.87 | PA Proposal, Guides, Slide Reference, and Rendered PA Progress Reports |
| `.docx` | 8 | 26.40 | PA Progress Report drafts and chapter revisions |
| `.lock` | 8 | 0.00 | `.gradle/` cache lock files |
| `.mmd` | 8 | 0.00 | Mermaid diagram sources in `reports/progress_report_revision/figures/` |
| `.svg` | 8 | 0.02 | Rendered SVG diagrams in `reports/progress_report_revision/figures/` |
| `.apk` | 6 | 809.34 | Historical, clean-ID production, probe, and build output APKs |

---

## 4. Largest 25 Files (Excl. `.git/`)

| Rank | Size (MB) | Size (Bytes) | Relative Path |
|---:|---:|---:|---|
| 1 | 241.79 | 253,530,527 | `app\build\outputs\apk\debug\app-debug.apk` |
| 2 | 240.77 | 252,467,915 | `app\build\outputs\apk\clean\debug\app-clean-debug.apk` |
| 3 | 240.77 | 252,467,915 | `reports\clean_identity_production.apk` |
| 4 | 85.98 | 90,157,656 | `reports\old_last_known_apk.apk` |
| 5 | 51.78 | 54,293,520 | `app\build\intermediates\merged_native_libs\cleanDebug\out\lib\x86_64\libopencv_java4.so` |
| 6 | 51.78 | 54,293,520 | `app\build\intermediates\merged_native_libs\debug\out\lib\x86_64\libopencv_java4.so` |
| 7 | 51.78 | 54,293,520 | `app\build\intermediates\stripped_native_libs\cleanDebug\out\lib\x86_64\libopencv_java4.so` |
| 8 | 51.78 | 54,293,520 | `app\build\intermediates\stripped_native_libs\debug\out\lib\x86_64\libopencv_java4.so` |
| 9 | 38.29 | 40,147,652 | `app\build\intermediates\merged_native_libs\cleanDebug\out\lib\x86\libopencv_java4.so` |
| 10 | 38.29 | 40,147,652 | `app\build\intermediates\merged_native_libs\debug\out\lib\x86\libopencv_java4.so` |
| 11 | 38.29 | 40,147,652 | `app\build\intermediates\stripped_native_libs\cleanDebug\out\lib\x86\libopencv_java4.so` |
| 12 | 38.29 | 40,147,652 | `app\build\intermediates\stripped_native_libs\debug\out\lib\x86\libopencv_java4.so` |
| 13 | 22.11 | 23,179,461 | `androguard.log` |
| 14 | 19.29 | 20,228,944 | `app\build\intermediates\merged_native_libs\cleanDebug\out\lib\arm64-v8a\libopencv_java4.so` |
| 15 | 19.29 | 20,228,944 | `app\build\intermediates\merged_native_libs\debug\out\lib\arm64-v8a\libopencv_java4.so` |
| 16 | 19.29 | 20,228,944 | `app\build\intermediates\stripped_native_libs\cleanDebug\out\lib\arm64-v8a\libopencv_java4.so` |
| 17 | 19.29 | 20,228,944 | `app\build\intermediates\stripped_native_libs\debug\out\lib\arm64-v8a\libopencv_java4.so` |
| 18 | 17.94 | 18,814,335 | `runs\segment\runs\yolov8_clean_hardneg\weights\best.pt` |
| 19 | 17.94 | 18,814,335 | `runs\segment\runs\yolov8_clean_hardneg\weights\last.pt` |
| 20 | 13.83 | 14,506,676 | `app\build\intermediates\merged_native_libs\cleanDebug\out\lib\armeabi-v7a\libopencv_java4.so` |
| 21 | 13.83 | 14,506,676 | `app\build\intermediates\merged_native_libs\debug\out\lib\armeabi-v7a\libopencv_java4.so` |
| 22 | 13.83 | 14,506,676 | `app\build\intermediates\stripped_native_libs\cleanDebug\out\lib\armeabi-v7a\libopencv_java4.so` |
| 23 | 13.83 | 14,506,676 | `app\build\intermediates\stripped_native_libs\debug\out\lib\armeabi-v7a\libopencv_java4.so` |
| 24 | 12.68 | 13,291,030 | `app\build\intermediates\compressed_assets\cleanDebug\out\assets\yoloV8.tflite.jar` |
| 25 | 12.68 | 13,291,030 | `app\build\intermediates\compressed_assets\debug\out\assets\yoloV8.tflite.jar` |

---

## 5. Critical Asset & APK Hash Baseline

| Artifact | Relative Path | Size (Bytes) | SHA-256 |
|---|---|---:|---|
| **Production FP32 Model** | `app\src\main\assets\YoloV8_320.tflite` | 13,215,292 | `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE` |
| **Clean-ID Production APK (Evidence)** | `reports\clean_identity_production.apk` | 252,467,915 | `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C` |
| **Clean-ID Debug Build Output APK** | `app\build\outputs\apk\clean\debug\app-clean-debug.apk` | 252,467,915 | `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C` |
| **Historical Legacy Validation APK** | `app\build\outputs\apk\debug\app-debug.apk` | 253,530,527 | `23F0AB4D97D558E868F3D00028B0163891D6B0C5D2B0A2F5F907636AAF6837B5` |
| **Old Last Known Working APK** | `reports\old_last_known_apk.apk` | 90,157,656 | `ED23768D54E7B84341542774A77C233CE5F356471341ED8DECAEDE5E17322E67` |
| **Exact-ID Minimal Probe APK** | `reports\production_id_minimal_probe.apk` | 13,686 | `281715871BE7810999624D08774229A6CA223DE32E2C769CD6EBFD7884915196` |
| **Projection-Probe Build Output APK** | `projection-probe\app\build\outputs\apk\debug\app-debug.apk` | 13,686 | `281715871BE7810999624D08774229A6CA223DE32E2C769CD6EBFD7884915196` |

> **Important Finding:** `app\build\outputs\apk\debug\app-debug.apk` (`23F0AB4D...`) is a unique historical APK referenced by `reports/production_package_baseline.md` and `reports/final_device_environment.md` (built prior to the `legacy`/`clean` product flavor split). Therefore, `app\build\outputs\` **must be preserved** and never deleted during intermediate build cleanup.

---

## 6. Inventory of All PA-Related Word & PDF Documents (18 Files)

Content and XML/PDF inspection confirmed that **all 18** Word (`.docx`) and PDF (`.pdf`) files in the repository are directly related to the Tugas Akhir / Proyek Akhir (zero third-party SDK manuals or license PDFs exist in the tree):

| # | Current Relative Path | Type | Size (Bytes) | Category | Verified Content Summary |
|---:|---|---|---:|---|---|
| 1 | `Panduan_Progres_PA_SarjanaTerapan_A4 (1).docx` | `.docx` | 2,322,461 | Laporan Progres PA | Draft awal Laporan Progres PA Robby Arsani Fiorentino (Bab 1–2 pada template PENS) |
| 2 | `Panduan_Progres_PA_SarjanaTerapan_A4 (1).pdf` | `.pdf` | 1,092,821 | Laporan Progres PA | Ekspor PDF 33 halaman dari draft awal Laporan Progres PA (Bab 1–2) |
| 3 | `Panduan_Progres_PA_SarjanaTerapan_A4 (1)_revisi_laporan_progres.docx` | `.docx` | 2,854,825 | Revisi Laporan | Revisi menengah Laporan Progres PA (pembaruan Bab 2 & Bab 3) |
| 4 | `Progres_PA.docx` | `.docx` | 3,932,692 | Laporan Progres PA | Naskah lengkap Laporan Progres PA Bab 1–5 & Daftar Pustaka (baseline root) |
| 5 | `referensi\Panduan_Progres_PA_SarjanaTerapan_A4.pdf` | `.pdf` | 882,874 | Panduan Akademik | Panduan resmi penulisan Laporan Progres PA Sarjana Terapan PENS (15 halaman) |
| 6 | `referensi\SPPA-43.pdf` | `.pdf` | 1,264,831 | Proposal PA | Dokumen Proposal Proyek Akhir (SPPA-43) Robby Arsani Fiorentino (45 halaman) |
| 7 | `referensi\referensistukturslide.pdf` | `.pdf` | 5,755,402 | Referensi Presentasi | Referensi struktur slide presentasi Progres PA PENS (28 halaman) |
| 8 | `reports\bab1_alignment_revision\Progres_PA_Revisi_BAB_1.docx` | `.docx` | 3,887,813 | Revisi BAB I | Naskah Word hasil revisi penyelarasan Bab 1 Laporan Progres PA |
| 9 | `reports\bab3_diagram_revision\Panduan_Progres_PA_SarjanaTerapan_A4_revisi_desain_sistem.docx` | `.docx` | 3,196,799 | Revisi BAB III | Naskah Word revisi Bab 3 Desain Sistem dengan diagram sistem baru |
| 10 | `reports\bab3_diagram_revision\final_render.pdf` | `.pdf` | 1,219,372 | Revisi BAB III | Render PDF (42 halaman) verifikasi tata letak revisi Bab 3 Desain Sistem |
| 11 | `reports\bab4_progress_report\Progres_PA_Revisi_BAB_4.docx` | `.docx` | 3,662,811 | Revisi BAB IV | Naskah Word penyusunan Bab 4 Eksperimen dan Analisis Laporan Progres PA |
| 12 | `reports\bab4_progress_report\bab4_final_render.pdf` | `.pdf` | 1,509,228 | Revisi BAB IV | Render PDF (52 halaman) verifikasi tata letak revisi Bab 4 Laporan Progres PA |
| 13 | `reports\final_academic_audit\Progres_PA_Final_Revisi.docx` | `.docx` | 3,932,692 | Laporan Final Audit | Naskah Word final hasil audit akademik menyeluruh Bab 1–5 & sitasi |
| 14 | `reports\final_academic_audit\Progres_PA_Final_Revisi.pdf` | `.pdf` | 1,505,147 | Laporan Final Audit | Render PDF final (52 halaman) hasil audit akademik menyeluruh |
| 15 | `reports\final_academic_audit\Progres_PA_Review_Changes.docx` | `.docx` | 3,896,179 | Revisi Laporan | Naskah Word versi catatan review perubahan (*review changes*) audit akademik |
| 16 | `reports\progress_report_revision\_word_render\Panduan_Progres_PA_SarjanaTerapan_A4_revisi.pdf` | `.pdf` | 1,135,269 | Revisi Laporan | Render PDF iterasi 1 revisi laporan progres PA |
| 17 | `reports\progress_report_revision\_word_render\Panduan_Progres_PA_SarjanaTerapan_A4_revisi_final.pdf` | `.pdf` | 1,137,443 | Revisi Laporan | Render PDF iterasi 2 revisi laporan progres PA |
| 18 | `reports\progress_report_revision\_word_render\Panduan_Progres_PA_SarjanaTerapan_A4_revisi_final2.pdf` | `.pdf` | 1,142,060 | Revisi Laporan | Render PDF iterasi 3 revisi laporan progres PA |

*Duplicate filename check across all 18 PA documents:* **0 filename collisions** (all 18 basenames are distinct). Note that `Progres_PA.docx` and `Progres_PA_Final_Revisi.docx` have identical SHA-256 content (`004BAE11F375EAC1`) under distinct filenames; both are preserved without overwriting.

---

## 7. Duplicate Filenames, Empty Directories & Temporary/Generated Artifacts

1. **Duplicate Filenames (765 groups):**
   - Over 95% occur between `app\build\intermediates\...\cleanDebug\...` and stale `app\build\intermediates\...\debug\...` (compiled `.class`, `.dex`, `.flat`, `.so`, zip-cache files).
   - Remaining duplicates are distinct experimental run snapshots across `reports\*_pull\` directories (e.g. `replay_model_input_01.png`, `run_summary.json`) and `runs\segment\val*\` plots (`BoxPR_curve.png`, etc.), which are legitimate per-experiment outputs and must be preserved in their respective folders.
2. **Empty Directories (130 total):**
   - **5 non-build empty directories:** `rendered_logbook`, `tools`, `reports\bab1_revision`, `reports\bab4_progress_report\lo_render`, `reports\old_extract`.
   - **125 build/cache empty directories:** inside `.gradle\8.9\`, `app\build\`, and `projection-probe\app\build\`.
3. **Temporary Files & Stale Build Intermediates:**
   - Root Androguard temporary files (`androguard.log` 22.11 MB + `androguard.db`, `androguard.db-shm`, `androguard.db-wal` 65.7 KB = **22.18 MB**), generated during external vendor APK inspection and already listed in `.gitignore`.
   - Stale un-flavored `debug` build intermediates in `app\build\intermediates\*\debug*`, `app\build\generated\*\debug*`, and `app\build\tmp\compileDebugJavaWithJavac` (**500.66 MB**), orphaned after `app/build.gradle` migrated to `legacy` and `clean` product flavors.
