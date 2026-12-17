# Laporan Integrasi, Audit Decoder & Instrumen Benchmark Head-to-Head Model Kandidat YOLOv8n-seg 320

**Tanggal Audit & Integrasi:** 17 Desember 2026  
**Ruang Kerja:** `D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp`  
**Target Perangkat Fisik:** Samsung Galaxy Tab A 8.0 (2019) `SM-T295` (Snapdragon 429, Android 11, paket produksi `com.example.usgandroidapp.v2`)  
**Status Benchmark On-Device Fisik:** **`NOT_RUN`** *(perangkat fisik belum terhubung saat integrasi; instrumen kode, APK terkompilasi, dan skrip perintah ADB telah siap dijalankan)*

---

## 1. Deliverable 1 — Verifikasi File & Kontrak Tensor (Baseline vs Kandidat)

### 1.1 Verifikasi Integritas Berkas & Penyimpanan APK (`noCompress`)
| Peran Model | Path Asset | Ukuran (Bytes / MB) | SHA-256 Terukur | Kompresi di APK (`app-clean-debug.apk`) | Status |
|---|---|---:|---|---|---|
| **Produksi (Baseline)** | `app/src/main/assets/YoloV8_320.tflite` | `13.215.292 B` (`12,60 MB`) | `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE` | `ZIP_STORED (0)` — `mmap` aktif | **PASS (Utuh)** |
| **Kandidat Baru** | `app/src/main/assets/YoloV8nSeg_320_candidate_20261217_052213.tflite` | `13.714.641 B` (`13,08 MB`) | `65705D3EEB9B3F33202FAC73C173D566C1581E1BE687AB9E06683C8E024EA3CF` | `ZIP_STORED (0)` — `mmap` aktif | **PASS** |

### 1.2 Perbandingan Kontrak Tensor & Kompatibilitas Operator FlatBuffer
Kedua model diinspeksi langsung menggunakan `tensorflow.lite.Interpreter`, `ai_edge_litert`, serta parser skema biner FlatBuffer (`schema_py_generated`):

| Atribut Tensor / Graf | Baseline (`YoloV8_320.tflite`) | Kandidat (`YoloV8nSeg_320_candidate_20261217_052213.tflite`) | Hasil Verifikasi |
|---|---|---|---|
| **Schema & Subgraph** | Schema `v3`, `min_runtime_version=2.3.0`, 1 subgraph, 481 tensor, 292 op | Schema `v3`, `min_runtime_version=2.3.0`, 1 subgraph, 481 tensor, 292 op | **Identik 100%** |
| **`Input[0]`** | `tensor_idx=0`, `'serving_default_args_0'`, shape `[1, 3, 320, 320]`, `float32`, `quant=(0.0, 0)` | `tensor_idx=0`, `'serving_default_args_0'`, shape `[1, 3, 320, 320]`, `float32`, `quant=(0.0, 0)` | **Identik (Planar NCHW FP32)** |
| **`Output[0]`** | `tensor_idx=479`, `'serving_default_output_0_output'`, shape `[1, 37, 2100]`, `float32` | `tensor_idx=479`, `'serving_default_output_0_output'`, shape `[1, 37, 2100]`, `float32` | **Identik (Deteksi di `Output[0]`)** |
| **`Output[1]`** | `tensor_idx=480`, `'serving_default_output_1_output'`, shape `[1, 32, 80, 80]`, `float32` | `tensor_idx=480`, `'serving_default_output_1_output'`, shape `[1, 32, 80, 80]`, `float32` | **Identik (Proto Mask NCHW di `Output[1]`)** |
| **Builtin Operators (14 op)** | `ADD v1`, `CONCATENATION v1`, `CONV_2D v1`, `LOGISTIC v1`, `MAX_POOL_2D v1`, `MUL v1`, `PAD v1`, `RESHAPE v1`, `RESIZE_NEAREST_NEIGHBOR v3`, `SLICE v1`, `SOFTMAX v1`, `SUB v1`, `TRANSPOSE v1`, `TRANSPOSE_CONV v3` | **14 builtin operator & versi yang sama persis** (`ops_cand - ops_base = ∅`, tanpa custom/StableHLO op) | **100% kompatibel dengan `tensorflow-lite:2.14.0` (tanpa upgrade dependency)** |

