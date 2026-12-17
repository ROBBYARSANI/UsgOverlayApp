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
