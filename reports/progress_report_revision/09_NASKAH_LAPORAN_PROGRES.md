# NASKAH LAPORAN PROGRES - REVISI SUBBAB 2.3 DAN BAB 3

Dokumen ini merupakan naskah gabungan. Status implementasi dan keterbatasan yang dinyatakan di dalamnya mengacu pada audit teknis read-only pada 8 Desember 2026.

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



---

# BAB 3 DESAIN SISTEM

Bab ini mendeskripsikan rancangan sistem bantuan visual untuk analisis citra ultrasonografi B-mode pada prosedur venipuncture. Pembahasan dibatasi pada perangkat lunak yang telah ditemukan dalam repository: akuisisi frame, segmentasi lumen vena, estimasi kedalaman berbasis profil kalibrasi, stabilisasi visibilitas overlay, dan antarmuka Android. Deteksi jarum, pelacakan jarum, estimasi sudut, pengukuran kedalaman tip, dan validasi klinis belum merupakan keluaran aplikasi saat ini; seluruhnya diposisikan sebagai pengembangan berikutnya.

## 3.1 Desain Sistem dan Deskripsi Solusi

Solusi yang diusulkan adalah sistem komputasional berbasis kecerdasan buatan yang membantu operator membaca citra USG B-mode melalui penandaan lumen vena dan informasi geometri pada layar Android. Kebutuhan sistem berangkat dari kesulitan menemukan vena pada DVA, batas lumen yang dipengaruhi speckle dan kontras rendah, serta keterbatasan operator dalam menaksir parameter spasial hanya dari citra dua dimensi. Sistem tidak menggantikan penilaian klinis operator dan tidak mengendalikan perangkat penusuk.

Modul pertama memperoleh frame dari sumber citra yang dipisahkan melalui antarmuka `FrameSource`. Pada penggunaan live, `MediaProjectionFrameSource` menyampaikan frame tangkapan layar; pada evaluasi replay, `RecordedVideoFrameSource` membaca bitmap langsung dari video. Frame kemudian dipotong ke *region of interest* (ROI), disesuaikan ukurannya dengan letterbox, dinormalisasi, dan disusun sebagai tensor sesuai kontrak model. RML-BF dan CLAHE tidak ditempatkan sebagai proses aktif karena tidak ditemukan pada jalur eksekusi produksi.

Modul kedua mendeteksi dan mensegmentasi lumen vena memakai `YoloV8_320.tflite`. Satu inferensi menghasilkan kandidat bbox, confidence, koefisien mask, dan prototype mask. Kandidat disaring, mask direkonstruksi, lalu koordinat dikembalikan ke ruang frame sumber. Bentuk mask tersebut diperlukan agar parameter dinding dan pusat lumen tidak hanya bergantung pada ukuran bbox.

Modul ketiga mempertahankan keterbacaan overlay pada jeda hasil inferensi melalui `AntiBlinkStateMachine`. Mekanisme ini adalah kontrol visibilitas konservatif: hasil segar ditampilkan, satu kegagalan sementara dapat ditahan pada status `COAST`, dan overlay dihilangkan ketika waktu tahan terlampaui. Sistem produksi tidak melakukan prediksi gerak pada mode ini. EMA, Lucas-Kanade, dan Kalman tersedia sebagai mode pembanding eksperimen. Deteksi/pelacakan jarum bukan bagian dari modul yang telah diimplementasikan; bagian tersebut hanya disiapkan sebagai rancangan tahap lanjut.

Modul keempat mengekstrak komponen foreground terbesar pada mask untuk memperoleh posisi dinding anterior, pusat geometris, dan dinding posterior. Koordinat tersebut dikonversi dengan profil `SM_T295_D20` bila resolusi sumber cocok. Overlay menampilkan bbox, mask, reticle, confidence, serta kedalaman pusat bila valid. Integrasi keempat modul ditujukan untuk memberikan konteks visual yang lebih terstruktur pada citra USG, sementara keputusan tindakan dan verifikasi tip jarum tetap berada pada operator.

## 3.2 PERANCANGAN SISTEM

Gambar 3.1 memperlihatkan alur keseluruhan. Blok hijau merupakan komponen yang ditemukan pada implementasi, sedangkan blok oranye adalah modul jarum yang belum tersedia. Pemisahan tersebut mencegah desain target akhir terbaca sebagai fungsi APK yang telah selesai.