### 1.3 Hasil Evaluasi Offline pada `assets/benchmark_frames/` & Frame SonoStar `1280×800`
Menggunakan preprocessing identik `YoloDetector.java` (`letterbox 320×320` dengan padding hitam `(0,0,0)`, `RGB / 255.0f`, planar NCHW `[1, 3, 320, 320]`) pada 5 citra di `assets/benchmark_frames/` (`10.500` total proposal):

| Tensor Attr (`Output[0]`) | Baseline (`YoloV8_320.tflite`) | Kandidat (`YoloV8nSeg_320_candidate_...tflite`) |
|---|---|---|
| **`cx`** | `min = 0.001942`, `p50 = 0.492322`, `max = 1.078988` | `min = -0.017321`, `p50 = 0.499270`, `max = 1.016430` *(mencapai `1.019553` pada ROI `768×360`)* |
| **`cy`** | `min = -0.019155`, `p50 = 0.507809`, `max = 0.965074` | `min = 0.014185`, `p50 = 0.504173`, `max = 0.976052` |
| **`w`** | `min = 0.013054`, `p50 = 0.165308`, `max = 0.690915` | `min = 0.014648`, `p50 = 0.247694`, `max = 0.567331` |
| **`h`** | `min = 0.005408`, `p50 = 0.118154`, `max = 0.802846` | `min = 0.019119`, `p50 = 0.130601`, `max = 0.492064` |
| **`conf` (`det[4]`)** | `min = 0.000000`, `p99 = 0.093868`, `max = 0.879674` | `min = 0.000000`, `p99 = 0.000167`, `max = 0.868271` |
| **Proposal `cx > 1` atau `cy > 1`** | **47 / 10.500** | **7 / 10.500** |

**Perbandingan Deteksi Per-Frame (`CONF=0.35`, `NMS=0.45`, `MASK=0.45`):**
- `frame_01.png` (`923×634`): Baseline `n=1 (conf=0.880)` vs Kandidat `n=1 (conf=0.867)` → **`BBox IoU = 0.928`, `Mask IoU = 0.975`**
- `frame_02.png` (`923×634`, tanpa lumen vena oval jelas / hanya bayangan fasia): Baseline `n=1 (conf=0.580)` vs Kandidat `n=0 (max_conf=0.035)`
- `frame_03.png` (`923×634`): Baseline `n=2 (top_conf=0.843)` vs Kandidat `n=1 (top_conf=0.868)` → **`BBox IoU = 0.935`, `Mask IoU = 0.951`**
- `frame_04.png` (`923×634`): Baseline `n=1 (conf=0.825)` vs Kandidat `n=1 (conf=0.852)` → **`BBox IoU = 0.835`, `Mask IoU = 0.897`**
- `frame_05.png` (`923×634`): Baseline `n=1 (conf=0.848)` vs Kandidat `n=1 (conf=0.858)` → **`BBox IoU = 0.905`, `Mask IoU = 0.875`**
- **Frame Layar Asli SonoStar `1280×800` (`reports/model_input_no_overlay.png`, profil `SM_T295_D20`):**
  - Baseline: `conf=0.8990`, `depthMm (ant / center / post) = 1.64 / 2.67 / 3.59 mm` (diameter `1.95 mm`)
  - Kandidat: `conf=0.8305`, `depthMm (ant / center / post) = 1.66 / 2.71 / 3.58 mm` (diameter `1.93 mm`)
  - Konsistensi: **`Mask IoU = 0.931`**, selisih kedalaman pusat **`|ΔcenterDepthMm| = 0.04 mm`**.

---

## 2. Deliverable 2 — Temuan Audit Decoder & Perbaikan Deterministik

1. **Bukti Graf Skala Koordinat (`0.0–1.0` Ternormalisasi):**
   - Cabang bbox `t478` pada `Output[0]` kedua model dihasilkan oleh `MUL(#289, inputs=[466, 4])`, di mana tensor konstanta `4` bernama `'ultralytics.utils.export.engine._NormalizeCoords;'` bernilai tepat **`0.003125` (`1 / 320.0`)**.
   - Karena offset DFL di sel grid tepi sah melebihi batas frame, `cx` teramati mencapai `1.079` (baseline) dan `1.020` (kandidat), serta negatif hingga `-0.024`.
   - Heuristik lama per-proposal `if (cxM <= 1.0f && cyM <= 1.0f)` gagal ketika `cxM > 1.0f` atau `cyM > 1.0f`, sehingga `wM` dan `hM` tidak dikalikan `320` dan deteksi tepi terbuang diam-diam oleh filter `MIN_BOX_PX = 12f`.
