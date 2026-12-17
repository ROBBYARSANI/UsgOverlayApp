# Audit dan Pemetaan Sitasi

## Keputusan penomoran

BAB 1 hingga subbab 2.2 berada di luar ruang revisi. Agar tidak mengubah bagian terkunci secara diam-diam, sitasi baru dimulai dari **[26]**. Subbab 2.3 yang direvisi hanya memakai [26]-[44]; tidak ada placeholder sitasi.

## Pemetaan sitasi baru

| Sitasi | Dipakai pada | Fungsi |
|---:|---|---|
| [26]-[28] | 2.3.1 | Dasar bukti klinis DVA/USG. |
| [29]-[31] | 2.3.2 | Speckle dan enhancement sebagai pembanding, bukan proses aktif. |
| [32]-[37] | 2.3.3 dan 2.3.6 | Segmentasi, instance segmentation, mask, dan geometri. |
| [38]-[39] | 2.3.5 | Kebutuhan konsistensi temporal serta risiko akumulasi galat tracking. |
| [40]-[42] | 2.3.7 dan 2.3.8 | Rancangan jarum dan batas keselamatan visualisasi. |
| [43]-[44] | 2.3.4, 3.2.5 | Detail teknis TensorFlow Lite dan kuantisasi/ekspor. |

## Temuan pada sitasi naskah lama

| Temuan | Dampak | Tindakan pada artefak revisi |
|---|---|---|
| `BAB_2_REVISI_FINAL.md` memuat placeholder `[CARI REFERENSI VALID]`. | Tidak layak untuk naskah final. | Diganti dengan sumber [26]-[44] yang tercantum lengkap. |
| Nomor [1]-[25] muncul pada BAB 1-2.2 dan versi 2.3 lama, tetapi daftar pustaka lengkap yang dapat diekstrak dari Markdown tidak tersedia. | Tidak aman untuk mengubah atau memetakan ulang secara definitif. | Dipertahankan di luar artefak baru; perlu dicocokkan terhadap daftar pustaka dokumen sumber. |
| Audit lokal lama melaporkan pergeseran nomor untuk Egan, Poulsen, CLAHE, dan referensi B-mode/speckle. | Risiko satu nomor merujuk ke karya berbeda. | Naskah 2.3 baru tidak memakai nomor lama tersebut. |
| Referensi model README lama mendeskripsikan `vena_v1.tflite` 640 x 640. | Tidak sesuai dengan model aktif. | Tidak digunakan sebagai sumber klaim teknis. |

## Tindakan yang masih diperlukan sebelum penggabungan ke dokumen induk

1. Ekstrak daftar pustaka asli dari dokumen laporan sumber dan cocokkan setiap [1]-[25] dengan metadata bibliografisnya.
2. Bila ada nomor lama yang tidak dapat diidentifikasi pasti, pertahankan teks lama sampai pembimbing menyetujui penomoran ulang menyeluruh.
3. Tambahkan [26]-[44] pada daftar pustaka induk setelah [25], lalu periksa ulang bahwa tidak ada nomor ganda.
4. Periksa caption Tabel 2.3 dan nomor gambar/tabel BAB 3 setelah diimpor ke Word, karena nomor akhir mengikuti dokumen induk.