![Gambar 3.1 Desain sistem tingkat tinggi; komponen hijau diimplementasikan, komponen oranye direncanakan.](figures/Gambar_3_1_desain_sistem.svg)

**Gambar 3.1 Desain sistem tingkat tinggi**

### 3.2.1 Arsitektur Sistem Keseluruhan

Arsitektur perangkat keras dan perangkat lunak ditunjukkan pada Gambar 3.2. Perangkat target yang didokumentasikan adalah Samsung Galaxy Tab A 8.0 LTE `SM-T295` dengan Android 11. Aplikasi Android memuat TensorFlow Lite 2.14.0 dan OpenCV 4.9.0; penggunaan OpenCV terkait mode LK eksperimen, bukan kebutuhan mode produksi. Aset TFLite tidak dikompresi oleh Gradle agar dapat dimuat dengan *memory-mapped file*.

Pada jalur live, aplikasi vendor/probe menyajikan citra pada layar, kemudian `MediaProjectionFrameSource` mengirimkan frame ke `VeinDetectionService`. Service menggunakan satu slot `AtomicReference` untuk frame terbaru dan satu *inference executor*, sehingga frame yang lebih lama dapat dibuang ketika inferensi sedang berjalan. `OverlayView` dipasang sebagai `TYPE_APPLICATION_OVERLAY` dengan `FLAG_NOT_TOUCHABLE`; operator tetap berinteraksi dengan aplikasi USG di bawahnya. Pada jalur replay, `ReplayActivity` membuat `RecordedVideoFrameSource` tanpa meminta ataupun membuat `MediaProjection`; jalur ini membantu pengujian input tanpa umpan balik overlay.

![Gambar 3.2 Arsitektur perangkat keras dan perangkat lunak sistem.](figures/Gambar_3_2_arsitektur_perangkat.svg)

**Gambar 3.2 Arsitektur perangkat keras dan perangkat lunak sistem**

Keluaran sistem berupa visualisasi bantuan: bbox, mask/contour lumen, reticle pusat, confidence, dan kedalaman pusat bila valid. Tidak ada komunikasi balik ke probe, aktuator, maupun perangkat penusuk. Karena rekaman replay dan tangkapan layar live mempunyai risiko dan karakteristik berbeda, hasil replay tidak digunakan sebagai pengganti bukti validasi live.

### 3.2.2 Akuisisi Citra Ultrasonografi dan Pengumpulan Dataset

`FrameSource` menentukan batas antara bitmap sumber yang belum didekorasi dan lapisan presentasi. Antarmuka ini memuat bitmap, indeks frame, timestamp media, dan timestamp capture. `MediaProjectionFrameSource` dipakai service live; `RecordedVideoFrameSource` menggunakan worker decoder untuk video replay. Dalam `ReplayActivity`, bitmap hasil decoder di-hash dan diteruskan ke detector sebelum salinan bitmap digunakan oleh tampilan replay. Desain tersebut dimaksudkan untuk mencegah grafik aplikasi menjadi input model pada eksperimen replay.

ROI live disusun dari `ROI_WIDTH_RATIO=0,60`, `ROI_HEIGHT_RATIO=0,45`, dan `ROI_TOP_RATIO=0,07` terhadap dimensi layar. Dengan konfigurasi tersebut, area yang diproses hanya bagian tengah-atas dari frame. Koordinat ini adalah parameter implementasi saat ini, bukan pengganti definisi fisik area pemindaian USG. Untuk data, repository menyediakan aset frame benchmark, laporan replay video, dan artefak evaluasi. Konfigurasi pelatihan lengkap, manifest dataset, dan pembagian train/validasi/uji yang dapat diaudit ulang tidak ditemukan sebagai berkas sumber pada workspace ini; oleh karena itu detail jumlah/split tidak dicantumkan sebagai fakta desain baru.

Data jarum yang tervalidasi beserta anotasi tip/shaft tidak ditemukan. Jika rekaman jarum di air atau media sederhana tersedia pada lokasi di luar repository, rekaman tersebut tetap tidak boleh disamakan dengan penusukan pada jaringan dan vena sebelum protokol phantom atau jaringan ditentukan.

### 3.2.3 Pra-pemrosesan Citra

Gambar 3.3 menunjukkan proses yang dipanggil oleh `YoloDetector.detect`. Setelah ROI dibentuk, citra diubah ukurannya secara proporsional ke sisi masukan (S=320) piksel. Untuk ROI dengan lebar (W_{roi}) dan tinggi (H_{roi}), rasio skala didefinisikan sebagai:

$$r = \min\left(\frac{S}{W_{roi}},\frac{S}{H_{roi}}\right) \tag{3.1}$$

Ukuran citra hasil resize adalah (rW_{roi}\) dan (rH_{roi}). Padding kiri dan atas yang digunakan dalam inverse mapping dinyatakan sebagai:

$$p_x=\frac{S-rW_{roi}}{2}, \qquad p_y=\frac{S-rH_{roi}}{2} \tag{3.2}$$

Nilai RGB 8-bit ditransformasikan ke float32 melalui lookup table dengan:

$$x_{c,y,x}=\frac{I_c(x,y)}{255},\qquad c\in\{R,G,B\}. \tag{3.3}$$

Buffer kemudian disusun *channel-first* sebagai `[1,3,320,320]`. Letterbox dipakai agar rasio bentuk anatomi tidak berubah oleh resize. Sebaliknya, RML-BF dan CLAHE tidak ditulis sebagai tahapan sistem karena tidak terdapat pemanggilan metode tersebut dalam `YoloDetector` maupun `VeinDetectionService`.

![Gambar 3.3 Alur akuisisi dan pra-pemrosesan aktif.](figures/Gambar_3_3_akuisisi_prapemrosesan.svg)

**Gambar 3.3 Alur akuisisi dan pra-pemrosesan aktif**

### 3.2.4 Perancangan Model Segmentasi Pembuluh Vena

Model aktif diberi nama `YoloV8_320.tflite` dan dimuat sebagai FP32. Kode menetapkan satu kelas target vena dan mengharapkan input `[1,3,320,320]`, keluaran deteksi `[1,37,2100]`, serta keluaran prototipe `[1,32,80,80]`. Pada setiap salah satu dari 2.100 kandidat, lima elemen awal ditafsirkan sebagai ((c_x,c_y,w,h,conf)) dan 32 elemen berikutnya sebagai koefisien mask. Tensor prototipe memuat 32 peta pada ukuran 80 x 80. Kontrak ini digambarkan pada Gambar 3.4.

![Gambar 3.4 Kontrak inferensi YOLOv8-seg pada model aktif.](figures/Gambar_3_4_inferensi_yolov8seg.svg)

**Gambar 3.4 Kontrak inferensi YOLOv8-seg pada model aktif**

Secara konseptual, YOLOv8-seg merupakan instance segmentation satu tahap; BAB 2 telah menerangkan teori arsitektur terkait. Repository tidak menyimpan konfigurasi pelatihan, YAML arsitektur, notebook, atau graph model yang memungkinkan verifikasi independen tentang rincian backbone, neck, jumlah parameter, dan hyperparameter pelatihan. Karena itu, rincian tersebut tidak dinyatakan sebagai spesifikasi yang telah diaudit. Dalam laporan akhir, bagian pelatihan hanya dapat dilengkapi apabila berkas eksperimen yang dapat ditelusuri disediakan.

### 3.2.5 Implementasi Model pada Perangkat Android

`YoloDetector` memori-map aset model dan membangun `Interpreter` TensorFlow Lite. Konfigurasi default kode menentukan empat thread CPU. Proyek mencantumkan dependensi GPU delegate dan menyediakan eksperimen NNAPI, tetapi keberadaan dependensi atau mode eksperimen tidak membuktikan bahwa jalur produksi memakai GPU atau NNAPI. Narasi produksi karena itu dibatasi pada interpreter CPU multi-thread yang dipanggil oleh detector.

Buffer masukan langsung dan array keluaran dialokasikan pada inisialisasi. Hal tersebut mengurangi alokasi baru pada tiap frame. Pengujian yang terdokumentasi mempertahankan FP32 sebagai aset produksi; file INT8 yang valid tidak dideploy. Ketika kuantisasi diuji pada masa mendatang, model kandidat harus menjalani validasi numerik, akurasi, dan kinerja dengan sumber replay yang sama sebelum menggantikan baseline. Gambar 3.4 juga menegaskan bahwa post-processing harus tetap dilakukan di aplikasi karena keluaran yang dipakai adalah proposal dan prototipe mentah.

### 3.2.6 Post-processing dan Rekonstruksi Mask

