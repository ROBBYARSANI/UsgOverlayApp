# Project Directory Cleanup & PA Document Organization — Execution Report

**Project Root:** `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp`  
**Execution Date:** 2026-12-15  
**Priority Policy Enforced:** `DATA INTEGRITY → PROJECT BUILD INTEGRITY → DOCUMENT ORGANIZATION → DIRECTORY CLEANLINESS`

---

## 1. Before vs. After Directory Summary

| Metric | Pre-Cleanup Baseline | Post-Cleanup Verified | Delta |
|---|---:|---:|---:|
| **Total Files (excl. `.git/`)** | 2,897 | 2,226 | **−671** *(−676 deleted, +5 cleanup reports/indexes)* |
| **Total Directories (excl. `.git/`)** | 920 | 639 | **−281** *(orphaned build & empty dirs pruned; `+2` organized dirs)* |
| **Disk Usage (excl. `.git/`)** | 2,652,061,125 B (**2,529.20 MB**) | 2,103,875,636 B (**2,006.41 MB**) | **−548,185,489 B (−522.79 MB net)** |
| **Disk Usage (incl. `.git/`)** | 3,615,146,953 B (**3,447.67 MB**) | 3,066,961,464 B (**2,924.88 MB**) | **−548,185,489 B (−522.79 MB net)** |
| **Direct Group B Space Deleted** | — | 548,220,558 B (**522.82 MB**) | **522.82 MB recovered** |
| **Files Directly in Project Root** | 23 files | **7 files** (Gradle config & wrapper only) | **−16 root clutter files** |
| **PA Word & PDF Files in `Dokumen_PA/`** | 0 (scattered across 8 folders) | **18** (`8 .docx` + `10 .pdf`, flat layout) | **100% consolidated** |

### Final Project Root Structure

```text
UsgAndroidApp/
├── .git/                         # Intact Git repository (0 commits/pushes made)
├── .gradle/                      # Intact Gradle 8.9 local task cache
├── app/                          # Primary Android module (clean & legacy flavors intact)
│   ├── src/main/                 # Java sources, AndroidManifest.xml, res/, ML assets/
│   ├── build/outputs/apk/        # Preserved verified APKs (cleanDebug & historical debug)
│   └── build.gradle
├── gradle/
│   └── wrapper/                  # gradle-wrapper.jar & gradle-wrapper.properties
├── projection-probe/             # Minimal MediaProjection diagnostic module (100% intact)
├── reports/                      # Central experimental & validation evidence repository
│   ├── blinded_expert_review/    # REVIEW_001..REVIEW_113 (227 files, 100% intact)
│   ├── temporal_event_clips/
│   ├── temporal_event_contact_sheets/
│   ├── pa_markdown_drafts/       # Relocated root Markdown PA drafts & logbook generator
│   ├── project_directory_inventory.md
│   ├── pa_document_move_manifest.csv
│   ├── project_cleanup_candidates.md
│   ├── project_cleanup_execution.md
│   └── ... (all CSV telemetry, traces, & validation Markdown reports intact)
├── Dokumen_PA/                   # Single consolidated PA Word & PDF folder (flat layout)
│   ├── INDEX_DOKUMEN_PA.md
│   └── ... (all 18 PA .docx and .pdf files)
├── runs/                         # Retained Group C Ultralytics YOLOv8 artifacts + .npy sample
├── .gitignore
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── local.properties
└── settings.gradle
```

---

## 2. Answers to the 15 Required Execution Questions

### 1. How many Word documents were found?
**8 Word documents** (all `.docx`, totaling `27,682,365 bytes` / `26.40 MB`; `0` `.doc`, `.docm`, `.dot`, `.dotx`, or `.dotm` files were present anywhere in the project). Every `.docx` file was inspected at the XML paragraph/heading level and confirmed to be directly related to the Tugas Akhir / Proyek Akhir (progress reports, Bab 1/3/4 revisions, academic audit tracked-changes review, and PENS academic writing template).

### 2. How many PDF documents were found?
**10 PDF documents** (totaling `16,640,348 bytes` / `15.87 MB`). Every `.pdf` file was inspected (including direct page inspection of `Panduan_Progres_PA_SarjanaTerapan_A4 (1).pdf`, which was verified to be the 33-page Draft Progress Report Bab 1–2 despite its template-derived filename) and confirmed to be directly related to the PA (proposal `SPPA-43.pdf`, official PENS D4 format guide `Panduan_Progres_PA_SarjanaTerapan_A4.pdf`, seminar presentation reference `referensistukturslide.pdf`, and rendered PA chapter/report PDFs).

