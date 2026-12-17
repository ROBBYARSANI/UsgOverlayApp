# 2.3 PENELITIAN TERKAIT

Penelitian mengenai akses vena berbantuan ultrasonografi berkembang dari pembuktian manfaat klinis USG, pengolahan kualitas citra, segmentasi struktur anatomi, hingga bantuan visual berbasis kecerdasan buatan. Rangkaian kajian tersebut relevan bagi penelitian ini karena aplikasi yang dikembangkan tidak dimaksudkan melakukan penusukan otomatis. Sistem berperan sebagai *visual decision support*: menampilkan kandidat lumen vena, mask instansi, dan estimasi kedalaman berbasis citra pada layar Android. Kajian berikut juga membedakan komponen yang telah ada pada aplikasi dari kebutuhan integrasi deteksi jarum yang masih merupakan tahap pengembangan.

## 2.3.1 Penggunaan Ultrasonografi pada *Difficult Venous Access*

Pada pasien dengan *Difficult Venous Access* (DVA), hasil meta-analisis Egan dkk. menunjukkan bahwa panduan USG meningkatkan peluang kanulasi perifer berhasil dibandingkan teknik standar pada kelompok akses sulit [26]. Analisis yang lebih baru oleh Poulsen dkk. juga menemukan kenaikan peluang keberhasilan percobaan pertama pada populasi DVA [27]. Bukti klinis tersebut menjadikan USG sebagai dasar kuat untuk visualisasi vena yang tidak mudah dinilai melalui inspeksi maupun palpasi.

Namun, USG tidak menghilangkan kebutuhan interpretasi operator. Keberhasilan tetap dipengaruhi pemilihan bidang citra, pengenalan lumen, pengendalian probe, serta visualisasi jarum. Kajian klinis menunjukkan heterogenitas definisi DVA, operator, dan luaran, sehingga manfaat yang dilaporkan tidak boleh dialihkan menjadi klaim keberhasilan klinis untuk aplikasi ini [26], [27]. Posisi penelitian ini adalah memperkaya informasi visual citra B-mode melalui segmentasi dan informasi kedalaman vena; uji keberhasilan prosedur pada pasien tidak dilakukan dalam progres saat ini.

## 2.3.2 Peningkatan Kualitas Citra Ultrasonografi

Speckle bersifat melekat pada pembentukan citra USG dan dapat mengurangi kontras batas struktur. Ueng dkk. memperlihatkan pendekatan *structure-based filtering* untuk meningkatkan citra USG, sedangkan Li dkk. mengusulkan *Rayleigh-maximum-likelihood switching bilateral filter* agar reduksi speckle tetap mempertimbangkan tepi [29], [30]. Literatur tersebut menunjukkan bahwa enhancement dapat membantu keterbacaan, tetapi juga membawa risiko mengubah detail lokal dan biaya komputasi tambahan. Choi dan Jeong menegaskan bahwa metode despeckling perlu diuji dengan mempertimbangkan detail citra, bukan hanya ukuran reduksi noise [31].

Pada repository ini tidak ditemukan pemanggilan RML-BF maupun CLAHE pada pipeline produksi. Pra-pemrosesan yang benar-benar dijalankan adalah pemotongan ROI, *letterbox resizing*, normalisasi intensitas, dan penyusunan tensor. Oleh karena itu, RML-BF dan CLAHE diposisikan sebagai alternatif penelitian terdahulu dan kemungkinan eksperimen masa depan, bukan sebagai tahap aktif aplikasi. Keputusan tersebut penting pada perangkat *edge* karena setiap operasi per piksel dapat menambah latensi pada jalur inferensi.

## 2.3.3 Segmentasi Pembuluh Darah Berbasis *Deep Learning*

U-Net memperkenalkan pola *encoder-decoder* dengan *skip connection* yang efektif untuk segmentasi biomedis pada tingkat piksel [32]. Pada domain USG pembuluh, de Ruijter dkk. menunjukkan bahwa model konvolusional dapat mengekstrak batas lumen-dinding dan mendukung pengukuran geometri pembuluh [33]. Penelitian Blaivas dkk. juga menunjukkan kelayakan deteksi struktur relevan untuk akses perifer menggunakan YOLOv3 pada citra USG lintang, meskipun keluaran studi tersebut berupa bounding box dan bukan mask lumen [34].