Semua proposal mula-mula disaring menggunakan confidence minimal 0,35 dan ukuran bbox minimal 12 piksel. Proposal yang tumpang tindih kemudian dipangkas dengan *non-maximum suppression* (NMS) dengan ambang IoU 0,45. Untuk dua bbox (A) dan (B), IoU dinyatakan sebagai:

$$\operatorname{IoU}(A,B)=\frac{|A\cap B|}{|A\cup B|}. \tag{3.4}$$

Koordinat model di-inverse-letterbox ke ROI, kemudian offset ROI ditambahkan sehingga bbox berada dalam ruang frame sumber. Mask direkonstruksi hanya pada area bbox yang telah diproyeksikan ke ruang prototipe. Untuk koefisien kandidat (mathbf{c}\) dan prototype (P_k(p_x,p_y)), probabilitas mask pada piksel prototipe adalah:

$$M(p_x,p_y)=\sigma\left(\sum_{k=1}^{32}c_kP_k(p_x,p_y)\right), \qquad \sigma(z)=\frac{1}{1+e^{-z}}. \tag{3.5}$$

Piksel menjadi foreground ketika (M>0,45). Implementasi membentuk bitmap sebesar `cropW x cropH`, bukan mask penuh 80 x 80 yang kemudian diregangkan. Karena bitmap hasil sudah berukuran area crop, `OverlayView` dapat menggambarnya ke bbox tanpa menyisakan bidang transparan eksternal. Kontur mask ditandai melalui tetangga-4. Gambar 3.5 merangkum alur ini.

![Gambar 3.5 Post-processing dan rekonstruksi mask terpotong.](figures/Gambar_3_5_postprocessing_mask.svg)

**Gambar 3.5 Post-processing dan rekonstruksi mask terpotong**

Empat ruang koordinat perlu dibedakan: ruang model 320 x 320, ruang ROI, ruang prototipe 80 x 80, dan ruang frame sumber/overlay. Formula pada Persamaan (3.1)-(3.5) berlaku untuk pemetaan tersebut. Kesalahan mencampurkan ruang koordinat dapat memindahkan mask atau mengubah kedalaman.

### 3.2.7 Perancangan Stabilisasi Temporal

Mode produksi bernilai `MINIMAL_ANTIBLINK`. Tabel 3.1 dan Gambar 3.6 menjelaskan transisinya sesuai `AntiBlinkStateMachine`. State machine hanya menerima hasil inference yang selesai; ia tidak menerima frame mentah dan tidak memprediksi posisi.

**Tabel 3.1 Transisi `AntiBlinkStateMachine` pada konfigurasi produksi**

| State awal | Masukan inference selesai | State berikut | Keluaran tampilan |
|---|---|---|---|
| `SEARCH` | deteksi tersedia | `LOCKED` | deteksi segar tampil |
| `SEARCH` | tidak ada deteksi | `SEARCH` | tidak ada overlay |
| `LOCKED` | deteksi tersedia | `LOCKED` | deteksi segar tampil |
| `LOCKED` | miss pertama | `COAST` | `lastFresh` tetap tampil |
| `COAST` | deteksi tersedia | `LOCKED` | deteksi segar tampil |
| `COAST` | miss; usia <= 344 ms | `COAST` | `lastFresh` tetap tampil |
| `COAST` | miss; usia > 344 ms | `LOST` | overlay dan nilai kedalaman dihapus |
| `LOST` | deteksi tersedia | `LOCKED` | reacquisition tampil |
| `LOST` | tidak ada deteksi | `LOST` | tidak ada overlay |

![Gambar 3.6 Diagram state machine Anti-Blink.](figures/Gambar_3_6_antiblink_fsm.svg)

**Gambar 3.6 Diagram state machine Anti-Blink**

Status `COAST` menahan objek `lastFresh` selama batas waktu; tidak ada interpolasi prediktif atau pembaruan mask baru ketika miss. `OverlayView` membuat `LOCKED` dan `COAST` identik secara visual agar perubahan status tidak menjadi blink. Saat `LOST`, `setAntiBlinkSnapshot` melepas mask sticky dan tidak menggambar overlay; karena detection yang terlihat bernilai null, label kedalaman juga hilang.

