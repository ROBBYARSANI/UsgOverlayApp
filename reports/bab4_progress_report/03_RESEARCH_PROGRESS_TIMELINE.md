# Kronologi Progres Penelitian Berbasis Bukti

| Tahap | Permasalahan → tujuan → hasil → keputusan | Bukti pendukung |
|---|---|---|
| A. Deteksi/segmentasi vena | Model instance segmentation diperlukan agar geometri lumen tidak hanya berasal dari bbox. Artefak aplikasi menunjukkan model segmen aktif; konfigurasi pelatihan dan split data tidak tersedia pada workspace. | `YoloDetector.java`, audit model, hasil replay E04 |
| B. Implementasi Android | Model perlu dijalankan pada perangkat edge dengan pemetaan ROI dan mask yang konsisten. Pipeline TFLite, letterbox, NCHW, NMS, dan cropped mask decoding diterapkan. | Kode aktif, BAB 3, replay E04/E07 |
| C. Optimasi model | Konfigurasi CPU dan model kandidat dibandingkan. INT8 tidak menghasilkan aset full-integer yang valid; FP32 dipertahankan. | `tflite_benchmark_results.csv`, `int8_production_decision.md` |
| D. Stabilisasi temporal | EMA/Kalman/LK memiliki trade-off historis. Desain akhir memilih FSM minimal agar penahanan sementara tidak disamakan dengan prediksi gerak. | `temporal_method_comparison.csv`, `AntiBlinkStateMachine.java` |
| E. Validasi temporal/performa | MediaProjection dapat memasukkan overlay ke input. Replay bersih memisahkan input dari presentasi; kemudian dilakukan direct replay dan long-run temporal. | `model_input_feedback_audit.md`, E04, E07, E08 |
| F. Estimasi kedalaman | Pusat bbox tidak digunakan sebagai geometri dinding. Komponen utama mask menyediakan dinding anterior, pusat, posterior; profil D:20 mengubah piksel ke mm. | `DepthCalibration.java`, artefak kalibrasi |
| G. Jarum | Citra awal dalam air hanya mendukung eksplorasi visual, bukan evaluasi deteksi terhadap vena. | BAB 1; tidak ada eksperimen detector jarum terverifikasi |

Kronologi ini tidak menganggap benchmark historis sebagai konfigurasi akhir. Konfigurasi final yang dicatat untuk service adalah FP32, CPU empat thread, XNNPACK nonaktif, `MINIMAL_ANTIBLINK`, coast 344 ms, dan interpolasi tampilan 75 ms.
