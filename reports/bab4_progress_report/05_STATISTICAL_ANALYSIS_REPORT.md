# Laporan Analisis Statistik yang Dapat Direproduksi

Script `analysis/analyze_bab4_evidence.py` membaca CSV sumber tanpa menulis ulang data mentah. Ringkasan yang dihasilkan disimpan pada `processed_data/`.

## Aturan pemrosesan

- `raw_model_ab_comparison.csv`: seluruh 199 frame digunakan; TP/FP/FN/TN memakai kolom status yang sudah dipasangkan dengan referensi replay.
- `temporal_long_physical2/full_temporal_state_events.csv`: hanya baris `event_type=INFERENCE` (N=1.700) digunakan; interval fresh pertama bernilai 0 dan dikeluarkan dari statistik interval (N=1.699).
- `final_long_run_events.csv`: seluruh 1.525 baris inferensi dipakai tanpa penghapusan outlier.
- Tidak ada outlier yang dihapus, tidak ada data sintetis, dan tidak ada metrik supervised mask yang dihitung karena ground truth mask per piksel tidak tersedia.

## Hasil utama

| Analisis | Hasil |
|---|---|
| Baseline FP32 replay | TP 111, FP 6, FN 0, TN 82; precision 94,87%; recall 100,00%; centroid error rata-rata 0,708 px pada TP. |
| Kandidat hard-negative replay | TP 111, FP 48, FN 0, TN 40; precision 69,81%; recall 100,00%; centroid error rata-rata 2,748 px. |
| Direct replay FP32 | N=1.525; `inference_ms` mean 387,898; p50 340,372; p95 561,324; p99 1.492,370; max 2.173,600 ms. |
| Long-run temporal | N=1.700; `inference_ms` mean 340,379; p50 336,816; p95 350,344; max 708,655 ms. |
| Long-run interval hasil segar | N=1.699; mean 371,225; p50 367,512; p95 385,321; p99 468,241; max 751,273 ms. |
| State long-run | SEARCH 47, LOCKED 629, COAST 77, LOST 947; 77 LOCKED→COAST, 20 COAST→LOCKED, 57 COAST→LOST, 56 LOST→LOCKED. |
| Review temporal | 113 event dipaketkan dan seluruhnya `UNREVIEWED`; tidak ada laju false blink/ghost yang dapat dihitung. |
| Kedalaman fisik | N=0; MAE, RMSE, bias, dan repeatability tidak dapat dihitung. |

**Catatan definisi.** Nilai interval fresh mengukur selisih waktu antarhasil segar; nilai ini berbeda dari kolom `inference_ms`. Laporan ringkasan `final_full_pipeline_performance.csv` memiliki nilai yang diberi label inference p50/p95 berbeda dari distribusi kolom `inference_ms`; BAB 4 melaporkan keduanya menurut definisinya dan tidak menyamakannya.