2. **Bukti Graf Sigmoid Skor Kelas (`det[4]`):**
   - Cabang skor kelas `t467` diproduksi langsung oleh operator **`LOGISTIC(#278)`** sebelum `CONCATENATION(#290)`. Seluruh nilai empiris berada dalam `[0.0, 0.8993]`. Asumsi bahwa skor kelas sudah melewati sigmoid **terbukti benar 100%**.
3. **Perbaikan Deterministik yang Diterapkan di `YoloDetector.java`:**
   - **Resolusi Skala Sekali Saat Load + Pemisahan Cold-Start (`load_ms` vs `probe_ms`):** Menambahkan `enum CoordScale { AUTO_ON_LOAD, NORMALIZED_0_1, PIXEL_INPUT_SIZE }`. Waktu pemuatan model & inisialisasi `Interpreter` dicatat tersendiri pada `mModelLoadMs` (`getModelLoadMs()`), terpisah penuh dari waktu 1× *dry-run probe* `mCoordProbeMs` (`getCoordProbeMs()`). Pada `AUTO_ON_LOAD`, berlaku aturan tegas tanpa celah: `maxCoord <= 2.0f` → `NORMALIZED_0_1`, selain itu → `PIXEL_320`. Mode eksplisit `CoordScale.NORMALIZED_0_1` melewati probe sama sekali (`probe_ms = 0.0`).
   - **Pemetaan Index Output Berbasis Shape Saat Load:** `resolveOutputIndices()` membaca `mInterpreter.getOutputTensor(idx).shape()` sekali saat konstruktor untuk mengikat `[1, 37, 2100]` dan `[1, 32, 80, 80]` secara eksplisit.
   - **Clamping Tegas Koordinat Negatif / `> 320` ke Batas ROI Sebelum `decodeMask()`:** Keempat sisi kotak (`lRoi, tRoi, rRoi, bRoi`) di-*clamp* pada `[0f, roiWidth] × [0f, roiHeight]` dan diverifikasi `(rRoi - lRoi) >= MIN_BOX_PX` serta `(bRoi - tRoi) >= MIN_BOX_PX`, kemudian di-*clamp* kembali ke `[0, INPUT_SIZE]` dan `[0, PROTO_W - 1] × [0, PROTO_H - 1]` di dalam `decodeMask()`.

---

## 3. Deliverable 3 — Ringkasan Perubahan Kode

`DEFAULT_MODEL_PATH` tetap **`"YoloV8_320.tflite"`** dan seluruh threshold (`CONF 0.35`, `NMS 0.45`, `MASK 0.45`, `MIN_BOX_PX 12`) serta `app/build.gradle` **tidak diubah**:

1. `app/src/main/java/com/example/usgandroidapp/YoloDetector.java`
   - Menambahkan `CANDIDATE_MODEL_PATH = "YoloV8nSeg_320_candidate_20261217_052213.tflite"`, `CoordScale`, `resolveModelAsset()`, pemisahan `getModelLoadMs()` & `getCoordProbeMs()`, `resolveOutputIndices()`, clamping aman ROI/prototype, serta bitset `80×80` `protoMaskBits` (`800 B/deteksi`) + `computeProtoMaskIoU()` untuk evaluasi Mask IoU hemat memori.
2. `app/src/main/java/com/example/usgandroidapp/BenchmarkSuite.java`
   - Menambahkan `runCandidateHeadToHead(Context)` dengan penempatan citra `benchmark_frames/` proporsional (*aspect-preserved*) pada kanvas `1280×800` (`SM_T295_D20`), pencatatan terpisah `load_ms` & `probe_ms`, evaluasi `CPU 4T (XNNPACK=false)`, `CPU 4T (XNNPACK=true)`, dan pemeriksaan `GPU Delegate` via `CompatibilityList`.
   - Tidak menggunakan frame hitam/noise sintetis sebagai uji *false positive*; sumber kontrol negatif dilabeli eksplisit dan diarahkan ke replay video USG nyata bila direktori `negative_usg_frames/` tidak disediakan.
3. `app/src/main/java/com/example/usgandroidapp/MainActivity.java`
   - Menambahkan dukungan extra `--es benchmark candidate` (atau `head_to_head` / `h2h`) untuk memicu `BenchmarkSuite.runCandidateHeadToHead()`.
