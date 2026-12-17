# Audit Keselarasan Penelitian BAB 4

## Ruang lingkup

Dokumen acuan `Progres_PA.docx` menjelaskan tujuan akhir yang lebih luas daripada progres enam bulan pertama. BAB 4 karena itu menilai subsistem vena yang sudah memiliki bukti, sekaligus menyatakan batas untuk peningkatan citra, deteksi jarum, sudut penusukan, validasi kedalaman fisik, dan validasi klinis.

| Permasalahan BAB 1 | Tujuan penelitian | Dasar BAB 2 | Rancangan BAB 3 | Bukti BAB 4 | Status |
|---|---|---|---|---|---|
| Batas lumen vena sulit terlihat dan berubah antarframe | Segmentasi vena otomatis dengan YOLOv8n-seg | Segmentasi instance dan mask lumen | ROI, YOLOv8n-seg, NMS, mask decoding | Replay bersih 199 frame berlabel referensi internal; perbandingan dua FP32 | Tercapai dalam ruang lingkup replay referensi |
| Penanda berkedip atau tertinggal ketika hasil sementara hilang | Stabilitas visual antarframe | Stabilisasi temporal | FSM SEARCH/LOCKED/COAST/LOST dan interpolasi tampilan | Telemetri 1.700 inferensi, state, mask/depth synchronization | Tercapai sebagian; validitas visual target belum direview independen |
| Koordinat piksel belum bermakna sebagai kedalaman | Kedalaman vena dalam milimeter | Geometri mask dan kalibrasi | Dinding anterior, pusat, posterior; profil SM_T295_D20 | Konsistensi profil 1280×800 dan penanganan invalid | Tercapai sebagian; akurasi fisik belum diuji |
| Ujung dan sudut jarum perlu diketahui terhadap lumen | Deteksi tip jarum dan sudut inklinasi | Deteksi/tracking objek dan geometri | Blok jarum putus-putus sebagai tahap lanjut | Hanya citra pendahuluan jarum dalam air disebut pada BAB 1 | Belum tercapai |
| Speckle dan kontras rendah | RML-BF dan CLAHE | Peningkatan citra | Tidak ada dalam jalur produksi BAB 3 | Tidak ada artefak eksperimen implementasi yang dapat diverifikasi | Belum dapat dievaluasi |

## Prinsip penulisan BAB 4

1. Hasil replay hanya ditafsirkan pada sumber dan konfigurasi yang tercatat.
2. Telemetri state membuktikan konsistensi software; telemetry sendiri bukan klasifikasi klinis atau kebenaran target pada citra.
3. Konversi piksel ke milimeter dinyatakan sebagai estimasi berbasis profil, bukan akurasi fisik.
4. Tujuan yang belum selesai tetap dinilai dengan status objektif, bukan disesuaikan agar sesuai dengan hasil yang ada.
