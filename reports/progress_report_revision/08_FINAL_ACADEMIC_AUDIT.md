# Audit Akademik Independen Akhir

## Verdict: PARTIAL - substansi revisi tersedia, tetapi penerimaan penuh menunggu bukti dan integrasi dokumen induk

### Pemeriksaan kriteria

| Kriteria | Hasil | Dasar |
|---|---|---|
| Audit source code | PASS | Jalur `FrameSource` sampai `OverlayView` dan kelas kalibrasi diperiksa. |
| Audit dokumen tersedia | PARTIAL | Markdown BAB 2/3 dan audit lokal diperiksa; dokumen Word sumber tidak tersedia. |
| Penelitian literatur | PASS | 19 rujukan [26]-[44] tervalidasi melalui PubMed/penyedia resmi. |
| Revisi subbab 2.3 | PASS | Sintesis, tabel perbandingan, research gap, dan batas klaim tersedia. |
| BAB 3 | PASS | Struktur 3.1 dan 3.2.1-3.2.12 tersedia serta berlandaskan kode aktif. |
| Diagram | PASS | Delapan diagram editable Mermaid dan SVG disimpan. |
| Pemisahan vena/jarum | PASS | Modul jarum ditulis sebagai rencana. |
| Tidak ada klaim eksperimen fiktif | PASS | Status telemetri, kedalaman fisik, dan klinis dibatasi. |
| Referensi fiktif/placeholder dalam naskah baru | PASS | Tidak ditemukan placeholder pada file naskah baru. |
| Konsistensi nomor sitasi induk | PARTIAL | [26]-[44] aman sebagai tambahan; [1]-[25] perlu dicocokkan dengan daftar pustaka sumber. |
| Integrasi Word | NOT RUN | Dokumen Word sumber tidak ditemukan; tidak ada DOCX yang dibuat. |

## Matriks keterlacakan akademis

| Permasalahan BAB 1 | Tujuan penelitian | Landasan teori BAB 2 | Desain solusi BAB 3 | Status implementasi |
|---|---|---|---|---|
| Vena sulit divisualisasikan pada DVA | Menyediakan bantuan visual pembuluh | DVA, USG B-mode, segmentasi | FrameSource, ROI, YOLOv8-seg, overlay | IMPLEMENTED |
| Batas lumen dan speckle membuat pembacaan sulit | Memperoleh area lumen | Speckle, CNN, instance segmentation | Mask prototype, crop decode, kontur | IMPLEMENTED |
| Overlay dapat berkedip pada miss temporer | Menjaga tampilan yang tidak mengganggu | Konsistensi temporal | SEARCH-LOCKED-COAST-LOST, interpolasi visual | IMPLEMENTED; event validity PARTIAL |
| Kedalaman sulit ditaksir dari piksel | Menyediakan estimasi geometri vena | Geometri/kalibrasi | Mask geometry dan profil SM_T295_D20 | IMPLEMENTED; physical accuracy UNVERIFIED |
| Posisi tip dan sudut belum tersedia | Integrasi akhir panduan jarum | Needle localization/tracking | Dataset tip/shaft, detector, evaluasi sudut 2D | PLANNED |

## Ketidaksesuaian yang harus tetap terlihat

- Jalur produksi anti-blink tidak memakai confidence hysteresis 0,55/0,40; dokumen lama yang mengatakan sebaliknya perlu direvisi.
- Model aktif adalah FP32 `YoloV8_320.tflite`; aset model lain bukan bukti pemakaian produksi.
- RML-BF dan CLAHE tidak ditemukan pada pipeline aktif.
- Profil kedalaman bukan validasi fisik. CSV eksperimen fisik belum berisi acuan independen.
- Rekaman temporal panjang tidak memverifikasi semua event sebagai blink/ghost karena review pakar belum ada.
- Tidak ada modul jarum, sudut, atau validasi klinis yang dapat diklaim selesai.

## Rekomendasi penerimaan berikutnya

1. Lakukan review pakar pada klip event raw-USG agar status COAST->LOST dan LOST->LOCKED tidak ambigu.
2. Jalankan protokol phantom dengan acuan fisik mandiri untuk MAE, RMSE, bias, dan repeatability kedalaman.
3. Audit manifest dataset dan konfigurasi pelatihan bila metrik model akan dilaporkan pada laporan akhir.
4. Setelah dokumen sumber Word tersedia, impor hanya subbab 2.3 dan BAB 3, pertahankan BAB 1-2.2, kemudian render setiap halaman untuk pemeriksaan format.