4. `app/src/main/java/com/example/usgandroidapp/ReplayActivity.java`
   - Menambahkan `--es model_preset baseline|candidate`, `--es coord_scale NORMALIZED_0_1|AUTO_ON_LOAD`, serta mode **`--ez head_to_head true` 2-pass sekuensial** (Pass 1 Baseline berjalan penuh sendirian hingga selesai & ditutup → jeda 1,5 detik → Pass 2 Kandidat berjalan penuh sendirian pada urutan `frame_index` identik) agar perilaku timeout `COAST 344 ms` pada `AntiBlinkStateMachine` tetap autentik.

---

## 4. Deliverable 4 — Instrumen Benchmark Head-to-Head, Skema Log & Perintah ADB Siap Jalan

### 4.1 Status Eksekusi Fisik Saat Ini
| Pengujian | Target Perangkat | Status Saat Ini | Output File di Perangkat (`/storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/`) |
|---|---|---|---|
| **Build Gradle (`assembleDebug`)** | Host PC (`cleanDebug` & `legacyDebug`) | **PASS (`BUILD SUCCESSFUL`)** | `app/build/outputs/apk/clean/debug/app-clean-debug.apk` |
| **Static Head-to-Head Benchmark** | Samsung `SM-T295` | **`NOT_RUN`** | `candidate_head_to_head_benchmark.csv`, `candidate_head_to_head_unique_frames.csv` |
| **2-Pass Sequential Video Replay** | Samsung `SM-T295` | **`NOT_RUN`** | `replay_results/h2h_v8cand/head_to_head_replay_comparison.csv`, `head_to_head_replay_summary.json`, `pass1_baseline/full_temporal_state_events.csv`, `pass2_candidate/full_temporal_state_events.csv` |

### 4.2 Format Output Log & CSV
- **`candidate_head_to_head_benchmark.csv` (Logcat tag: `CandidateBenchmark`):**
  `config_id,config_name,model_path,model_size_mb,delegate,coord_scale,skipped_gpu,load_ms,probe_ms,total_init_ms,prep_p50_ms,inf_p50_ms,inf_mean_ms,inf_p95_ms,post_p50_ms,mask_p50_ms,pipe_p50_ms,pipe_p95_ms,actual_fps,raw_det_count,measured_frames,mean_raw_conf,paired_both_det,mean_bbox_iou_vs_bl,mean_mask_iou_vs_bl,depth_valid_count,mean_center_depth_mm,mean_abs_depth_diff_mm,max_abs_depth_diff_mm,neg_source,neg_frames_tested,neg_fp_count,temp_start_c,temp_end_c,pss_mb`
- **`head_to_head_replay_comparison.csv` (Logcat tag: `ReplayAudit`):**
  `frame_index,video_timestamp_ms,frame_sha256,sha256_match,base_det,cand_det,base_conf,cand_conf,bbox_iou,mask_iou,base_state_before,base_state_after,cand_state_before,cand_state_after,base_visible,cand_visible,base_depth_valid,cand_depth_valid,base_depth_mm,cand_depth_mm,abs_depth_diff_mm,base_fresh_interval_ms,cand_fresh_interval_ms,base_infer_ms,cand_infer_ms,base_total_ms,cand_total_ms`

### 4.3 Langkah Perintah ADB Lengkap (PowerShell — Jalankan Saat SM-T295 Tersambung)

