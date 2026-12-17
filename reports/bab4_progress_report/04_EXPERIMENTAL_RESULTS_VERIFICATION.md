# Verifikasi Hasil Eksperimen Kandidat

| Item kandidat | Hasil verifikasi | Status | Batas interpretasi |
|---|---|---|---|
| Model FP32 NCHW 320 dan CPU 4 thread | Sesuai kode aktif / konfigurasi final | VERIFIED | XNNPACK final nonaktif; benchmark historis dapat memiliki konfigurasi berbeda. |
| Direct replay 10,70 menit; 1.525 inferensi | 641,977 s dan 1.525 baris inferensi tersedia | VERIFIED | `RecordedVideoFrameSource`; bukan live MediaProjection dan bukan telemetry temporal. |
| Direct replay p50/p95 340,372/560,177 ms; 2,375 FPS | Direproduksi dari `final_long_run_events.csv` dan ringkasan sesi | VERIFIED | FPS adalah fresh inference throughput sesi tersebut. |
| Long-run 10,53 menit; 1.700 inferensi | 1.700 event INFERENCE; 631,788 s pada ringkasan | VERIFIED | Tidak ada `SESSION_END` pada force-stop; seluruh baris tersimpan. |
| Long-run interval p50/mean/p95/max 367,512/371,225/385,303/751,273 ms | Nilai interval fresh direproduksi dari telemetry | VERIFIED | Ini interval hasil segar, bukan duration `inference_ms` saja. |
| Long-run state 47/629/77/947 | SEARCH/LOCKED/COAST/LOST direproduksi | VERIFIED | State bukan label target visual/klinis. |
| Bbox–mask mismatch dan depth setelah LOST = 0 | Direproduksi pada state rows | VERIFIED | Membuktikan konsistensi software, bukan ketepatan segmentasi. |
| 117/199 dan 111/111 baseline replay | Direproduksi dari `raw_model_ab_comparison.csv` | VERIFIED | Referensi internal untuk video tunggal; bukan mAP atau generalisasi dataset. |
| Baseline vs hard-negative: FP 6 vs 48 | Direproduksi dengan data/referensi replay yang sama | VERIFIED | Model baseline dipilih; tidak menyatakan evaluasi lintas dataset. |
| Coast 344 ms | 1,0× median clean replay, ghost total 3061,796 ms; sama dengan 1,5× dan kurang dari 2× | VERIFIED | Klasifikasi replay mengikuti referensi internal, bukan review independen. |
| 113 event review | 57 COAST→LOST + 56 LOST→LOCKED, seluruhnya UNREVIEWED | VERIFIED | Tidak ada adjudikasi independen untuk true loss/blink/ghost. |
| INT8 gagal | Full-integer gagal pada skala `CONCATENATION`; tidak dideploy | VERIFIED | Ini bukan bukti INT8 tidak akurat. |
| Skala 0,055556 mm/piksel | Konsisten dengan 20/(416−56) | VERIFIED | Belum validasi fisik atau MAE/RMSE. |
| Akurasi fisik kedalaman | CSV pengukuran fisik tidak memiliki baris | NOT APPLICABLE | MAE/RMSE/bias tidak boleh dihitung. |
| Deteksi/pelacakan/sudut jarum | Tidak ada eksperimen model dan data terverifikasi | UNVERIFIED | Hanya tahap pengembangan berikutnya. |