Perbedaan keluaran menentukan relevansi metode terhadap kebutuhan sistem. Mask semantik dapat memberikan wilayah lumen, tetapi tidak selalu menyertakan identitas objek dan skor kepercayaan per instansi. Sebaliknya, instance segmentation menyediakan kandidat bbox, skor, dan mask yang dapat dipasangkan dalam satu hasil deteksi. Lu dkk. menunjukkan bahwa paradigma instance segmentation satu tahap berbasis YOLO dapat diterapkan pada citra USG untuk lokalisasi sekaligus segmentasi struktur anatomi [35]. Hal ini tidak membuktikan bahwa satu keluarga model selalu lebih akurat dibandingkan U-Net, karena organ, data, dan protokol evaluasinya berbeda. Akan tetapi, keluaran gabungan tersebut sesuai dengan kebutuhan teknis aplikasi ini: menyaring kandidat, menggambar overlay, serta mengekstrak geometri dari mask.

Model aktif penelitian ini adalah YOLOv8n-seg yang diekspor sebagai TensorFlow Lite FP32. Pemilihannya dipertanggungjawabkan oleh bukti implementasi lokal: input 320 x 320, bbox, confidence, 32 koefisien mask, dan 32 peta prototipe mask tersedia dalam satu pemanggilan interpreter. Mask hasil rekonstruksi kemudian digunakan sebagai dasar geometri, bukan sekadar bbox. Klaim ini adalah alasan desain dan fakta implementasi, bukan klaim keunggulan empiris universal atas U-Net atau arsitektur lain.

## 2.3.4 Implementasi *Deep Learning* pada Perangkat Mobile

Inferensi *on-device* memungkinkan citra diproses secara lokal tanpa menyatakan bahwa perangkat telah memiliki akselerator khusus. Pedoman TensorFlow Lite menyatakan bahwa jumlah thread dapat mempercepat beberapa operator, tetapi juga meningkatkan penggunaan sumber daya dan variasi performa pada perangkat mobile [43]. Dokumentasi ekspor Ultralytics menyebut kuantisasi INT8 memerlukan data kalibrasi yang sesuai [44]. Kedua sumber tersebut menggarisbawahi perlunya mengukur model pada perangkat target, bukan menyimpulkan kecepatan dari ukuran model atau jenis precision saja.

Implementasi saat ini memuat aset `YoloV8_320.tflite` dengan `MappedByteBuffer`, menggunakan interpreter TensorFlow Lite, dan mengalokasikan buffer masukan/keluaran untuk mengurangi alokasi berulang. Model aktif adalah FP32; INT8 tidak dideploy karena kandidat penuh-integer yang dapat diverifikasi tidak tersedia. Oleh sebab itu, perbandingan FP32, FP16, atau INT8 ditempatkan sebagai pertimbangan desain/eksperimen, bukan bukti bahwa semua konfigurasi telah lolos evaluasi produksi. Bukti replay SM-T295 yang tersedia menunjukkan latensi harus dibaca bersama sumber video, konfigurasi, dan batasan telemetri, bukan sebagai angka real-time generik.

## 2.3.5 Stabilisasi Temporal pada Video Ultrasonografi

Segmentasi per frame dapat berubah ketika tekstur speckle, tekanan probe, atau bidang pemindaian berubah. Wang dkk. mengembangkan model konsistensi temporal khusus video USG dan menempatkan hubungan antarframe sebagai sumber informasi untuk mengurangi kesalahan segmentasi pada kondisi dinamis [38]. Sebaliknya, studi perbandingan tracker titik USG menunjukkan bahwa tracker berbasis hubungan frame dapat mengakumulasi galat, sehingga koreksi atau mekanisme pembatasan tetap diperlukan [39]. Kedua arah penelitian ini menunjukkan bahwa kelancaran visual tidak boleh dicapai dengan mempertahankan posisi lama tanpa batas.

Aplikasi ini mengimplementasikan *Anti-Blink State Machine* yang memisahkan `SEARCH`, `LOCKED`, `COAST`, dan `LOST`. Deteksi segar mengisi `LOCKED`; kegagalan pertama setelah deteksi masuk `COAST` dan menampilkan deteksi segar terakhir; kegagalan berikutnya yang melampaui 344 ms masuk `LOST` dan overlay dihilangkan. Mekanisme ini tidak memprediksi gerak target dan bukan fitur bawaan YOLOv8. Ia juga perlu dibedakan dari mode EMA, Lucas-Kanade, dan Kalman yang tersedia sebagai pembanding eksperimen.

