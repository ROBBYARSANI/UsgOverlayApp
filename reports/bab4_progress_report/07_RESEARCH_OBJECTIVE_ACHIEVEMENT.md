# Status Ketercapaian Tujuan Penelitian

| No. | Tujuan pada BAB 1 | Bukti pendukung | Status | Keterbatasan |
|---|---|---|---|---|
| 1 | Mereduksi speckle dan meningkatkan kontras dengan RML-BF/CLAHE | Tidak ada eksperimen/jalur aktif yang terverifikasi | Belum tercapai dalam bukti yang tersedia | Tidak ada perbandingan kualitas citra. |
| 2 | Mendeteksi vena dengan segmentasi YOLOv8n-seg | Model aktif, replay bersih 199 frame, deployment Android | Tercapai dalam ruang lingkup pengujian replay | Bukan evaluasi dataset independen atau validasi klinis. |
| 3 | Mendeteksi koordinat ujung jarum real-time | Tidak ada model/jalur inferensi jarum aktif | Belum tercapai | Data pendahuluan air bukan evaluasi tip jarum terhadap vena. |
| 4 | Menghitung kedalaman lumen dan sudut inklinasi jarum | Geometri mask dan profil kedalaman vena tersedia | Tercapai sebagian | Kedalaman belum tervalidasi fisik; sudut/jarum belum diimplementasikan. |

## Status progres keseluruhan

Subsistem vena telah menunjukkan integrasi on-device, replay bersih, stabilisasi temporal konservatif, dan estimasi kedalaman berbasis profil. Status penelitian keseluruhan adalah **progres parsial**: tujuan segmentasi vena teruji pada ruang lingkup terbatas, sedangkan enhancement aktif, jarum, sudut, validasi fisik, dan validasi klinis tetap menjadi pekerjaan lanjutan.
