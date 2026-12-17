# Bukti yang Masih Kurang dan Keterbatasan

| Area | Bukti yang belum tersedia | Dampak pada klaim | Bukti lanjutan yang diperlukan |
|---|---|---|---|
| Dataset/pelatihan vena | Dataset, anotasi mask, split, log training | Tidak dapat melaporkan mAP, Dice, IoU mask, atau generalisasi | Dataset berizin, split per subjek, anotasi, dan artefak pelatihan. |
| RML-BF/CLAHE | Implementasi aktif dan percobaan pembanding | Tidak dapat menyatakan enhancement meningkatkan citra atau segmentasi | Pipeline/hasil eksperimen terkontrol. |
| Live acquisition | Bukti input bebas overlay pada MediaProjection live | Replay tidak dapat digeneralisasi ke layar live | Sumber pre-composition atau protokol isolasi layar tervalidasi. |
| Temporal visual | Rekaman layar/video sumber yang dapat direview | Tidak dapat menghitung false blink, ghost, atau true reacquisition klinis | Video sinkron dan adjudikasi buta untuk 113 event. |
| Memori/termal | Checkpoint memori dan trace frekuensi | Tidak dapat menyimpulkan stabilitas jangka panjang penuh | Telemetry memori, suhu, frekuensi, dan protokol durasi. |
| Kedalaman fisik | Phantom/acuan independen; CSV berisi nol baris | Tidak dapat menghitung MAE/RMSE/bias/repeatability | Pengukuran berulang dengan titik referensi yang sama. |
| Jarum | Data/anotasi tip-shaft dan model aktif | Tidak dapat mengklaim deteksi, tracking, kedalaman, atau sudut jarum | Data jaringan/vena, label, model, dan evaluasi terpisah. |
| Klinis | Protokol dan evaluasi klinis | Tidak dapat mengklaim manfaat klinis/akurasi pengambilan darah | Persetujuan/protokol dan studi yang sesuai. |
