# Laporan Validasi Akhir Revisi BAB 3

## Verdict akhir: PARTIAL

Dokumen Word hasil revisi dapat dibuka dan diekspor oleh Microsoft Word. BAB 3 telah direstrukturisasi mengikuti diagram yang ditentukan, diagram asli tertanam sebagai Gambar 3.1, dan seluruh subbab 3.2.1 sampai 3.2.9 tersedia. Verdict **PARTIAL** dipilih secara sengaja karena masih terdapat konflik material antara penyederhanaan status pada diagram dan jalur produksi aktual: hysteresis/Kalman tidak berjalan pada `MINIMAL_ANTIBLINK`, label 60 Hz bukan FPS inferensi, serta validasi fisik/klinis dan subsistem jarum belum selesai. Konflik tersebut tidak disembunyikan; batasannya dinyatakan pada BAB 3 dan laporan ketidaksesuaian.

## Gate 7.1 — Konsistensi diagram: PASS DENGAN BATASAN TERCATAT

- Gambar 3.1 adalah `diagram_desain_sistem_revisi.png` asli, tertanam langsung sebagai PNG, tanpa crop atau perubahan rasio aspek.
- Semua kelompok diagram dibahas: hardware/akuisisi, pra-pemrosesan, deteksi-segmentasi, stabilisasi temporal, rancangan jarum, kalibrasi-geometri, dan output/visualisasi.
- Urutan 3.2.1–3.2.9 mengikuti alur fungsi diagram.
- Ketidaksesuaian semantik dicatat dalam `02_DIAGRAM_DISCREPANCY_REPORT.md`; gambar tidak diganti.

## Gate 7.2 — Akurasi teknis: PASS DENGAN BATASAN TERCATAT

| Item yang diverifikasi | Hasil |
|---|---|
| Model dan tensor | `YoloV8_320.tflite`, FP32, input `[1,3,320,320]`, keluaran `[1,37,2100]` dan `[1,32,80,80]`. |
| Parameter detector | Confidence 0,35; IoU NMS 0,45; threshold mask 0,45; bbox minimum 12 px; CPU default empat thread. |
| Pra-pemrosesan | ROI W 0,60; H 0,45; top 0,07; letterbox 320 × 320; buffer/lookup table digunakan ulang tanpa klaim GC nol. |
| Stabilisasi produksi | `MINIMAL_ANTIBLINK`, state SEARCH/LOCKED/COAST/LOST, coast 344 ms. |
| Metode alternatif | Hysteresis 0,55/0,40, Kalman, EMA, dan LK dijelaskan sebagai opsi, bukan langkah simultan. |
| Kedalaman | Profil `SM_T295_D20` dibatasi pada 1280×800; origin/skin 56 px; bottom 416 px; 20 mm; skala 0,055556 mm/px. |
| Jarum | Status tahap lanjut; tidak ada klaim output tip, shaft, kedalaman, atau sudut telah aktif. |
| Visualisasi | Interpolasi 75 ms dan `Choreographer` dijelaskan terpisah dari inferensi; 60 Hz tidak diperlakukan sebagai FPS model. |

## Gate 7.3 — Konsistensi akademik: PASS

BAB 3 menjelaskan tujuan desain, masukan, proses, keluaran, hubungan antarmodul, serta batas implementasi tanpa memindahkan hasil eksperimen ke BAB 3. Narasi mempertahankan pemisahan antara estimasi kedalaman berbasis profil dan akurasi terhadap acuan fisik. Tidak ditambahkan referensi baru atau klaim klinis.

## Gate 7.4 — Integritas dokumen: PASS

- Microsoft Word membuka dan mengekspor dokumen final menjadi PDF 42 halaman.
- Render memuat 14 gambar inline pada laporan, termasuk delapan gambar BAB 3; Gambar 3.1 tampil pada lebar area tulis dan legendanya terlihat.
- Sembilan persamaan BAB 3 dibuat sebagai objek OMML Word dan tampak pada hasil render.
- Seluruh 42 halaman diperiksa dalam lembar kontak render; halaman BAB 3 diperiksa kembali pada resolusi halaman untuk gambar, tabel, persamaan, caption, pemenggalan, dan transisi ke BAB 4.
- Tidak ditemukan teks terpotong, gambar di luar margin, penanda SVG sisa, atau caption Gambar 3.1–3.8 yang hilang pada render akhir.
- Pemeriksaan teks di luar BAB 3 menunjukkan paragraf sebelum BAB 3 dan mulai BAB 4 hingga akhir identik dengan dokumen sumber. Isi tabel di luar BAB 3 juga tetap identik; tabel BAB 3 lama diganti oleh Tabel 3.1–3.3 sesuai struktur baru.

## Gate 7.5 — Integritas workspace: PASS UNTUK AKSI REVISI INI

Pekerjaan ini hanya menulis artefak di `reports/bab3_diagram_revision/` dan tidak melakukan operasi tulis pada source code, model, dataset, konfigurasi produksi, hasil eksperimen, diagram sumber, atau dokumen Word sumber. Status Git yang telah ada memuat perubahan aplikasi dan artefak lain di luar folder keluaran; perubahan tersebut tidak disentuh atau diatribusikan kepada revisi ini. Dokumen sumber juga dibiarkan pada lokasinya semula, sedangkan hasil dibuat sebagai salinan baru.

## Artefak final

| Artefak | Fungsi |
|---|---|
| `01_DIAGRAM_SOURCE_AUDIT.md` | Audit keterlacakan blok diagram, sumber, parameter, dan status. |
| `02_DIAGRAM_DISCREPANCY_REPORT.md` | Konflik diagram–implementasi dan usulan koreksi tanpa mengubah gambar. |
| `03_CONTENT_RESTRUCTURING_MATRIX.md` | Pemetaan isi BAB 3 lama ke struktur baru. |
| `04_BAB_3_DESAIN_SISTEM_REVISI.md` | Naskah BAB 3 terstruktur. |
| `Panduan_Progres_PA_SarjanaTerapan_A4_revisi_desain_sistem.docx` | Deliverable Word utama. |
