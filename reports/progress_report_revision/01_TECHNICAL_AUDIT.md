# Audit Teknis Read-Only

## Ruang lingkup dan metode

Audit dilakukan tanpa mengubah source code, aset model, konfigurasi Gradle, maupun berkas hasil uji. Bukti utama ditelusuri dari kelas Java pada `app/src/main/java/com/example/usgandroidapp`, aset model, konfigurasi build, dan laporan eksperimen di `reports/`. Naskah BAB 1 hingga 2.2 tidak diubah. Panduan progres yang tersedia dan audit lokal BAB 3 sama-sama menetapkan struktur utama BAB 3: **3.1 Deskripsi Solusi** dan **3.2 Perancangan Sistem**.

## Ringkasan jalur eksekusi yang terverifikasi

Jalur live dimulai dari `MainActivity`, yang memperoleh izin `MediaProjection` dan menjalankan `VeinDetectionService` sebagai foreground service. Service membuat `MediaProjectionFrameSource`, menaruh hanya frame terbaru pada `AtomicReference`, lalu menjalankan satu worker inferensi. Frame tidak diantrikan; frame lama dibuang ketika inference worker masih sibuk. `YoloDetector` memotong ROI, melakukan letterbox ke 320 x 320, membentuk tensor NCHW FP32, memanggil TensorFlow Lite Interpreter, menyaring proposal, melakukan NMS, dan mendekode mask terpotong. Hasil terbaik dikirim ke `AntiBlinkStateMachine` pada konfigurasi produksi, lalu ke `OverlayView`.

Jalur replay tidak menggunakan `MediaProjection`: `ReplayActivity` membuat `RecordedVideoFrameSource`, meng-hash bitmap hasil decoder sebelum inferensi, dan hanya mengirim salinan ke tampilan. Ini adalah bukti desain isolasi umpan balik overlay untuk pengujian replay, tetapi bukan bukti bahwa live capture telah tervalidasi dengan metode yang sama.

## Matriks keterlacakan bukti

| Komponen | Klaim yang aman dalam laporan | Bukti source code | Bukti eksperimen/dokumen | Status aktual | Implikasi naskah |
|---|---|---|---|---|---|
| Akuisisi live | Aplikasi menyediakan capture layar melalui MediaProjection. | `MediaProjectionFrameSource.java:17-119`; `VeinDetectionService.java:346-397` | Konfigurasi produksi mencatat sumber live. | IMPLEMENTED - VALIDATION INCOMPLETE | Jangan menyamakan replay dengan validasi live. |
| Replay bersih | Replay memakai bitmap decoder, bukan pixel tampilan. | `RecordedVideoFrameSource.java`; `ReplayActivity.java:28-29, 119-120` | `clean_replay_antiblink.md`, sampel pre-inference. | IMPLEMENTED AND VALIDATED | Boleh digunakan sebagai bukti isolasi replay. |
| ROI dan letterbox | ROI live adalah 60% lebar, 45% tinggi, mulai 7% tinggi; input 320 x 320 dengan rasio dipertahankan. | `VeinDetectionService.java:164-169, 483-492`; `YoloDetector.java:322-326, 387-430` | Kode aktif. | IMPLEMENTED | Nyatakan sebagai pra-pemrosesan aktif. |
| Normalisasi/tensor | RGB dibagi 255 melalui LUT dan ditata NCHW FP32 `[1,3,320,320]`. | `YoloDetector.java:31-44, 228-243, 329-340` | `fp32_reference_model.md`. | IMPLEMENTED AND VALIDATED | Tidak perlu mengklaim enhancement RML-BF/CLAHE. |
| Model aktif | Aset aktif default adalah `YoloV8_320.tflite`, FP32, SHA-256 `778FB6...646EBE`. | `YoloDetector.java:54, 224-250`; `VeinDetectionService.java:281-328` | `final_production_configuration.md`; `fp32_reference_model.md`. | IMPLEMENTED AND VALIDATED | Bedakan dari aset U-Net/ResUNet/candidate lain. |
| Inferensi TFLite | Interpreter menggunakan CPU 4 thread secara default. Dependensi GPU ada, tetapi pemakaian GPU tidak dibuktikan sebagai konfigurasi produksi. | `YoloDetector.java:66-95, 246-250`; `app/build.gradle` | Benchmark/replay FP32. | IMPLEMENTED - VALIDATION INCOMPLETE | Jangan mengklaim GPU/NNAPI aktif dalam produksi. |
| Deteksi dan mask | Keluaran dianggap `[1,37,2100]` dan `[1,32,80,80]`; `conf=0,35`, NMS IoU `0,45`, mask `0,45`. | `YoloDetector.java:31-35, 100-104, 461-529, 595-710` | `fp32_reference_model.md`. | IMPLEMENTED AND VALIDATED | Uraikan decoding mask sesuai kode, bukan sebagai output biner bawaan model. |
| Kedalaman vena | Mask terbesar berketetanggaan-8 dipakai untuk dinding anterior, centroid, posterior dan konversi profil `SM_T295_D20`. | `DepthCalibration.java:55-69, 130-215`; `YoloDetector.java:600-627` | `depth_formula_audit.md`. | IMPLEMENTED - VALIDATION INCOMPLETE | Ini estimasi geometris terkalibrasi; akurasi fisik belum boleh diklaim. |
| Stabilisasi produksi | `SEARCH`, `LOCKED`, `COAST`, `LOST`; hasil terakhir ditahan pada COAST maksimal 344 ms. Tidak ada prediksi gerak pada kelas ini. | `AntiBlinkStateMachine.java:3-86`; `VeinDetectionService.java:79-80, 501-516` | `final_temporal_physical_validation.md`. | IMPLEMENTED AND VALIDATED secara telemetri | Jangan menulis bahwa state machine melakukan Kalman, EMA, asosiasi spasial, atau hysteresis. |
| Hysteresis 0,55/0,40 | Terdapat untuk `pickBestWithHysteresis`, tetapi jalur `MINIMAL_ANTIBLINK` memilih confidence tertinggi tanpa method itu. | `VeinDetectionService.java:150-155, 494-496, 501-504` | Pemeriksaan jalur kode. | EXPERIMENTAL/ALTERNATIVE | Ketidaksesuaian dengan laporan lama; tidak boleh disebut mekanisme produksi anti-blink. |
| EMA/Kalman/LK | Mode `EMA`, `KALMAN`, dan `LK_EXPERIMENTAL` tersedia sebagai pembanding. | `TemporalMode.java`; `VeinDetectionService.java:518-608`; tracker terkait | Laporan komparasi temporal tersedia. | EXPERIMENTAL | Sebut sebagai alternatif evaluasi, bukan konfigurasi final. |
| Interpolasi visual | Bounding box diinterpolasi 75 ms pada `OverlayView`; lonjakan besar disnap. | `OverlayView.java:187-255, 328-436` | Laporan replay memuat komparasi tampilan; long-run tidak mengukur ulang. | IMPLEMENTED - VALIDATION INCOMPLETE | Pisahkan koordinat deteksi segar dari posisi gambar tampilan. |
| Deteksi jarum/sudut | Tidak ada kelas, aset, atau panggilan inference needle pada jalur aktif. | Pencarian `needle` pada source aktif; jalur service hanya YOLO vena. | `depth_physical_accuracy.md` menyatakan protokol masa depan. | PLANNED | Tulis hanya sebagai rancangan pengembangan. |
| Validasi klinis | Tidak ditemukan protokol maupun hasil uji klinis keberhasilan venipuncture. | Tidak ada modul/protokol pada workspace. | Tidak ada bukti. | PLANNED | Jangan membuat klaim klinis. |