```powershell
$adb = "C:\Users\lenovo\AppData\Local\Android\Sdk\platform-tools\adb.exe"

# 1. Verifikasi koneksi tablet Samsung SM-T295 & install APK cleanDebug terbaru (.v2)
& $adb devices -l
& $adb install -r "D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp\app\build\outputs\apk\clean\debug\app-clean-debug.apk"

# 2. Jalankan Head-to-Head Static Latency & Stage Benchmark (Baseline vs Candidate)
& $adb logcat -c
& $adb shell am start -W -n com.example.usgandroidapp.v2/com.example.usgandroidapp.MainActivity --es benchmark candidate

# Pantau hingga muncul tabel "HEAD-TO-HEAD SUMMARY" (~4.5 menit di SM-T295):
& $adb logcat -v time -s CandidateBenchmark:I YoloDetector:I *:S

# 3. Pastikan video USG asli berada di app-specific storage (.v2) lalu jalankan 2-Pass Sequential Replay
#    (Catatan: sesuaikan sumber VideoUSG.mp4 jika berada di lokasi lain; gunakan frame_step 5 atau 10 untuk seluruh video)
& $adb shell "test -f /storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/VideoUSG.mp4 || cp /sdcard/Download/VideoUSG.mp4 /storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/VideoUSG.mp4"
& $adb logcat -c
& $adb shell "am start -W -n com.example.usgandroidapp.v2/com.example.usgandroidapp.ReplayActivity --es replay_path /storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/VideoUSG.mp4 --es run_label h2h_v8cand --ez head_to_head true --ei frame_step 5 --es coord_scale NORMALIZED_0_1"

# Pantau progres Pass 1 -> Pass 2 -> HEAD_TO_HEAD_SUMMARY:
& $adb logcat -v time -s ReplayAudit:I YoloDetector:I *:S

# 4. Tarik seluruh hasil CSV, JSON, dan Logcat ke folder proyek untuk dianalisis
$outPull = "D:\D4 TEKNIK KOMPUTER\TA\UsgAndroidApp\reports\candidate_h2h_pull"
New-Item -ItemType Directory -Force -Path $outPull | Out-Null
& $adb pull "/storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/candidate_head_to_head_benchmark.csv" $outPull
& $adb pull "/storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/candidate_head_to_head_unique_frames.csv" $outPull
& $adb pull "/storage/emulated/0/Android/data/com.example.usgandroidapp.v2/files/replay_results/h2h_v8cand" $outPull
& $adb logcat -d > "$outPull\sm_t295_candidate_h2h_logcat.txt"
```

---

## 5. Deliverable 5 — Rekomendasi Keputusan Saat Ini

**Keputusan Saat Ini:** **`BELUM DIPROMOSIKAN KE PRODUKSI (PERTAHANKAN YoloV8_320.tflite SEBAGAI DEFAULT SAMPAI BENCHMARK & REPLAY FISIK SM-T295 SELESAI)`**

**Dasar Teknis Berdasarkan Data yang Sudah Terukur:**
1. **Sinyal Positif Kuat dari Audit Offline:**
   - Kontrak tensor dan ke-14 operator FlatBuffer identik 100% dengan baseline (tanpa risiko inkompatibilitas runtime `tensorflow-lite:2.14.0`).
   - Penekanan skor background jauh lebih bersih (`p99 = 0.000167` vs baseline `0.093868`), mengeliminasi deteksi ganda pada `frame_03.png` dan menahan deteksi meragukan pada bayangan fasia `frame_02.png`.
   - Konsistensi segmentasi dan geometri fisik sangat tinggi pada citra vena jelas (`Mask IoU = 0.875–0.975`, dan selisih kedalaman `DepthCalibration` `SM_T295_D20` hanya **`0.04 mm`** dengan `Mask IoU = 0.931` pada frame layar asli SonoStar `1280×800`).
2. **Alasan Wajib Menunggu Bukti On-Device Sebelum Promosi:**
   - Test split evaluasi di Colab (`132` citra) **belum memuat citra background/tanpa vena**, sehingga laju *false positive* aktual pada segmen transisi probe / jaringan tanpa vena wajib dibuktikan melalui **2-pass sequential video replay** (`h2h_v8cand`) pada `VideoUSG.mp4`.
   - Latensi aktual di CPU Cortex-A53 `SM-T295` (`inf_p50_ms`, `inf_p95_ms`, `load_ms`) dan episode *flicker* pada `AntiBlinkStateMachine (COAST 344 ms)` masih berstatus **`NOT_RUN`**.
3. **Kriteria Promosi Objektif Begitu Anda Mengirimkan Hasil `candidate_h2h_pull`:**
   - Latensi median inferensi (`CD_CPU4_REF` `inf_p50_ms`) setara (dalam margin `≤ +5%`) atau lebih cepat dibanding `BL_CPU4_REF`;
   - Tidak terjadi lonjakan *false positive* pada segmen video USG tanpa vena (`candidate_only_detected_frames` pada interval non-vena `≤` baseline);
   - Episode *flicker* (`candidate_flicker_episodes`) tidak memburuk dan konsistensi kedalaman median `|Δdepth_mm| ≤ 0.25 mm` pada frame vena stabil.