Interpolasi 75 ms terpisah dari state machine dan hanya berlaku pada bbox tampilan ketika deteksi segar datang. Koreksi lebih dari 110 piksel di-*snap* agar overlay tidak dianimasikan melewati posisi yang tidak sesuai. Dengan demikian, posisi visual dapat berada di antara dua deteksi segar selama 75 ms, sedangkan data deteksi otoritatif tetap berasal dari hasil YOLO terakhir.

Ambang `START_THRESHOLD=0,55` dan `CONTINUE_THRESHOLD=0,40` terdapat di service untuk pemilihan hysteresis pada mode EMA/Kalman/LK. Pada `MINIMAL_ANTIBLINK`, kode memilih `pickHighestConfidence`; angka tersebut tidak digunakan sebagai gerbang state machine. Hal ini wajib dipertahankan pada naskah agar konfigurasi produksi tidak tersalahgambarkan.

### 3.2.8 Perancangan Ekstraksi Fitur Geometris dan Estimasi Kedalaman Vena

Untuk mask `ARGB_8888`, foreground didefinisikan sebagai piksel dengan alpha tidak nol. `DepthCalibration.mainMaskGeometry` mencari komponen connected terbesar dengan ketetanggaan-8 dan menolak komponen yang terlalu kecil. Jika himpunan piksel komponen (B) memiliki (N) anggota, koordinat y normalized dikembalikan ke bbox sumber. Secara ringkas:

$$y_{ant}=y_t+\min_{i\in B}(\hat{y_i})\Delta y,\quad y_{ctr}=y_t+\left(\frac{1}{N}\sum_{i\in B}\hat{y_i}\right)\Delta y,\quad y_{post}=y_t+\max_{i\in B}(\hat{y_i})\Delta y, \tag{3.6}$$

dengan (y_t) adalah batas atas bbox sumber, (Delta y=y_b-y_t), dan (hat{y_i}) adalah posisi vertikal normalized piksel mask. Geometri ini berasal dari mask; bbox hanya digunakan untuk memetakan mask ke frame sumber.

Profil yang tersedia, `SM_T295_D20`, berlaku untuk frame sumber 1280 x 800, (y_{scanOrigin}=56\) px, (y_{scanBottom}=416\) px, (y_{skin}=56\) px, dan setting (D_{scan}=20\) mm. Faktor konversi dan tiga kedalaman dihitung dengan:

$$s_y=\frac{D_{scan}}{y_{scanBottom}-y_{scanOrigin}}=\frac{20}{416-56}=0,055556\ \text{mm/piksel}, \tag{3.7}$$

$$d_{ant}=(y_{ant}-y_{skin})s_y,\quad d_{ctr}=(y_{ctr}-y_{skin})s_y,\quad d_{post}=(y_{post}-y_{skin})s_y. \tag{3.8}$$

Gambar 3.7 menunjukkan hubungan tersebut. Nilai dikembalikan `NaN` bila profil tidak cocok, koordinat di luar area scan, atau geometri mask tidak valid. Tampilan memakai `depthMm=centerDepthMm`; dinding anterior dan posterior tetap dihitung sebagai metadata geometri. Karena `skinSurfaceY` masih rujukan manual/sesi dan tabel eksperimen fisik belum memiliki acuan independen, Persamaan (3.7)-(3.8) adalah desain estimasi terkalibrasi, bukan bukti akurasi fisik.

![Gambar 3.7 Geometri mask dan estimasi kedalaman vena berbasis profil.](figures/Gambar_3_7_geometri_kedalaman.svg)

**Gambar 3.7 Geometri mask dan estimasi kedalaman vena berbasis profil**

### 3.2.9 Perancangan Deteksi Jarum dan Estimasi Sudut Penusukan

Bagian ini merupakan rancangan pengembangan. Set data perlu memuat citra jarum pada kondisi yang merepresentasikan penggunaan yang dituju serta anotasi terpisah bagi tip dan shaft. Referensi posisi tip harus berasal dari prosedur anotasi atau instrumen independen; keluaran detector tidak dapat menjadi ground truth bagi dirinya sendiri. Ukuran evaluasi minimum mencakup galat lokalisasi tip, tingkat deteksi, konsistensi lintasan, dan kesesuaian tip dengan mask lumen.

Jika titik tip ((x_t,y_t)) dan titik pada shaft ((x_s,y_s)) tersedia pada frame dengan skala horizontal dan vertikal (s_x,s_y), sudut proyeksi terhadap garis kulit dapat dirumuskan sebagai:

$$\theta=\operatorname{atan2}((y_t-y_s)s_y,(x_t-x_s)s_x)\frac{180}{\pi}. \tag{3.9}$$

Definisi arah sumbu, titik shaft yang dipakai, dan garis referensi harus ditetapkan sebelum evaluasi. Persamaan (3.9) hanya menghasilkan sudut dalam bidang citra dua dimensi; sudut spasial tiga dimensi memerlukan informasi bidang yang tidak dimiliki sistem sekarang. Kedalaman tip juga berbeda dari kedalaman pusat vena, sehingga keduanya tidak boleh disubstitusikan satu sama lain. Gambar 3.8 memetakan urutan rancangan tanpa menyatakan adanya hasil deteksi jarum.

![Gambar 3.8 Rancangan tahap pengembangan modul jarum.](figures/Gambar_3_8_rancangan_jarum.svg)

**Gambar 3.8 Rancangan tahap pengembangan modul jarum**

### 3.2.10 Perancangan Antarmuka dan Visualisasi Sistem

`OverlayView` menggambar mask semi-transparan, kontur, bbox, garis vertikal ke centroid, reticle, label confidence dan kedalaman, serta HUD debug opsional. Mask selalu digambar pada destination rectangle bbox. Dengan demikian, mask yang sudah didekode pada area crop dapat selaras dengan bbox display yang sedang dipakai. Label kedalaman ditulis `--` bila nilai `NaN` atau tidak hingga. Pada mode anti-blink, snapshot tidak terlihat (`SEARCH` atau `LOST`) menyebabkan sticky mask dihapus dan overlay tidak dirender.

Pembaruan kanvas dipacu `Choreographer` ketika view melekat. Visual `LOCKED` dan `COAST` sengaja tidak dibedakan dengan warna/opacity agar tidak memunculkan kedip; HUD debug dapat menampilkan nama state. Screenshot atau rekaman tampilan tidak dibuat ulang sebagai bukti baru dalam revisi ini. Bukti visual yang tersedia tetap perlu dinilai sesuai konteks replay dan tidak digunakan sebagai validasi klinis.

### 3.2.11 Rancangan Pengujian dan Validasi Sistem

Pengujian dipisahkan antara metrik yang telah memiliki bukti dan rancangan pengujian yang belum dilaksanakan. Tabel 3.2 menjaga perbedaan tersebut.

**Tabel 3.2 Rancangan validasi dan status bukti**

| Aspek | Metrik/prosedur | Status berdasarkan bukti workspace |
|---|---|---|
| Deteksi dan segmentasi vena | Precision, recall, bbox IoU, mask IoU, Dice, mAP pada split berlabel | IMPLEMENTED - VALIDATION INCOMPLETE: artefak ringkasan ada, tetapi manifest/split pelatihan lengkap tidak tersedia untuk audit ulang. |
| Replay input | Hash bitmap pre-inference, inspeksi sampel tanpa overlay | IMPLEMENTED AND VALIDATED untuk replay. |
| Kinerja perangkat | Latensi inferensi/pipeline p50, p95, maksimum; FPS; suhu/thermal | Bukti SM-T295 tersedia untuk replay, dengan batasan sumber dan konfigurasi yang harus dicantumkan. |
| Stabilisasi temporal | jumlah state, COAST, LOST, mismatch bbox/mask, kedalaman setelah LOST | Telemetri 10,53 menit tersedia; validitas target/blink/ghost terhadap video sumber masih ambigu. |
| Kedalaman vena | MAE, RMSE, bias, repeatability terhadap phantom/acuan mandiri | PLANNED: tidak ada baris acuan fisik valid. |
| Jarum | galat tip, angular error, konsistensi tracking, tip-lumen | PLANNED: belum ada modul/dataset tervalidasi. |
| Klinis | first-attempt success, komplikasi, waktu tindakan | Di luar bukti progres saat ini; memerlukan protokol etika dan uji klinis terpisah. |

Untuk kedalaman, tiap referensi fisik harus memilih titik yang sesuai (anterior, pusat, atau posterior) dan dibandingkan hanya dengan estimasi pasangannya. Untuk temporal, event COAST->LOST dan LOST->LOCKED harus direview terhadap klip sumber oleh penilai yang berkompeten sebelum diklasifikasikan sebagai blink palsu, kehilangan target nyata, atau ghost. Nilai nol pada telemetry tidak boleh ditafsirkan otomatis sebagai nol kejadian klinis.

