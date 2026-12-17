# 04. Naskah BAB 1 yang Direvisi

Dokumen Word `Progres_PA_Revisi_BAB_1.docx` adalah artefak format-preserving yang menjadi sumber naskah resmi. Ringkasan struktur revisi berikut disediakan untuk memudahkan peninjauan teks.

## Pokok Latar Belakang

Penelitian mempertahankan tujuan akhir sistem panduan visual venipuncture yang mengintegrasikan informasi vena dan jarum. Progres aplikasi Android pada periode ini dibatasi pada subsistem vena: mask lumen, kontinuitas tampilan temporal, dan estimasi kedalaman anterior/pusat/posterior berdasarkan profil kalibrasi. Deteksi/pelacakan ujung dan batang jarum, kedalaman jarum, serta sudut proyeksi dua dimensi tetap direncanakan dan belum dinyatakan sebagai fungsi aktif atau hasil teruji.

## Rumusan Masalah

1. Menyiapkan frame USG Android melalui sumber frame, ROI, letterbox, dan normalisasi untuk segmentasi vena.
2. Menyegmentasi lumen vena dan menjaga kontinuitas tampilan antarframe.
3. Mengestimasi kedalaman anterior, pusat, dan posterior dari mask serta profil kalibrasi.
4. Merancang tahap lanjut untuk deteksi/pelacakan tip-shaft jarum, kedalaman, dan sudut proyeksi dua dimensi.

## Batasan Tegas

Pipeline aktif tidak menggunakan RML-BF atau CLAHE. Aset aktif adalah model segmentasi instance YOLOv8-Seg pada `YoloV8_320.tflite`. Sistem bersifat bantuan visual nonrobotik; hasil replay bukan validasi live atau klinis. Keluaran jarum dan sudut belum diimplementasikan/diuji.

## Tujuan dan Manfaat

Empat tujuan khusus telah disusun sepadan dengan empat rumusan masalah. Manfaat dirumuskan sebagai bantuan visual dan bahan pembelajaran dengan pembatasan yang tegas: tidak menggantikan penilaian operator, tidak membuktikan peningkatan keberhasilan penusukan, dan tidak menyatakan manfaat klinis tanpa evaluasi terpisah.

## Catatan

Untuk menjaga heading, penomoran, tata letak, dan format asli, versi lengkap hasil revisi berada pada berkas Word, bukan pada representasi Markdown ini.