## Status metode

| Metode/artefak | Status | Catatan audit |
|---|---|---|
| FrameSource, MediaProjectionFrameSource, RecordedVideoFrameSource | IMPLEMENTED | Live dan replay dipisahkan. |
| RML-BF dan CLAHE | UNVERIFIED untuk produksi | Tidak ditemukan pemanggilan pada pipeline Java aktif. |
| ROI, letterbox, normalisasi NCHW FP32 | IMPLEMENTED | Dipanggil oleh `YoloDetector.detect`. |
| YOLOv8n-seg TFLite FP32 | IMPLEMENTED AND VALIDATED | Model default dan kontrak tensor terdokumentasi. |
| FP16/INT8 | SUPERSEDED/EXPERIMENTAL | INT8 tidak dideploy; kandidat tidak menjadi produksi. |
| Cropped mask decoding | IMPLEMENTED | Mask dipotong dalam ruang prototipe lalu dibentang ke bbox. |
| Anti-Blink FSM | IMPLEMENTED AND VALIDATED secara telemetri | 1.700 event replay fisik terdokumentasi, tetapi validitas target tiap transisi belum direview pakar. |
| EMA, Kalman, LK | EXPERIMENTAL | Mode alternatif, bukan default. |
| Kalibrasi `SM_T295_D20` | IMPLEMENTED - VALIDATION INCOMPLETE | Profil menolak resolusi selain 1280 x 800. |
| Akurasi kedalaman fisik | UNVERIFIED | CSV acuan fisik kosong; MAE/RMSE tidak tersedia. |
| Deteksi, pelacakan, dan sudut jarum | PLANNED | Tidak ada bukti implementasi aktif. |

## Temuan ketidaksesuaian penting

1. `BAB_2_REVISI_FINAL.md` masih memuat placeholder referensi dan sejumlah klaim yang lebih kuat daripada bukti terbaru. Artefak revisi ini tidak mengadopsinya.
2. Laporan lama menggambarkan confidence hysteresis 0,55/0,40 sebagai bagian anti-blink produksi. Kode menunjukkan jalur `MINIMAL_ANTIBLINK` melewati `pickBestWithHysteresis`; hanya kandidat post-NMS ber-confidence tertinggi yang dikirim ke state machine.
3. Aset dan kelas `UNetDetector`/`ResUNetDetector` ada, tetapi `VeinDetectionService` menginisialisasi `YoloDetector`. Keduanya bukan model produksi.
4. `README_model.md` mendeskripsikan kontrak model lama 640 x 640 (`vena_v1.tflite`), bertentangan dengan kode aktif. README tersebut tidak boleh dijadikan acuan produksi.
5. Bukti temporal long-run mendukung sinkronisasi state/mask/depth dalam telemetri, tetapi 57 transisi COAST->LOST dan 56 LOST->LOCKED masih berstatus ambigu tanpa review klip sumber.
6. Profil kedalaman menggunakan `skinSurfaceY=56` sebagai rujukan manual/sesi yang belum terbukti oleh acuan fisik independen.

## Kesimpulan audit

Ruang lingkup progres yang dapat dipertanggungjawabkan adalah segmentasi lumen vena berbasis YOLOv8-seg FP32 di Android, estimasi geometris kedalaman berbasis mask dan profil, serta kontrol visibilitas overlay. Sistem belum membuktikan akurasi kedalaman fisik, deteksi jarum, hubungan tip jarum-lumen, estimasi sudut, atau manfaat klinis.
