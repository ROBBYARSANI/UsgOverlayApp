# Matriks Restrukturisasi Isi BAB 3

| Materi BAB 3 sebelumnya | Keputusan | Lokasi baru | Dasar |
|---|---|---|---|
| Pengantar masalah dan solusi visual vena | Dipertahankan, diringkas | Pembuka BAB 3 dan 3.1 | Tetap konsisten dengan BAB 1–2 tanpa mengulang teori. |
| Arsitektur keseluruhan | Direstrukturisasi | Pengantar 3.2 dan 3.2.1 | Gambar 3.1 menjadi diagram utama; arsitektur rinci menjadi gambar pendukung. |
| Akuisisi USG dan dataset | Dipertahankan dengan batas evidensi | 3.2.1 dan 3.2.5 | Jalur live/replay relevan; data jarum tidak boleh diklaim tersedia/representatif. |
| ROI, letterbox, NCHW dan normalisasi | Dipertahankan/diperjelas | 3.2.2 | Parameter aktif dipusatkan dalam satu alur pra-pemrosesan. |
| Model YOLO, TFLite dan FP32 | Digabungkan | 3.2.3 | Menghubungkan model aktif dengan kontrak tensor dan pembatasan perangkat. |
| NMS dan decoding mask | Dipertahankan/dikelompokkan | 3.2.3 | Menyatu dengan keluaran instance-segmentation. |
| Anti-Blink FSM, hysteresis dan tracker | Direstrukturisasi dengan status | 3.2.4 | Memisahkan FSM produksi dari EMA/Kalman/LK alternatif. |
| Geometri mask dan kedalaman | Dipertahankan/dibatasi | 3.2.6 | Memisahkan konversi piksel–mm dari akurasi fisik. |
| Deteksi jarum dan sudut | Dipisah sebagai rancangan | 3.2.5 dan 3.2.6C | Diagram menandainya putus-putus; tidak ada klaim implementasi. |
| Overlay dan antarmuka | Dipertahankan/diperjelas | 3.2.7 | Memisahkan interpolasi tampilan dari pembaruan inferensi. |
| Rancangan pengujian | Direstrukturisasi menurut modul | 3.2.8 | Hasil tetap menjadi ruang BAB 4. |
| Tahapan pengembangan | Direstrukturisasi menurut status | 3.2.9 | Menautkan progres vena, validasi, jarum dan integrasi. |

## Materi yang dihapus dari narasi aktif

- Pernyataan yang menyiratkan RML-BF atau CLAHE sebagai jalur produksi.
- Penyamaan 60 Hz dengan FPS inferensi.
- Penyamaan Anti-Blink FSM dengan prediksi gerak atau Kalman.
- Klaim normalisasi benar-benar Zero-GC tanpa profiling.
- Klaim bahwa kedalaman/sudut jarum, akurasi kedalaman fisik, atau validasi klinis telah selesai.

## Urutan final

1. 3.1 Desain Sistem dan Deskripsi Solusi
2. 3.2 Perancangan Sistem
3. 3.2.1 Perancangan Perangkat Keras dan Akuisisi Citra
4. 3.2.2 Perancangan Pra-pemrosesan Citra
5. 3.2.3 Perancangan Deteksi dan Segmentasi Vena
6. 3.2.4 Perancangan Stabilisasi Temporal Vena
7. 3.2.5 Perancangan Deteksi dan Pelacakan Jarum
8. 3.2.6 Perancangan Kalibrasi Kedalaman dan Kalkulasi Geometris
9. 3.2.7 Perancangan Output dan Visualisasi Sistem
10. 3.2.8 Rancangan Pengujian dan Validasi Sistem
11. 3.2.9 Tahapan Implementasi dan Pengembangan Sistem