### 3. How many PA documents were moved?
**18 PA documents** (`8 .docx` + `10 .pdf`, 100% of the PA Word and PDF documents found across 8 different locations in the workspace) were moved directly into `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp\Dokumen_PA\` in a single flat folder layout, with pre- and post-move SHA-256 verification on every file. All 18 moves are recorded in `reports/pa_document_move_manifest.csv` and indexed in `Dokumen_PA/INDEX_DOKUMEN_PA.md`.

### 4. How many unrelated documents were left in place?
**0 unrelated Word or PDF documents** were found anywhere in the repository (no third-party SDK PDFs, vendor product manuals, or license `.doc`/`.pdf` files existed). Consequently, `0` Word/PDF files needed to be left outside `Dokumen_PA/`.

### 5. How many duplicate filenames were encountered?
- **Among the 18 moved PA Word/PDF documents:** **0 duplicate filenames** were encountered. Every file had a unique basename, so all **18 original filenames were preserved 100% unchanged** without requiring disambiguation suffixes. *(Note: `Progres_PA.docx` and `Progres_PA_Final_Revisi.docx` share identical binary SHA-256 content `004BAE11F375EAC1...` under distinct milestone filenames; both were preserved under their original names.)*
- **Across the wider repository inventory:** `765` duplicate filename groups existed prior to cleanup across generated Gradle build outputs (`classes.dex`, `AndroidManifest.xml`), ADB pull trial snapshots (`temporal_smoke_pull/`, `temporal_long_pull/`), and multi-folder page-render caches (`page-01.png`, etc.), none of which collided during root or `Dokumen_PA/` organization.

### 6. Which files/directories were safely cleaned?
Only demonstrably disposable **Group B** items were removed (plus non-destructive relocation of 8 misplaced non-Gradle root files into organized subdirectories):

1. **Deleted Root Temporary Files (`4 files`, `23,245,197 bytes` / `22.17 MB`):**
   - `androguard.log` (`23,179,461 B`) — gitignored debug log from one-off external APK inspection.
   - `androguard.db` (`4,096 B`), `androguard.db-shm` (`32,768 B`), `androguard.db-wal` (`28,872 B`) — gitignored temporary SQLite session files.
2. **Removed Empty Non-Build Directories (`6 directories`, `0 bytes`):**
   - `referensi/` *(emptied after moving its 3 PA PDFs to `Dokumen_PA/`)*
   - `rendered_logbook/` *(empty temporary folder)*
   - `tools/` *(empty folder)*
   - `reports/bab1_revision/` *(empty folder superseded by `reports/bab1_alignment_revision/`)*
   - `reports/bab4_progress_report/lo_render/` *(empty LibreOffice render temp folder)*
   - `reports/old_extract/` *(empty temp extraction folder)*
3. **Deleted Orphaned Un-flavored `debug` Build Intermediates (`50 directories` + `103` emptied parent intermediate dirs, `667 files`, `524,975,361 bytes` / `500.66 MB`):**
   - Removed orphaned un-flavored `debug`, `debugUnitTest`, `compileDebugJavaWithJavac`, `packageDebug`, and `debug-mergeJavaRes` subdirectories strictly inside `app/build/intermediates/`, `app/build/generated/`, and `app/build/tmp/` (left over from before `legacy` and `clean` product flavors were added to `app/build.gradle`).
   - **Strictly Excluded & Preserved:** `app/build/outputs/` (preserving historical `app/build/outputs/apk/debug/app-debug.apk` and verified `app/build/outputs/apk/clean/debug/app-clean-debug.apk`) and all active `cleanDebug` intermediates.
4. **Relocated Misplaced Root Files (Non-Destructive Moves, `8 files`, SHA-256 Verified):**
   - `BAB_2_REVISI_FINAL.md`, `BAB_3_REVISI_FINAL.md`, `LAPORAN_AUDIT_BAB2.md`, `LAPORAN_AUDIT_BAB3.md`, `MATERI_SLIDE_PRESENTASI.md`, and `create_logbook.py` → `reports/pa_markdown_drafts/`
   - `diagram_desain_sistem_revisi.png` → `reports/bab3_diagram_revision/diagram_desain_sistem_revisi.png`
   - `calibration_image_sample_data_20x128x128x3_float32.npy` → `runs/calibration_image_sample_data_20x128x128x3_float32.npy`

### 7. Which cleanup candidates were retained for manual review?
All **Group C** items documented in `reports/project_cleanup_candidates.md` were **100% retained without deletion**:
- `runs/` (`105.03 MB` Ultralytics `yolov8_clean_hardneg` training/validation plots and weights + relocated `3.75 MB` `calibration_image_sample_data_20x128x128x3_float32.npy`).
- `7` non-production `.tflite` comparison models in `app/src/main/assets/` (`68.82 MB`: `YoloV8_320_clean_hardneg_fp32.tflite`, `YoloV26_320.tflite`, `Mobile_ResUNet_FP16.tflite`, `usg_vein_unet.tflite`, `vena_v1.tflite`, `yoloV8.tflite`, `best.tflite`).
- Historical/experimental Java classes (`UNetDetector.java`, `ResUNetDetector.java`, `VeinOpticalFlowTracker.java`, `ProbeLikeProjectionService.java`).
- Rendered QA page PNG directories inside `reports/` (`~56.40 MB` across `bab3_diagram_revision/render_pages/`, `bab4_progress_report/render_pages/`, `final_academic_audit/work/render_pages*`, and `progress_report_revision/_word_render/pages*`).
- Intermediate ADB pull trial folders inside `reports/*_pull/` (`~4.20 MB`).
- Duplicate-content milestone pair `Dokumen_PA/Progres_PA.docx` and `Dokumen_PA/Progres_PA_Final_Revisi.docx` (`3.75 MB` each).

### 8. How much disk space was recovered, if measurable?
- **Direct Group B deleted bytes:** **548,220,558 bytes (522.82 MB)** (`23,245,197 B` from root `androguard.*` logs/DBs + `524,975,361 B` from orphaned un-flavored `debug` build intermediates).
- **Net workspace disk usage reduction** (measured across the entire workspace after generating all 5 new cleanup reports/indexes and running `gradlew.bat assembleCleanDebug`): **548,185,489 bytes (522.79 MB)** (`2,529.20 MB` → `2,006.41 MB` excluding `.git/`).

### 9. Did any source/configuration file change?
**No.** Zero Java/Kotlin source files, XML manifests, resource files, Gradle build scripts, Gradle properties, or Gradle wrapper files were modified, renamed, moved, or deleted during cleanup. Pre-existing uncommitted edits on the 10 tracked Android files (`app/build.gradle`, `AndroidManifest.xml`, and 8 Java classes) remain byte-for-byte identical to the pre-cleanup `git status --short` baseline.

### 10. Did the production model hash remain correct?
**Yes (`PASS`).**
- File: `app/src/main/assets/YoloV8_320.tflite`
- Verified SHA-256: `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE` (exact match).

### 11. Did the APK hash remain correct?
**Yes (`PASS`).** Every verified and historical APK remained byte-for-byte identical before and after cleanup and after Gradle build verification:
- `reports/clean_identity_production.apk`: `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C` (**exact match**)
- `app/build/outputs/apk/clean/debug/app-clean-debug.apk`: `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C` (**exact match**)
- `app/build/outputs/apk/debug/app-debug.apk` *(historical legacy validation APK)*: `23F0AB4D97D558E868F3D00028B0163891D6B0C5D2B0A2F5F907636AAF6837B5` (**exact match**)
- `reports/old_last_known_apk.apk`: `ED23768D54E7B84341542774A77C233CE5F356471341ED8DECAEDE5E17322E67` (**exact match**)

### 12. Did Gradle build verification pass?
**Yes (`PASS`).**
- Command executed: `.\gradlew.bat assembleCleanDebug --console=plain`
- Result: `BUILD SUCCESSFUL in 39s (32 actionable tasks: 13 executed, 19 up-to-date)`, with `:app:packageCleanDebug UP-TO-DATE` and `:app:assembleCleanDebug UP-TO-DATE`.
- `applicationId` for the `clean` flavor remains `com.example.usgandroidapp.v2` (`applicationId "com.example.usgandroidapp"` + `applicationIdSuffix ".v2"`).

### 13. Did all moved documents remain accessible?
**Yes (`PASS`, 18/18 verified).** Every row in `reports/pa_document_move_manifest.csv` was programmatically verified to exist at its `new_path` inside `Dokumen_PA/` with non-zero file size and identical SHA-256 hash to its pre-move original, and `0` stray `.doc*`/`.dot*`/`.pdf` files remain outside `Dokumen_PA/`.

### 14. Were any documentation references updated?
**Yes — surgical path updates were applied only to active PA draft Markdown files, while historical audit provenance logs were preserved untouched:**
- **Updated (4 active PA draft Markdown files in `reports/pa_markdown_drafts/`):**
  1. `LAPORAN_AUDIT_BAB2.md`: `referensi/SPPA-43.pdf` → `Dokumen_PA/SPPA-43.pdf`
  2. `LAPORAN_AUDIT_BAB3.md`: `referensi/SPPA-43.pdf` → `Dokumen_PA/SPPA-43.pdf` and `referensi/Panduan_Progres_PA_SarjanaTerapan_A4.pdf` → `Dokumen_PA/Panduan_Progres_PA_SarjanaTerapan_A4.pdf`
  3. `MATERI_SLIDE_PRESENTASI.md`: `referensi/referensistukturslide.pdf` → `Dokumen_PA/referensistukturslide.pdf`
  4. `BAB_3_REVISI_FINAL.md`: `diagram_desain_sistem_revisi.png` → `reports/bab3_diagram_revision/diagram_desain_sistem_revisi.png`
- **Documented & Intentionally Not Modified (Historical Audit Provenance & One-Off Helper Scripts):**
  - Historical revision logs in `reports/bab1_alignment_revision/01_BAB1_ALIGNMENT_AUDIT.md`, `reports/bab3_diagram_revision/01_AUDIT_DESAIN_SISTEM_LAMA.md`, `reports/bab4_progress_report/01_AUDIT_KONDISI_LAPORAN_SAAT_INI.md`, `reports/final_academic_audit/01_LAPORAN_AUDIT_KOMPREHENSIF.md`, `reports/final_academic_audit/audit_summary.json`, and historical Word-generation helper scripts (`apply_bab1_revision.py`, `apply_bab3_docx_revision.py`, `apply_bab4_docx.py`, `apply_final_revisions.py`, `reports/progress_report_revision/build_revised_docx.py`) record the historical input/output paths used when those `.docx` revisions were originally generated. Per Section 10 (*"Do not modify historical experimental results. Document references that cannot safely be updated"*), those historical logs and one-off build scripts were left untouched; their moved `.docx`/`.pdf` outputs are mapped in `reports/pa_document_move_manifest.csv`.

### 15. Is the final directory structure cleaner without losing research evidence?
**Yes.** The project root was reduced from **23 mixed files and 10 directories** down to **7 standard Gradle/Git root files and 6 well-defined directories** (`app/`, `gradle/`, `projection-probe/`, `reports/`, `Dokumen_PA/`, `runs/`), **522.82 MB** of disposable logs and orphaned build intermediates were cleaned, all **18** PA Word and PDF documents are consolidated in `Dokumen_PA/` with a complete index and CSV manifest, and **100%** of experimental telemetry, blinded expert review packages (`REVIEW_001`–`REVIEW_113`), MediaProjection traces, verified APKs, and ML assets remain intact.

---

## 3. Git Working Tree Integrity Summary (Section 12)

No automatic `git commit` or `git push` was performed, and zero pre-existing uncommitted source changes were discarded or altered:

- **Modified Tracked Files (`10` — unchanged from pre-cleanup baseline):**
  - `M app/build.gradle`
  - `M app/src/main/AndroidManifest.xml`
  - `M app/src/main/java/com/example/usgandroidapp/MainActivity.java`
  - `M app/src/main/java/com/example/usgandroidapp/MediaProjectionFrameSource.java`
  - `M app/src/main/java/com/example/usgandroidapp/OverlayView.java`
  - `M app/src/main/java/com/example/usgandroidapp/ReplayActivity.java`
  - `M app/src/main/java/com/example/usgandroidapp/VeinDetectionService.java`
  - `M app/src/main/java/com/example/usgandroidapp/VeinKalmanTracker.java`
  - `M app/src/main/java/com/example/usgandroidapp/VeinOpticalFlowTracker.java`
  - `M app/src/main/java/com/example/usgandroidapp/YoloDetector.java`
- **Deleted Tracked Files:** `0`
- **Renamed Tracked Files (`git mv`):** `0` *(all 18 moved PA documents and 8 relocated root draft/diagram files were untracked in Git)*
- **Added / Organized Untracked Directories:** `Dokumen_PA/`, `reports/pa_markdown_drafts/`
- **Untracked Working Tree Entries (`git status --short`):** `232` untracked paths (including `Dokumen_PA/`, `projection-probe/`, and the `reports/` evidence files including `reports/project_cleanup_execution.md`), all preserved in the working tree for user review.
