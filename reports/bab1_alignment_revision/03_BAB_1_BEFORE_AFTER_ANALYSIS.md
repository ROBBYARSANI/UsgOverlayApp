# 03. Analisis Sebelum-Sesudah BAB 1


**Tanggal audit:** 10 Desember 2026  
**Dokumen sumber yang tidak diubah:** `Progres_PA.docx`  
**SHA-256 sumber sebelum revisi:** `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`  
**Dokumen keluaran:** `Progres_PA_Revisi_BAB_1.docx`  
**SHA-256 keluaran:** `C752BB1C99D52167CF326F9068A087FE11D98F3DA8A33F1A2EE0B8F8AB7BEA6D`


| Subbab | Ringkasan sebelum revisi | Risiko akademik | Ringkasan sesudah revisi |
|---|---|---|---|
| Latar belakang | Menyebut target vena dan jarum, tetapi uraian capaian periode belum konsisten membatasi status jarum dan akurasi kedalaman | Pembaca dapat menafsirkan modul jarum/akurasi fisik sebagai implementasi | Sasaran akhir integratif dipertahankan; capaian saat ini dipisahkan menjadi mask vena, kontinuitas tampilan, dan kedalaman berbasis profil. |
| Permasalahan | Mencampur speckle, segmentasi, kedalaman, dan jarum tanpa mengunci status pipeline | RML-BF/CLAHE dan jarum dapat terbaca aktif | Pipeline aktif dan keterbatasan jarum dinyatakan eksplisit. |
| Rumusan masalah | Empat pertanyaan belum memetakan status riset secara tegas | Sulit menelusuri tujuan terhadap hasil | Empat pertanyaan bernomor menjadi input, vena-temporal, kedalaman profil, dan jarum tahap lanjut. |
| Batasan masalah | Menyebut YOLOv8n-seg dan lingkup jarum tanpa membedakan active versus planned | Rentan klaim berlebih tentang model/jarum | Aset TFLite dan mask vena dibatasi sebagai aktif; jarum, live, dan klinis diberi batas eksplisit. |
| Tujuan | Memuat rekomendasi titik optimal/sudut terbaik dan klasifikasi vena-arteri yang tidak dibuktikan kode | Klaim tidak sinkron dengan implementasi | Tujuan umum dan empat tujuan khusus memiliki status implementasi yang dapat ditelusuri; keluaran jarum tetap tujuan tahap lanjut. |
| Manfaat | Berpotensi dibaca sebagai rekomendasi klinis aktif | Overclaim manfaat klinis | Diubah menjadi bantuan visual dan potensi pascavalidasi; tidak menggantikan operator. |
| Sistematika | Umum dan belum menandai batas bukti | Hubungan BAB 3-4 kurang jelas | Menyatakan BAB 3 membedakan aktif/rancangan dan BAB 4 hanya melaporkan bukti yang tersedia. |

## Perubahan substantif utama

1. Menghapus klaim fungsi yang tidak dapat diverifikasi: klasifikasi arteri, rekomendasi titik optimal, sudut terbaik, dan kedalaman jarum sebagai keluaran aktif.
2. Menjaga identitas penelitian: deteksi/pelacakan jarum, kedalaman jarum, dan sudut tetap tercantum sebagai sasaran akhir, bukan dihapus.
3. Menetapkan pasangan satu-lawan-satu antara empat rumusan masalah dan empat tujuan khusus.
4. Memisahkan bukti implementasi, evaluasi replay, validasi fisik, dan validasi klinis.

## Dampak terhadap sitasi

Tidak ada sitasi baru, penghapusan referensi, atau perubahan penomoran daftar pustaka. Sitasi yang tetap relevan pada BAB 1 dipertahankan, khususnya `[1]`, `[3]`, `[4]`, `[5]`, dan `[6]`.
