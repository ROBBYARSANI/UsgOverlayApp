# Rekomendasi Revisi BAB 1 sampai 2.2

Tidak ada perubahan yang dilakukan pada BAB 1 sampai subbab 2.2. Rekomendasi berikut disusun agar perubahan lanjutan dapat dilakukan secara sadar dan dengan persetujuan pembimbing.

1. **Selaraskan ruang lingkup penelitian.** BAB 1 perlu menyatakan secara eksplisit bahwa progres aplikasi saat ini berfokus pada segmentasi lumen vena, estimasi kedalaman berbasis profil, dan visualisasi. Hindari kata kerja yang menyatakan deteksi tip jarum, tracking jarum, sudut, atau keberhasilan klinis sebagai fungsi yang sudah diselesaikan.
2. **Koreksi status enhancement.** Jika RML-BF atau CLAHE dibahas pada 2.2, tempatkan sebagai teori/alternatif. Keduanya tidak ditemukan pada jalur aktif `YoloDetector`.
3. **Koreksi model produksi.** Ganti pemilihan ResUNet/U-Net sebagai model produksi menjadi YOLOv8-seg FP32 TFLite jika isi 2.2 masih berlawanan. U-Net/ResUNet tetap dapat dipertahankan sebagai pembanding teori/eksperimen.
4. **Perbaiki deskripsi temporal.** Anti-Blink production adalah state machine penahan visibilitas, bukan Kalman/EMA atau confidence hysteresis. Ambang 0,55/0,40 tidak boleh dipindahkan ke jalur `MINIMAL_ANTIBLINK`.
5. **Perjelas kalibrasi.** Nyatakan bahwa `SM_T295_D20` menghasilkan estimasi berbasis profil dan resolusi, sementara akurasi fisik independen belum tervalidasi. Jangan gunakan istilah “akurasi kedalaman” sebelum MAE/RMSE terhadap phantom/acuan tersedia.
6. **Perbaiki klaim evaluasi.** Telemetri long-run mendukung state/mask/depth yang tercatat, tetapi bukan penilaian target klinis. Klasifikasi blink/ghost tetap ambigu tanpa review klip USG sumber.
7. **Perbaiki referensi dan placeholder.** Hapus semua `[CARI REFERENSI VALID]`. Gunakan [26]-[44] dari daftar pustaka baru dan audit kembali [1]-[25] terhadap dokumen sumber.
8. **Hapus konflik README lama.** Jangan menggunakan `README_model.md` sebagai bukti model karena mendeskripsikan model lama `vena_v1.tflite` 640 x 640; model aktif berkontrak 320 x 320 NCHW.

Rekomendasi ini tidak mengubah naskah terkunci dan tidak meminta perubahan kode aplikasi.