### 3.2.12 Tahapan Implementasi dan Pengembangan Sistem

Tahap yang telah direalisasikan mencakup abstraksi sumber frame, jalur replay terisolasi, pra-pemrosesan, model FP32 aktif, post-processing mask, profile depth, state machine anti-blink, serta overlay Android. Tahap yang masih divalidasi adalah reproduksibilitas metrik segmentasi dari aset pelatihan, pengujian live MediaProjection tanpa kontaminasi overlay, kualitas visual transisi state berdasarkan review sumber, dan akurasi fisik kalibrasi kedalaman.

Tahap berikutnya adalah mengisi protokol phantom dengan acuan kedalaman mandiri, mengumpulkan dan menganotasi data jarum, memilih dan memvalidasi detector jarum, menguji perhitungan sudut 2D terhadap referensi, serta mengevaluasi hubungan tip dengan lumen. Tahap klinis hanya dapat dirancang setelah seluruh validasi teknis dan persyaratan etika yang relevan dipenuhi. Tidak ada tanggal pelaksanaan baru yang ditetapkan karena tidak tersedia bukti jadwal dalam workspace.



---

# Daftar Pustaka Tervalidasi untuk Naskah Revisi

Daftar ini berisi rujukan yang dipakai oleh `03_REVISI_SUBBAB_2_3.md` dan dapat dipakai pada BAB 3 untuk dasar metode umum. Nomor dimulai dari [26] agar tidak mengubah sitasi [1]-[25] yang telah ada pada BAB 1-2.2. Kecocokan daftar pustaka lama masih memerlukan pemeriksaan terhadap dokumen sumber yang terkunci.

[26] G. Egan, D. Healy, H. O'Neill, M. Clarke-Moloney, P. A. Grace, and S. R. Walsh, "Ultrasound guidance for difficult peripheral venous access: systematic review and meta-analysis," *Emergency Medicine Journal*, vol. 30, no. 7, pp. 521-526, 2013, doi: 10.1136/emermed-2012-201652. PMID: 22886890.

[27] E. Poulsen, R. Aagaard, J. Bisgaard, H. T. Sorensen, and P. Juhl-Olsen, "The effects of ultrasound guidance on first-attempt success for difficult peripheral intravenous catheterization: a systematic review and meta-analysis," *European Journal of Emergency Medicine*, vol. 30, no. 2, pp. 70-77, 2023, doi: 10.1097/MEJ.0000000000000993. PMID: 36727865.

[28] H. A. Zaki, H. Elmelliti, B. Ponappan, et al., "Outcomes of POCUS-Guided Peripheral Intravenous Access in Difficult Venous Access Patients: A Systematic Review and Meta-Analysis," *Journal of Clinical Ultrasound*, vol. 53, no. 8, pp. 1846-1859, 2025, doi: 10.1002/jcu.24059. PMID: 40329885.

[29] S.-K. Ueng, C.-L. Yen, and G.-Z. Chen, "Ultrasound image enhancement using structure-based filtering," *Computational and Mathematical Methods in Medicine*, Art. no. 758439, 2014, doi: 10.1155/2014/758439. PMID: 25110515.

[30] Y. Li et al., "Rayleigh-maximum-likelihood bilateral filter for ultrasound image enhancement," *BioMedical Engineering OnLine*, vol. 16, Art. no. 52, 2017, doi: 10.1186/s12938-017-0336-9.

[31] H. Choi and J. Jeong, "Despeckling Algorithm for Removing Speckle Noise from Ultrasound Images," *Symmetry*, vol. 12, no. 6, Art. no. 938, 2020, doi: 10.3390/sym12060938.

[32] O. Ronneberger, P. Fischer, and T. Brox, "U-Net: Convolutional Networks for Biomedical Image Segmentation," in *Medical Image Computing and Computer-Assisted Intervention (MICCAI 2015)*, pp. 234-241, 2015, doi: 10.1007/978-3-319-24574-4_28.

[33] J. de Ruijter, J. J. M. Muijsers, F. N. van de Vosse, M. R. H. M. van Sambeek, and R. G. P. Lopata, "A generalized approach for automatic 3-D geometry assessment of blood vessels in transverse ultrasound images using convolutional neural networks," *IEEE Transactions on Ultrasonics, Ferroelectrics, and Frequency Control*, vol. 68, no. 11, pp. 3326-3335, 2021, doi: 10.1109/TUFFC.2021.3090461. PMID: 34143734.

