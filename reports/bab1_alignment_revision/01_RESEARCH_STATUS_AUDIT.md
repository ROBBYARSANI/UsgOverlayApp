# 01. Audit Status Riset Aktual


**Tanggal audit:** 10 Desember 2026  
**Dokumen sumber yang tidak diubah:** `Progres_PA.docx`  
**SHA-256 sumber sebelum revisi:** `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`  
**Dokumen keluaran:** `Progres_PA_Revisi_BAB_1.docx`  
**SHA-256 keluaran:** `C752BB1C99D52167CF326F9068A087FE11D98F3DA8A33F1A2EE0B8F8AB7BEA6D`


## Dasar pemeriksaan

Pemeriksaan dilakukan terhadap kode aplikasi Android di `app/`, aset model, konfigurasi Gradle/manifest, dan bukti eksperimen pada `reports/`. Tidak ditemukan `main.py`, `config.json`, `app/*.py`, direktori `models/`, direktori `research/`, atau README di akar workspace. Karena itu, fakta implementasi diturunkan dari kode Java/Android dan artefak evaluasi yang tersedia, bukan dari asumsi arsitektur Python/desktop.

## Matriks status komponen

| Komponen/target | Bukti aktual | Status | Batas interpretasi |
|---|---|---|---|
| Platform aplikasi | Android Java; `MainActivity`, `VeinDetectionService`, dan overlay; `MediaProjection` untuk sumber layar | Terimplementasi | Bukan aplikasi desktop Python/Win32/OpenCV. |
| Sumber frame replay | `RecordedVideoFrameSource` dipakai untuk evaluasi replay bersih | Terimplementasi dan dievaluasi terbatas | Replay tidak ekuivalen dengan akuisisi live. |
| Sumber frame live | `MediaProjectionFrameSource` tersedia | Terimplementasi, validasi belum lengkap | Audit mencatat risiko self-overlay feedback pada input. |
| Pra-pemrosesan aktif | ROI tetap, letterbox 320 x 320, normalisasi RGB NCHW float32 | Terimplementasi | Tidak tersedia eksperimen pembanding ROI. |
| RML-BF/CLAHE | Tidak dipanggil oleh pipeline produksi | Belum diimplementasikan | Tidak boleh diklaim meningkatkan speckle atau kontras. |
| Model produksi | `YoloV8_320.tflite` FP32 melalui `YoloDetector`; masukan `[1,3,320,320]`, keluaran deteksi dan prototype mask | Terimplementasi | Metadata pelatihan tidak tersedia di workspace. |
| INT8 | Kandidat full-integer gagal pada pemeriksaan skala `CONCATENATION` | Tidak dideploy | Kegagalan artefak bukan bukti ketidakakuratan INT8. |
| Segmentasi vena | Mask instance, bbox, centroid, confidence, dan overlay | Terimplementasi; bukti replay tersedia | Bukan validasi klinis atau generalisasi seluruh kondisi. |
| Stabilisasi temporal produksi | `MINIMAL_ANTIBLINK`; state SEARCH/LOCKED/COAST/LOST; coast 344 ms | Terimplementasi; telemetry replay tersedia | Bukan pelacakan prediktif dan tidak membuktikan kebenaran target visual. |
| EMA/Kalman/Lucas-Kanade | Tersedia sebagai mode alternatif/historis | Bukan konfigurasi produksi default | Tidak boleh dinyatakan berjalan serentak. |
| Kedalaman vena | Geometri mask dan profil `SM_T295_D20` menghasilkan estimasi anterior/pusat/posterior | Terimplementasi sebagai konversi profil | Validasi phantom/kaliper dan MAE/RMSE fisik belum tersedia. |
| Jarum: tip, shaft, tracking, depth, angle | Tidak ada detector/tracker aktif; citra awal jarum di air ada | Direncanakan | Belum ada data/anotasi/evaluasi yang cukup. |
| Validasi klinis | Tidak ada artefak validasi klinis | Belum dilakukan | Tidak boleh mengklaim peningkatan keberhasilan atau keselamatan tindakan. |

## Bukti eksperimen yang relevan

Direct replay di SM-T295 berdurasi 641,977 s mencatat 1.525 inferensi segar, median inferensi 340,372 ms, p95 561,324 ms, dan throughput 2,375 FPS. Long-run temporal pada replay berdurasi 631,788 s dengan 1.700 event inferensi; telemetry mencatat ketidaksesuaian bbox/mask dan nilai kedalaman numerik setelah LOST masing-masing nol. Angka tersebut dibatasi pada konfigurasi dan sumber replay yang diuji; angka tersebut bukan metrik klinis maupun akurasi kedalaman fisik.

## Kesimpulan status

Status riset keseluruhan adalah **PROGRES PARSIAL**. Subsistem vena di Android memiliki bukti implementasi dan evaluasi replay terbatas. Penyempurnaan validasi live, validasi fisik kedalaman, data serta modul jarum, dan evaluasi klinis masih diperlukan.