Secara penting, jalur produksi `MINIMAL_ANTIBLINK` tidak menerapkan *confidence hysteresis* 0,55/0,40. Jalur tersebut memilih kandidat post-NMS dengan confidence tertinggi lalu menyerahkannya ke state machine; hysteresis digunakan pada jalur mode lain. Dengan demikian, nilai tambah teknis yang sudah direalisasikan adalah kontrol visibilitas berbasis keadaan serta interpolasi gambar pada lapisan overlay, bukan pelacakan objek berbasis prediksi. Telemetri long-run mendukung sinkronisasi state/mask/depth yang dicatat, tetapi klasifikasi kejadian blink/ghost terhadap video sumber masih membutuhkan penilaian pakar.

## 2.3.6 Estimasi Kedalaman dan Ekstraksi Fitur Geometris Pembuluh Darah

Mask lumen menyediakan representasi yang lebih dekat dengan bentuk objek dibandingkan bbox. Literatur segmentasi pembuluh menunjukkan bahwa mask dapat dipakai untuk menentukan batas lumen dan parameter geometris [33], sedangkan pendekatan model 3D dari sekuens USG menggunakan wilayah pembuluh tersegmentasi dan kontinuitas antarframe untuk membangun geometri lebih lanjut [37]. Karena bbox mencakup area persegi panjang yang dapat berisi latar belakang, pengukuran berdasarkan bbox berpotensi tidak mengikuti dinding lumen. Pernyataan ini adalah alasan geometris, bukan bukti bahwa mask selalu memberi pengukuran lebih akurat tanpa validasi.

Pada aplikasi, komponen foreground terbesar dari mask terpotong dipilih dengan ketetanggaan-8. Nilai Y minimum, rata-rata, dan maksimum dipetakan ke koordinat sumber untuk memperoleh estimasi dinding anterior, pusat geometris, dan dinding posterior. Skala diperoleh dari profil `SM_T295_D20` (20 mm pada interval vertikal 360 piksel) dan hanya sah untuk sumber 1280 x 800 yang cocok dengan profil. Nilai ini adalah konversi berbasis profil citra. Belum ada phantom, kaliper, atau ground truth independen untuk melaporkan MAE, RMSE, bias, maupun repeatability; karena itu estimasi kedalaman tidak boleh ditulis sebagai pengukuran fisik tervalidasi.

## 2.3.7 Deteksi dan Pelacakan Jarum

Identifikasi ujung jarum merupakan masalah tersendiri. Parameter praktik AIUM menekankan perlunya mengenali tip selama prosedur dan menerangkan risiko salah memperkirakan kedalaman tip, terutama ketika bidang USG memotong shaft secara proksimal [42]. Che dkk. menggabungkan deep learning dengan navigasi optik dan ground truth posisi spasial untuk mengembangkan deteksi serta pelacakan tip [40]. Yan dkk. mengombinasikan pelacakan visual dengan prediksi gerak agar tahan terhadap hilangnya tip sementara pada eksperimen phantom dan jaringan [41]. Literatur tersebut memperlihatkan bahwa anotasi tip/shaft, bidang citra, dan acuan fisik memengaruhi evaluasi secara mendasar.

Tidak ada detektor jarum, tracker jarum, dataset beranotasi tip/shaft, atau estimasi sudut yang aktif pada aplikasi saat ini. Oleh sebab itu, pengembangan berikutnya harus memisahkan kelas `needle_tip` dan `needle_shaft` atau anotasi yang setara, mengukur galat lokalisasi terhadap referensi independen, serta menguji konsistensi temporal. Estimasi sudut pada citra 2D juga perlu dibatasi sebagai proyeksi bidang citra, bukan sudut tiga dimensi sebenarnya. Bagian ini memetakan kebutuhan rancangan, bukan melaporkan hasil.

## 2.3.8 Sistem Terintegrasi untuk Panduan Venipuncture

