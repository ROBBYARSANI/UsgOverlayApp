# Laporan Ketidaksesuaian Diagram dan Implementasi

## Keputusan penggunaan diagram

`diagram_desain_sistem_revisi.png` dipertahankan tanpa pengeditan dan dipasang sebagai Gambar 3.1. Diagram merepresentasikan rancangan sistem utama. Narasi BAB 3 memberi batas yang diperlukan agar pembaca tidak menganggap semua blok sebagai jalur produksi yang sama atau bukti validasi klinis.

| ID | Ketidaksesuaian / risiko interpretasi | Fakta yang dipakai dalam naskah | Tindakan dalam revisi | Usulan koreksi masa depan |
|---|---|---|---|---|
| D-01 | Blok temporal bergaris utuh menempatkan `Hysteresis (0.55/0.40) & Mode Kalman` bersama Anti-Blink FSM. | Mode default adalah `MINIMAL_ANTIBLINK`; mode ini memilih confidence tertinggi dan menjalankan FSM. Hysteresis dipakai untuk mode alternatif; Kalman bukan langkah wajib setelah setiap inferensi. | Dijelaskan di 3.2 dan 3.2.4 sebagai mekanisme alternatif, tidak simultan. | Pisahkan jalur “produksi minimal” dan “eksperimen” pada versi diagram berikutnya. |
| D-02 | Label `60 Hz` dapat disalahartikan sebagai laju inferensi. | `OverlayView` memakai callback `Choreographer`; tidak ada pengukuran yang menyatakan model menginferensikan 60 frame/detik. | Dijelaskan sebagai sinkronisasi/render display, terpisah dari source frame rate, fresh update, dan FPS inferensi. | Tambahkan keterangan “display/vsync target, bukan FPS inferensi”. |
| D-03 | Label `Zero-GC` bersifat absolut. | Implementasi memakai buffer/array yang digunakan ulang dan lookup table, namun bukti profiling seluruh GC tidak tersedia. | Diganti dalam narasi menjadi pengurangan alokasi per-inferensi. | Gunakan “buffer reuse” atau sertakan hasil profiling GC bila klaim dipertahankan. |
| D-04 | Legenda garis utuh menyatakan komponen sudah diimplementasi dan tervalidasi. | Validasi yang tersedia terutama replay pada SM-T295; akurasi kedalaman fisik dan evaluasi klinis belum tersedia. | Batas validasi dijelaskan setelah Gambar 3.1 serta pada 3.2.6 dan 3.2.8. | Legenda dapat membedakan “diimplementasikan”, “divalidasi replay”, dan “divalidasi fisik/klinis”. |
| D-05 | Hubungan blok dapat terbaca sebagai urutan panggilan fungsi yang kaku. | Geometri mask dibentuk sebagai bagian proses deteksi; stabilisasi mengatur visibilitas hasil; overlay mengonsumsi snapshot presentasi. | BAB 3 menyebut panah sebagai hubungan fungsional/data, bukan diagram urutan eksekusi. | Tambahkan notasi data-flow versus control-flow jika diagram diperbarui. |
| D-06 | Kalibrasi dapat dibaca sebagai bukti akurasi kedalaman fisik. | Profil `SM_T295_D20` mengonversi koordinat dengan geometri sumber yang cocok; belum ada pembandingan terhadap phantom/kaliper independen. | Persamaan dipertahankan sebagai estimasi berbasis profil dan batas keberlakuan dinyatakan. | Tambahkan protokol phantom/ground-truth dan metrik MAE/RMSE. |
| D-07 | Blok jarum putus-putus dapat tetap dianggap modul sebagian aktif. | Tidak ada jalur aktif untuk deteksi tip, shaft, lintasan, kedalaman, atau sudut jarum. | Seluruh 3.2.5 dan bagian 3.2.6/3.2.7 diberi status rancangan tahap lanjut. | Setelah data/anotasi tersedia, perbarui diagram dan bukti pengujian. |
| D-08 | Pengambilan `MediaProjection` dapat memberi kesan input selalu bebas overlay. | Bukti replay memakai sumber video yang bersih; jalur layar hidup perlu kontrol agar hasil overlay tidak menjadi masukan model. | Dijelaskan sebagai batas jalur live dan alasan `FrameSource`/replay dipisahkan. | Gunakan sumber frame pra-komposisi atau verifikasi isolasi layar secara fisik. |

## Kesimpulan

Tidak ada alasan untuk mengganti diagram yang dipilih. Koreksi yang diperlukan bersifat semantik: penanda implementasi dan validasi sebaiknya lebih granular pada iterasi berikutnya. Sampai ada persetujuan pengguna, diagram asli tetap menjadi artefak utama dan naskah yang membatasi interpretasinya.
