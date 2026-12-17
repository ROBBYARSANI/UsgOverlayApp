# 08. Audit Keselarasan Akhir BAB 1


**Tanggal audit:** 10 Desember 2026  
**Dokumen sumber yang tidak diubah:** `Progres_PA.docx`  
**SHA-256 sumber sebelum revisi:** `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`  
**Dokumen keluaran:** `Progres_PA_Revisi_BAB_1.docx`  
**SHA-256 keluaran:** `C752BB1C99D52167CF326F9068A087FE11D98F3DA8A33F1A2EE0B8F8AB7BEA6D`


## Verdict: PARTIAL - secara akademik selaras dengan bukti yang tersedia

BAB 1 hasil revisi telah selaras dengan kode dan artefak eksperimen dalam batas berikut:

| Pemeriksaan | Hasil |
|---|---|
| Platform dan sumber data | Android/Java dengan frame source live dan replay; tidak menyebut platform Python desktop. |
| Model aktif | Aset FP32 `YoloV8_320.tflite` dan segmentasi instance dibatasi sebagai subsistem vena aktif. |
| Pra-pemrosesan | ROI, letterbox, dan normalisasi dinyatakan aktif; RML-BF/CLAHE dinyatakan tidak aktif. |
| Temporal | Stabilisasi tampilan vena tidak disamakan dengan pelacakan prediktif jarum. |
| Kedalaman | Dinyatakan estimasi berbasis profil, bukan akurasi fisik terverifikasi. |
| Jarum | Tetap sebagai sasaran akhir/lanjutan dan tidak dinyatakan telah aktif. |
| Klaim klinis | Tidak ada klaim peningkatan keberhasilan, keselamatan, atau penggantian keputusan operator. |
| Konsistensi tujuan | Empat rumusan masalah dipasangkan dengan empat tujuan khusus. |
| Referensi | Tidak ada sitasi/referensi baru atau penghapusan referensi valid. |

## Validasi berkas

- Salinan revisi berhasil dibuka, disimpan, dan dibaca kembali menggunakan Microsoft Word.
- Heading dan struktur seluruh dokumen dipertahankan; perubahan hanya dilakukan pada paragraf BAB 1.
- SHA-256 dokumen sumber setelah proses sama dengan SHA-256 sebelum penyalinan: `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`.
- Tidak ada perubahan pada `app/`, aset model, atau data eksperimen oleh pekerjaan revisi ini.

## Keterbatasan verifikasi visual

Pemeriksaan struktur dan teks Word berhasil; dokumen terbuka kembali sebagai dokumen 52 halaman dengan 1.205 paragraf dan 34 tabel. Render halaman penuh tidak dapat dijalankan pada host ini: skrip renderer berhenti karena dependensi `pdf2image` tidak tersedia, sedangkan LibreOffice/`soffice` tidak tersedia dan ekspor PDF Microsoft Word pada lingkungan ini sebelumnya tidak menghasilkan artefak yang dapat diverifikasi. Karena itu, pemeriksaan visual per halaman perlu dilakukan sekali lagi di Microsoft Word lokal sebelum penyerahan final, khususnya pada pemenggalan halaman dan tampilan daftar bernomor BAB 1.

## Rekomendasi sebelum presentasi

1. Setujui status metode RML-BF/CLAHE dan target penyelesaian modul jarum bersama pembimbing.
2. Validasi jalur live terhadap umpan balik overlay dan pisahkan hasilnya dari replay.
3. Lakukan uji phantom/kaliper sebelum mengklaim akurasi kedalaman fisik.
4. Bangun dataset/anotasi tip-shaft jarum dan evaluasi modul jarum sebelum mempresentasikan sudut atau kedalaman jarum sebagai keluaran sistem.