Sistem terintegrasi pada domain ini dapat memadukan visualisasi USG, segmentasi pembuluh, geometri, dan informasi jarum. Namun, tingkat otomasi sangat bervariasi: beberapa penelitian mengembangkan sistem navigasi atau robotik dengan perangkat tambahan, sementara yang lain hanya menghasilkan bantuan visual pada layar. AIUM tetap menempatkan keputusan dan manipulasi prosedural pada operator serta menekankan verifikasi posisi struktur selama tindakan [42].

Sistem penelitian ini berada pada kategori bantuan visual nonrobotik. Komponen yang terintegrasi saat ini adalah akuisisi frame, segmentasi vena, stabilisasi tampilan, estimasi kedalaman berbasis profil, dan overlay Android. Tidak ada aktuator, perencanaan gerak robot, atau penusukan otomatis. Deteksi jarum dan evaluasi hubungan tip dengan lumen merupakan perluasan yang dirancang setelah fondasi vena dan validasi fisik yang memadai tersedia.

## 2.3.9 Analisis Kesenjangan Penelitian dan Posisi Kebaruan

Tabel 2.3 merangkum penelitian yang paling representatif bagi ruang lingkup ini.

**Tabel 2.3 Perbandingan penelitian terkait dan posisi penelitian**

| Peneliti dan tahun | Objek penelitian | Metode | Platform | Temuan utama | Keterbatasan terhadap penelitian ini | Relevansi |
|---|---|---|---|---|---|---|
| Egan dkk. (2013) [26] | DVA | Meta-analisis panduan USG | Klinis | Keberhasilan kanulasi meningkat pada DVA. | Tidak ada AI, mask, atau perangkat mobile. | Motivasi klinis. |
| Poulsen dkk. (2023) [27] | DVA | Meta-analisis RCT | Klinis | Peluang keberhasilan percobaan pertama meningkat. | Bukan evaluasi bantuan visual otomatis. | Motivasi dan batas klaim klinis. |
| Blaivas dkk. (2020) [34] | Struktur ekstremitas atas | YOLOv3 bbox | POCUS/komputasi | Deteksi struktur untuk akses perifer memungkinkan. | Tidak menghasilkan mask lumen atau kedalaman. | Pembanding deteksi. |
| de Ruijter dkk. (2021) [33] | Pembuluh pada USG | CNN/Multires U-Net | Offline/research | Mask dapat mendukung geometri pembuluh. | Bukan jalur Android realtime ini. | Dasar mask-geometri. |
| Lu dkk. (2024) [35] | Anatomi jantung fetal | YOLOX instance segmentation | USG | Lokalisasi dan mask dapat diperoleh bersama. | Objek/alat ukur berbeda. | Dasar paradigma instance segmentation. |
| Wang dkk. (2026) [38] | Video USG | Korelasi temporal khusus USG | Research | Relasi antarframe memperbaiki segmentasi video. | Arsitektur tidak dipakai aplikasi. | Dasar kebutuhan temporal. |
| Che dkk. (2024) [40] | Tip jarum | DL + navigasi optik | Sistem navigasi | Lokalisasi tip memakai ground truth spasial. | Memerlukan sensor/dataset jarum; belum ada di aplikasi. | Rancangan evaluasi jarum. |
| Yan dkk. (2023) [41] | Tip jarum 2D | Tracking visual + prediksi gerak | Phantom/tissue | Fusi temporal menangani hilang sementara. | Bukan detektor vena mobile. | Rancangan tahap lanjut. |
| Penelitian ini | Lumen vena USG B-mode | YOLOv8n-seg FP32, mask crop, FSM, kalibrasi profil | Android SM-T295 | Pipeline vena dan overlay telah diimplementasikan. | Akurasi kedalaman fisik, jarum, dan klinis belum tervalidasi. | Posisi progres. |

Kesenjangan yang ditangani pada tahap progres adalah integrasi *on-device* antara hasil instance segmentation lumen, isolasi input replay dari overlay, pengambilan geometri mask, dan pengelolaan visibilitas overlay secara konservatif. Kontribusi yang telah direalisasikan adalah integrasi tersebut pada jalur aplikasi, bukan klaim kebaruan absolut. Pengembangan yang belum direalisasikan mencakup deteksi/pelacakan jarum, perhitungan hubungan tip-lumen dan sudut, serta validasi fisik kedalaman dan uji klinis. Dengan batas tersebut, posisi penelitian adalah membangun fondasi bantuan visual untuk venipuncture berbasis USG, bukan sistem robotik atau sistem penusukan otomatis.
