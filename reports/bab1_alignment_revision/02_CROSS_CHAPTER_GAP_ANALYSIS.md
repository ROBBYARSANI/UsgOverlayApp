# 02. Analisis Kesenjangan Lintas BAB


**Tanggal audit:** 10 Desember 2026  
**Dokumen sumber yang tidak diubah:** `Progres_PA.docx`  
**SHA-256 sumber sebelum revisi:** `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`  
**Dokumen keluaran:** `Progres_PA_Revisi_BAB_1.docx`  
**SHA-256 keluaran:** `C752BB1C99D52167CF326F9068A087FE11D98F3DA8A33F1A2EE0B8F8AB7BEA6D`


## Ringkasan

BAB 2 dan BAB 3 telah membedakan teori/desain dari pipeline aktif. BAB 4 juga membatasi hasil pada subsistem vena dan replay. Risiko inkonsistensi utama berada pada BAB 1 apabila tujuan akhir jarum dihapus atau, sebaliknya, ditulis seolah-olah sudah tercapai. Revisi BAB 1 mengunci dua lapisan: sasaran akhir riset tetap meliputi jarum, sedangkan capaian periode ini hanya dinyatakan untuk subsistem vena.

| Isu lintas BAB | Bukti BAB 2-4 dan kode | Risiko pada BAB 1 lama | Perbaikan BAB 1 |
|---|---|---|---|
| Identitas riset | BAB 2 membahas jarum; BAB 3 mendesain modul jarum sebagai tahap lanjut; BAB 4 menyatakan belum ada bukti deteksi jarum | Tujuan bisa terbaca sebagai hasil jadi, atau jarum hilang dari identitas penelitian | Sasaran akhir jarum dipertahankan dan statusnya diberi label tahap lanjut. |
| Pra-pemrosesan | Pipeline aktif hanya sumber frame, ROI, letterbox, normalisasi | RML-BF/CLAHE dapat terbaca aktif | Batasan dan tujuan menyatakan keduanya tidak aktif dan memerlukan bukti jika diusulkan lagi. |
| Model | Aset aktif FP32 `YoloV8_320.tflite`; kode mendekode mask instance | Nama arsitektur dapat bercampur dengan model lama/alternatif | BAB 1 menyebut model YOLOv8-Seg/TFLite secara konservatif; metadata pelatihan tidak diasumsikan. |
| Temporal | Default adalah anti-blink FSM minimal; EMA/Kalman/LK alternatif | Istilah tracking dapat disamakan dengan prediksi gerak | BAB 1 memakai istilah kontinuitas/stabilisasi tampilan vena dan tidak mengklaim tracking prediktif. |
| Kedalaman | Profil kalibrasi menghasilkan konversi geometris, belum ada acuan fisik | Estimasi mm bisa dibaca sebagai akurasi terukur | Tujuan/manfaat menyebut kebutuhan validasi independen. |
| Sumber data | Replay bersih didukung; jalur live mengandung risiko self-overlay | Metrik replay dapat dipahami sebagai validasi live | Batasan dan sistematika membedakan replay, live, serta klinis. |
| Manfaat | Tidak ada hasil klinis atau kendali robotik | Klaim aman, akurat, atau mengurangi komplikasi terlalu kuat | Manfaat diubah menjadi arah/potensi setelah validasi, bukan hasil. |

## Keselarasan desain visual

Diagram desain sistem dan BAB 3 memuat jalur aktif vena serta rancangan modul jarum tahap lanjut. Audit ini mengikuti pemisahan tersebut. Tidak ada perubahan diagram karena pekerjaan ini dibatasi pada BAB 1; BAB 1 kini menjelaskan relasi yang sama agar pembaca tidak menafsirkan blok jarum sebagai fitur aplikasi yang sudah aktif.

## Putusan

Secara naratif, BAB 1 hasil revisi konsisten dengan BAB 2-4 jika pembaca menerima status **implementasi vena sebagian telah dibuktikan pada replay; jarum dan validasi lanjut masih tertunda**. Kesenjangan bukti tetap ada dan tidak disembunyikan.
