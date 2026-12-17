# Registri Eksperimen dan Asal-Usul Bukti

| ID | Eksperimen | Tujuan / konfigurasi utama | Data dan bukti | Tanggal bukti | Status |
|---|---|---|---|---|---|
| E01 | Kontrak model dan pipeline Android | `YoloV8_320.tflite`, FP32, NCHW 320, CPU | Kode aktif dan audit teknis | 2026-10-29 dan kode saat ini | COMPLETED AND VERIFIED |
| E02 | Profiling Android awal | Mengukur pipeline berbasis MediaProjection dan EMA historis | `android_latency_benchmark.md`, 200 sampel steady-state | 2026-10-30 | COMPLETED — VERIFICATION INCOMPLETE; konfigurasi historis |
| E03 | Benchmark konfigurasi runtime | FP32 2–4 thread, XNNPACK, NNAPI, YoloV26 | `tflite_benchmark_results.csv` | Tidak semua tanggal sesi tersedia | COMPLETED — VERIFICATION INCOMPLETE |
| E04 | Replay bersih model baseline vs hard-negative | Dua FP32 pada 199 frame dengan referensi target internal | `raw_model_ab_comparison.csv`, `clean_replay_antiblink.md` | Bukti laporan tersedia | COMPLETED AND VERIFIED dalam ruang lingkup replay |
| E05 | Pemilihan durasi COAST | 1,0×, 1,5×, 2,0× interval median; referensi replay | `antiblink_coast_comparison.csv` | Bukti laporan tersedia | COMPLETED AND VERIFIED dalam ruang lingkup replay |
| E06 | Interpolasi display | Durasi 0, 50, 75, 100 ms | `display_interpolation_comparison.csv` | Bukti laporan tersedia | COMPLETED — VERIFICATION INCOMPLETE; bukan uji pengalaman pengguna |
| E07 | Direct FP32 replay jangka panjang | 1.525 inferensi melalui `RecordedVideoFrameSource` | `final_long_run_events.csv`, `final_sm_t295_*` | 2026-11-30 | COMPLETED AND VERIFIED untuk latency replay |
| E08 | Pipeline temporal jangka panjang | FSM produksi, coast 344 ms, 1.700 inferensi | CSV `temporal_long_physical2`, `final_full_pipeline_performance.csv` | 2026-11-30 | COMPLETED AND VERIFIED dengan batas klasifikasi visual |
| E09 | Paket review temporal | 57 COAST→LOST dan 56 LOST→LOCKED | `temporal_event_review.csv`, form/adjudication reviewer | 2026-11-30 | COMPLETED — VERIFICATION INCOMPLETE; 113 event UNREVIEWED |
| E10 | Konversi INT8 | Full-integer TFLite | `int8_production_decision.md`, log/artifact konversi | Bukti laporan tersedia | FAILED EXPERIMENT |
| E11 | Kalibrasi kedalaman profil | SM_T295_D20, 1280×800, D:20 mm | `DepthCalibration`, `depth_calibration_result.md` | Bukti laporan tersedia | COMPLETED AND VERIFIED untuk konfigurasi/perhitungan |
| E12 | Validasi fisik kedalaman | Phantom/acuan independen dan MAE/RMSE | `depth_physical_experiment.csv` kosong; protokol tersedia | 2026-11-30 | PLANNED |
| E13 | Akuisisi pendahuluan jarum | Citra jarum dalam air | Disebut pada BAB 1; metadata/uji detector tidak tersedia | Tidak dapat dipastikan | PRELIMINARY / UNVERIFIED |

**Catatan asal data.** E04 memakai video replay bersih 1080×632 pada 24 fps, 199 frame. E07 dan E08 sama-sama memakai replay pada SM-T295, namun E07 adalah permukaan replay RAW dan E08 mengaktifkan service temporal; hasilnya tidak digabung sebagai satu eksperimen. Model produksi yang tercatat adalah FP32 `YoloV8_320.tflite`; model hard-negative hanya pembanding terpisah.