[34] M. Blaivas, R. Arntfield, and M. White, "Creation and Testing of a Deep Learning Algorithm to Automatically Identify and Label Vessels, Nerves, Tendons, and Bones on Cross-sectional Point-of-Care Ultrasound Scans for Peripheral Intravenous Catheter Placement by Novices," *Journal of Ultrasound in Medicine*, vol. 39, no. 9, pp. 1721-1727, 2020, doi: 10.1002/jum.15270. PMID: 32181922.

[35] Y. Lu, K. Li, B. Pu, Y. Tan, and N. Zhu, "A YOLOX-Based Deep Instance Segmentation Neural Network for Cardiac Anatomical Structures in Fetal Ultrasound Images," *IEEE/ACM Transactions on Computational Biology and Bioinformatics*, vol. 21, no. 4, pp. 1007-1018, 2024, doi: 10.1109/TCBB.2022.3222356. PMID: 36378800.

[36] H. Du, L. Ling, W. Yu, et al., "Convolutional networks for the segmentation of intravascular ultrasound images: Evaluation on a multicenter dataset," *Computer Methods and Programs in Biomedicine*, vol. 215, Art. no. 106599, 2022, doi: 10.1016/j.cmpb.2021.106599. PMID: 34974233.

[37] T. Kinoshita, T. Takahashi, R. Murayama, G. Nakagami, H. Sanada, and H. Noguchi, "Creation of the Forearm 3D-Model with Veins from Transversal Ultrasonography Image Sequence," in *Proceedings of the 45th Annual International Conference of the IEEE Engineering in Medicine and Biology Society*, pp. 1-4, 2023, doi: 10.1109/EMBC40787.2023.10340868. PMID: 38083707.

[38] D. Wang, T. Zhou, S. Gao, and J. Yang, "Echo Flow-Induced Temporal Correlation Learning for Ultrasound Video Object Segmentation," *IEEE Transactions on Biomedical Engineering*, vol. 73, no. 2, pp. 881-890, 2026, doi: 10.1109/TBME.2025.3594704. PMID: 40794497.

[39] U. Magana-Salgado, P. Namburi, M. Feigin-Almon, R. Pallares-Lopez, and B. Anthony, "A comparison of point-tracking algorithms in ultrasound videos from the upper limb," *BioMedical Engineering OnLine*, vol. 22, no. 1, Art. no. 52, 2023, doi: 10.1186/s12938-023-01105-y. PMID: 37226240.

[40] H. Che, J. Qin, Y. Chen, et al., "Improving Needle Tip Tracking and Detection in Ultrasound-Based Navigation System Using Deep Learning-Enabled Approach," *IEEE Journal of Biomedical and Health Informatics*, vol. 28, no. 5, pp. 2930-2942, 2024, doi: 10.1109/JBHI.2024.3353343. PMID: 38215329.

[41] W. Yan, Q. Ding, J. Chen, K. Yan, R. S.-Y. Tang, and S. S. Cheng, "Learning-based needle tip tracking in 2D ultrasound by fusing visual tracking and motion prediction," *Medical Image Analysis*, vol. 88, Art. no. 102847, 2023, doi: 10.1016/j.media.2023.102847. PMID: 37307759.

[42] American Institute of Ultrasound in Medicine, "AIUM Practice Parameter for the Use of Ultrasound to Guide Vascular Access Procedures," *Journal of Ultrasound in Medicine*, vol. 38, no. 3, pp. E4-E18, 2019, doi: 10.1002/jum.14954.

[43] TensorFlow Lite Team, "Performance best practices," Android Open Source Project, [Online]. Available: https://android.googlesource.com/platform/external/tensorflow/+/main/tensorflow/lite/g3doc/performance/best_practices.md. Accessed: 2026-12-08.

[44] Ultralytics, "Model Export with Ultralytics YOLO," [Online]. Available: https://docs.ultralytics.com/modes/export/. Accessed: 2026-12-08.

## Catatan audit

Rujukan [43] dan [44] adalah dokumentasi resmi untuk detail runtime/ekspor, bukan publikasi peer-reviewed. Rujukan tersebut tidak digunakan untuk mengklaim hasil eksperimen klinis atau performa model lokal. Semua angka eksperimen lokal dibuktikan oleh artefak di `reports/`, bukan oleh daftar pustaka ini.


