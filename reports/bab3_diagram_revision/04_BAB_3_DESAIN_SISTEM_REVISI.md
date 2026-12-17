# BAB 3
# DESAIN SISTEM

Bab ini menyajikan rancangan sistem bantuan visual untuk citra ultrasonografi B-mode pada prosedur pengambilan darah. Rancangan diturunkan dari kebutuhan identifikasi lumen vena, ketidakjelasan batas anatomi, serta ketidakstabilan hasil antarframe yang telah dibahas pada BAB 1 dan BAB 2. Cakupan desain akhir mencakup perangkat keras, akuisisi citra, pemrosesan edge, segmentasi vena, stabilisasi temporal, rancangan subsistem jarum, kalkulasi geometris, dan visualisasi pada perangkat Android. Pada periode laporan ini, implementasi yang telah berjalan berfokus pada subsistem vena; deteksi dan pelacakan jarum tetap dinyatakan sebagai pengembangan tahap lanjut.

## DESAIN SISTEM DAN DESKRIPSI SOLUSI

Kesulitan menemukan vena secara konsisten pada citra USG tidak hanya berasal dari kontras yang terbatas, tetapi juga dari batas lumen yang dapat berubah ketika probe bergerak dan dari jeda antarhasil inferensi. Sistem dirancang untuk memberi bantuan visual kepada operator, bukan menggantikan penilaian klinis atau mengendalikan transduser maupun jarum. Informasi yang dihasilkan berupa lokasi dan mask vena, geometri kedalaman vena bila kondisi kalibrasi terpenuhi, serta indikator status pada antarmuka.

Solusi yang diusulkan adalah aplikasi Android berbasis pembelajaran mendalam yang menjalankan inferensi pada perangkat. Frame citra berasal dari tampilan USG dan dipisahkan melalui abstraksi sumber frame. Area pemindaian dipilih dengan ROI tetap, diubah ke ukuran masukan model, lalu dinormalisasi sebagai tensor float32. Model segmentasi instance menghasilkan kandidat bounding box dan mask vena. Hasil ini distabilkan secara temporal agar kehilangan deteksi sesaat tidak langsung menghilangkan overlay, sebelum mask yang valid dipakai untuk memperoleh posisi dinding dan kedalaman vena.

Rancangan lengkap juga menyertakan deteksi ujung serta poros jarum, pelacakan lintasan, dan hubungan geometris antara jarum dengan vena. Bagian tersebut penting untuk tujuan akhir penelitian, namun belum menjadi keluaran aplikasi yang aktif. Pemisahan status ini menjaga agar desain sistem dapat menjelaskan arah integrasi, sementara progres yang dilaporkan tetap dapat ditelusuri ke implementasi dan pengujian yang tersedia. Dengan demikian, pipeline dipilih karena memungkinkan pemrosesan lokal, menjaga kontinuitas visual ketika inferensi tidak tersedia di setiap frame, dan menyediakan dasar geometri yang dapat dikembangkan menuju bantuan penusukan yang lebih lengkap.

## PERANCANGAN SISTEM

Perancangan dibagi menjadi tiga kelompok: perangkat keras dan akuisisi, pipeline pemrosesan perangkat lunak secara on-device, serta output dan visualisasi. Gambar 3.1 merupakan diagram rancangan sistem yang digunakan sebagai acuan organisasi pembahasan. Panah pada gambar menyatakan hubungan fungsional dan aliran data antarmodul; panah tersebut tidak dimaksudkan sebagai urutan pemanggilan fungsi yang kaku di dalam aplikasi.

[[FIGURE:diagram_desain_sistem_revisi.png|15.0]]
[[CAPTION:Gambar 3.1 Diagram desain sistem yang diusulkan]]

Citra dari transduser USG ditampilkan pada tablet Android dan diambil sebagai frame oleh `FrameSource`. Jalur pra-pemrosesan membatasi daerah yang dianalisis, mempertahankan rasio aspek ketika menyiapkan masukan 320 × 320 piksel, kemudian menyusun tensor NCHW. Detektor menghasilkan instance vena, mask didekode pada area kandidat, dan hasilnya dapat diteruskan ke stabilisasi temporal serta ekstraksi geometri mask. `OverlayView` menyajikan bbox, mask, reticle, confidence, serta kedalaman vena bila valid.

Garis utuh pada diagram menunjukkan komponen yang ditempatkan dalam desain dan tersedia pada subsistem vena dengan ruang lingkup validasi yang berbeda-beda. Garis putus-putus oranye dan tanda bintang menunjukkan rancangan tahap lanjut untuk jarum; tanda tersebut tidak menyatakan modul jarum telah diimplementasikan. Demikian pula, label 60 Hz mengacu pada pembaruan tampilan yang disinkronkan dengan callback tampilan, bukan laju inferensi YOLO. Bukti yang tersedia terutama diperoleh melalui replay pada SM-T295; nilai kedalaman fisik terhadap acuan independen dan validasi klinis belum dapat dinyatakan selesai.

### 3.2.1 Perancangan Perangkat Keras dan Akuisisi Citra

#### A. Transduser USG Wireless SonoStar

Transduser USG wireless berperan sebagai sumber tampilan citra B-mode yang menjadi masukan sistem. Aplikasi Android tidak mengendalikan parameter akuisisi transduser dan tidak mengirimkan perintah balik ke perangkat USG. Karena frekuensi probe, protokol komunikasi, dan parameter akuisisi tidak didokumentasikan sebagai konfigurasi aplikasi, pembahasan ini membatasi peran transduser sebagai penyedia tampilan citra, bukan sebagai komponen yang spesifikasinya diestimasikan. Profil kedalaman yang digunakan kemudian menyebut kondisi tampilan SonoStar D:20 mm, sehingga kondisi tersebut diperlakukan sebagai syarat profil, bukan karakteristik umum semua transduser.

#### B. Tablet Android SM-T295

Tablet Samsung Galaxy Tab A 8.0 LTE SM-T295 digunakan sebagai platform pemrosesan on-device. Lingkungan perangkat yang terdokumentasi menjalankan Android 11 dengan Snapdragon 429. Pemilihan pemrosesan edge membuat hasil analisis dapat ditampilkan pada perangkat yang sama dengan tampilan USG dan menghindari ketergantungan pada server pada jalur inferensi. Konsekuensinya, ukuran masukan dan pemakaian memori perlu dikendalikan karena sumber daya CPU perangkat terbatas.

[[TABLE:hardware]]

#### C. Mekanisme Akuisisi Frame

`FrameSource` membentuk batas antara asal bitmap dan presentasi overlay. Jalur live menggunakan `MediaProjectionFrameSource`, sedangkan jalur ulang menggunakan `RecordedVideoFrameSource`. Kedua sumber mengirimkan frame bersama indeks dan informasi waktu ke service pemrosesan. Service mempertahankan slot untuk frame terbaru sehingga frame yang menunggu terlalu lama tidak menumpuk ketika inferensi lebih lambat daripada kedatangan frame; keputusan ini memprioritaskan keadaan visual yang paling mutakhir.

Pada replay, video diproses sebagai sumber tersendiri sehingga bitmap pre-inference dapat diperiksa tanpa menggambar overlay aplikasi di atasnya. Jalur live berbasis tangkapan layar tetap memerlukan pengendalian risiko self-overlay feedback, yaitu keadaan ketika elemen visual aplikasi ikut masuk ke input model. Oleh sebab itu, hasil replay tidak otomatis ekuivalen dengan validasi jalur live. Materi pengumpulan data yang tersedia mendukung penggunaan rekaman USG sebagai sumber evaluasi, sedangkan dataset jarum beranotasi untuk tip dan shaft belum merupakan bukti yang cukup untuk mengaktifkan subsistem jarum.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_2_arsitektur_perangkat.svg|14.0]]
[[CAPTION:Gambar 3.2 Arsitektur perangkat keras dan akuisisi citra]]

### 3.2.2 Perancangan Pra-pemrosesan Citra

#### A. Smart ROI Cropping dan Letterbox Resizing

Tujuan pra-pemrosesan adalah membatasi komputasi pada bagian tengah-atas tampilan yang relevan terhadap area pemindaian serta mencegah elemen antarmuka luar memengaruhi inferensi. Istilah *smart ROI* pada diagram dipahami sebagai pemilihan ROI yang diterapkan pada pipeline, bukan mekanisme adaptif berbasis isi citra. Pada implementasi saat ini, lebar ROI ditentukan 0,60 kali lebar sumber, tinggi 0,45 kali tinggi sumber, dan batas atas 0,07 kali tinggi sumber. Dengan lebar dan tinggi ROI berturut-turut W_ROI dan H_ROI, faktor letterbox menuju sisi masukan S = 320 piksel dinyatakan oleh Persamaan (3.1).

[[EQ:3.1|r = min(S / W_ROI, S / H_ROI), dengan S = 320 piksel]]

Ukuran hasil resize adalah rW_ROI dan rH_ROI. Sisa area kanvas diisi padding agar rasio aspek struktur anatomi tidak berubah. Padding kiri dan atas untuk pemetaan balik dinyatakan oleh Persamaan (3.2).

[[EQ:3.2|p_x = (S - rW_ROI) / 2 dan p_y = (S - rH_ROI) / 2]]

Koordinat keluaran model pertama-tama dikurangi padding dan dibagi r, kemudian ditambah offset ROI agar kembali ke ruang frame sumber. Urutan ini penting karena bbox dan mask tidak boleh digambar dalam koordinat 320 × 320 secara langsung. RML-BF dan CLAHE dibahas sebagai landasan pengolahan citra pada BAB 2, tetapi keduanya tidak ditempatkan sebagai tahapan aktif pada pipeline ini karena tidak dipanggil oleh jalur produksi.

#### B. Normalisasi Float32 dan Penyusunan Tensor NCHW

Intensitas kanal RGB 8-bit dikonversi ke float32 pada rentang 0 sampai 1 melalui lookup table. Untuk suatu kanal c dengan nilai piksel I_c, normalisasi dinyatakan oleh Persamaan (3.3).

[[EQ:3.3|x_c = I_c / 255, dengan 0 <= I_c <= 255]]

Tensor disusun dalam format channel-first `[1, 3, 320, 320]`, sesuai kontrak model aktif. Buffer input langsung, array keluaran, dan lookup table disiapkan untuk dipakai ulang sehingga alokasi objek berulang selama inferensi dapat dikurangi. Pengaturan ini tidak dibaca sebagai bukti bahwa garbage collection tidak mungkin terjadi; tidak ada hasil profiling yang cukup untuk membuat klaim Zero-GC absolut.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_3_akuisisi_prapemrosesan.svg|14.0]]
[[CAPTION:Gambar 3.3 Alur akuisisi dan pra-pemrosesan citra]]

### 3.2.3 Perancangan Deteksi dan Segmentasi Vena

#### A. Inferensi YOLOv8n-seg FP32

Deteksi dan segmentasi vena dibangun dengan `YoloV8_320.tflite`, yaitu aset FP32 yang digunakan oleh `YoloDetector`. Secara konseptual, YOLOv8n-seg menghasilkan kandidat instance sehingga sistem memperoleh lokasi objek sekaligus mask, sesuai kebutuhan batas lumen yang tidak cukup diwakili oleh bbox saja. Interpreter TensorFlow Lite dikonfigurasi untuk CPU dengan empat thread pada konfigurasi default. Keberadaan dependensi delegate lain tidak berarti delegate tersebut menjadi jalur produksi.

Kontrak masukan adalah `[1, 3, 320, 320]` NCHW float32. Keluaran deteksi memiliki bentuk `[1, 37, 2100]`, yang memuat empat parameter bbox, satu confidence, dan 32 koefisien mask untuk setiap proposal. Keluaran kedua memiliki bentuk `[1, 32, 80, 80]` sebagai peta prototype. Arsitektur pelatihan atau rincian checkpoint tidak dijelaskan lebih jauh karena artefak tersebut bukan bagian bukti implementasi aplikasi. FP32 dipertahankan sebagai aset aktif pada laporan ini; perubahan kuantisasi bukan bagian pekerjaan dokumentasi ini.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_4_inferensi_yolov8seg.svg|14.0]]
[[CAPTION:Gambar 3.4 Kontrak inferensi YOLOv8-seg pada model aktif]]

#### B. Non-Maximum Suppression dan Cropped Mask Decoding 1:1

Setelah inferensi, proposal dengan confidence di bawah 0,35 dan bbox lebih kecil dari 12 piksel disaring. Proposal yang bertumpang tindih diseleksi memakai non-maximum suppression dengan ambang IoU 0,45. Untuk dua bbox A dan B, ukuran tumpang tindih dihitung melalui Persamaan (3.4).

[[EQ:3.4|IoU(A,B) = luas(A ∩ B) / luas(A ∪ B)]]

Mask mentah dibentuk dari kombinasi linear koefisien kandidat a_k dengan prototype P_k pada koordinat prototype, kemudian dilewatkan pada fungsi sigmoid seperti Persamaan (3.5).

[[EQ:3.5|M(x,y) = σ(Σ_(k=1)^32 a_k P_k(x,y)), dengan σ(z) = 1 / (1 + exp(-z))]]

Piksel mask dinyatakan foreground bila M lebih besar dari 0,45. Decoding dilakukan pada area crop bbox yang telah dipetakan sehingga ukuran bitmap mask mengikuti area objek, bukan peta prototype penuh yang diregangkan ke seluruh frame. Pendekatan cropped mask decoding 1:1 ini menjaga mask, bbox, dan overlay berada dalam ruang koordinat sumber yang sama. Kontur dapat dibentuk untuk presentasi, sedangkan geometri kedalaman menggunakan mask komponen utama sebagaimana dibahas pada Subbab 3.2.6.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_5_postprocessing_mask.svg|14.0]]
[[CAPTION:Gambar 3.5 Post-processing dan rekonstruksi mask terpotong]]

### 3.2.4 Perancangan Stabilisasi Temporal Vena

#### A. Anti-Blink Finite State Machine

Hasil inferensi tidak selalu tersedia pada setiap frame tampilan. Jika overlay dihapus setiap kali satu hasil hilang, pengguna dapat melihat kedipan atau lompatan yang mengurangi keterbacaan. `AntiBlinkStateMachine` menangani masalah tersebut dengan logika visibilitas konservatif, bukan dengan memprediksi perpindahan vena dari citra mentah. Empat keadaan yang digunakan adalah SEARCH, LOCKED, COAST, dan LOST.

Pada deteksi segar, sistem menyimpan hasil sebagai `lastFresh` dan memasuki LOCKED. Satu kehilangan setelah keadaan LOCKED membuat sistem memasuki COAST; hasil segar terakhir tetap dapat ditampilkan. Jika usia hasil terakhir melebihi 344 ms pada pembaruan berikutnya, sistem masuk LOST dan overlay tidak lagi ditampilkan. Deteksi segar berikutnya dapat mengakuisisi ulang target dan kembali ke LOCKED. Logika tersebut menjaga bahwa mask yang ditahan adalah hasil sebelumnya, bukan mask baru hasil prediksi.

[[TABLE:fsm]]

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_6_antiblink_fsm.svg|14.0]]
[[CAPTION:Gambar 3.6 Diagram state machine Anti-Blink]]

#### B. Confidence Hysteresis dan Mode Tracking

Confidence threshold detector sebesar 0,35 menentukan proposal mana yang memasuki tahap pascapemrosesan dan berbeda dari confidence hysteresis. Hysteresis menggunakan 0,55 untuk memulai track baru dan 0,40 untuk meneruskan track pada mode pemilihan alternatif. Kalman, EMA, dan Lucas–Kanade juga disediakan sebagai mode temporal yang berbeda. Mode default `MINIMAL_ANTIBLINK` tidak menjalankan semua metode tersebut bersamaan: kandidat dipilih dengan confidence tertinggi kemudian diproses oleh state machine.

Interpolasi visual 75 ms di `OverlayView` juga berbeda dari stabilisasi temporal. Interpolasi hanya menghaluskan perpindahan bbox pada layar ketika hasil segar tiba; ia tidak mengubah keluaran detector, tidak memperpanjang state COAST, dan tidak membentuk prediksi posisi. Pemisahan ini diperlukan agar mekanisme pengurangan kedipan tidak disalahartikan sebagai akurasi pelacakan gerak.

### 3.2.5 Perancangan Deteksi dan Pelacakan Jarum

#### A. Deteksi Ujung dan Poros Jarum

Blok deteksi jarum pada Gambar 3.1 digambar dengan garis putus-putus dan tanda bintang karena merupakan rancangan tahap lanjut. Tujuannya adalah memperoleh posisi ujung jarum dan orientasi poros sebagai masukan kalkulasi spasial terhadap lumen vena. Secara visual, jarum pada USG dapat tampak lemah, terputus, atau berubah karena sudut insidensi, artefak, dan kondisi jaringan. Oleh sebab itu, deteksi tidak cukup diposisikan sebagai perluasan langsung dari detector vena tanpa data dan evaluasi tersendiri.

Pengembangan modul ini memerlukan data citra jarum, anotasi tip dan shaft, serta definisi ground truth yang konsisten. Rekaman jarum dalam air atau media sederhana, apabila tersedia, belum mewakili kondisi penusukan pada jaringan dan pembuluh vena. Kandidat pendekatan dapat berupa model deteksi/segmentasi yang dilatih untuk struktur jarum atau metode geometri berbantuan citra; pilihan tersebut belum ditetapkan sebagai keputusan akhir. Disjoint pre-training hanya dapat diperlakukan sebagai alternatif riset jika bukti data dan evaluasinya tersedia.

#### B. Pelacakan Trayektori Spatiotemporal

Setelah tip dan shaft terdeteksi, rancangan pelacakan perlu mengasosiasikan objek antarframe, mempertahankan identitasnya, dan memperkirakan orientasi batang. Lintasan sementara diperlukan untuk membedakan perubahan posisi nyata dari kehilangan deteksi sesaat serta untuk menyediakan koordinat yang konsisten bagi modul geometri. Kebijakan asosiasi, model gerak, dan durasi penahanan belum dipilih sebagai konfigurasi produksi. Dengan demikian, parameter jalur jarum tidak disamakan dengan parameter Anti-Blink untuk vena.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_8_rancangan_jarum.svg|14.0]]
[[CAPTION:Gambar 3.7 Rancangan deteksi dan pelacakan jarum tahap lanjut]]

### 3.2.6 Perancangan Kalibrasi Kedalaman dan Kalkulasi Geometris

#### A. Ekstraksi Dinding Vena Berbasis Mask

Kalkulasi geometri dimulai dari mask biner hasil segmentasi. Foreground mask dikelompokkan dengan ketetanggaan-8 dan komponen terbesar dipilih agar speckle kecil tidak diperlakukan sebagai lumen. Ketetanggaan-8 pada tahap ini berbeda dari penggunaan kontur untuk presentasi: yang pertama bertujuan memilih komponen anatomis yang paling relevan, sedangkan yang kedua bertujuan menggambar batas. Komponen yang terlalu kecil ditolak sebagai geometri tidak valid.

Untuk titik foreground sebanyak N, koordinat pusat vertikal mask dihitung sebagai rata-rata koordinat y seperti Persamaan (3.6). Posisi dinding anterior dan posterior diambil dari koordinat y terkecil dan terbesar pada komponen utama setelah dipetakan ke ruang frame sumber. Bounding box tidak digunakan sebagai pengganti geometri dinding vena.

[[EQ:3.6|y_center = (1 / N) Σ_(i=1)^N y_i; y_anterior = min(y_i); y_posterior = max(y_i)]]

#### B. Kalibrasi Profil SM_T295_D20

Profil `SM_T295_D20` hanya berlaku bila sumber berukuran 1280 × 800 piksel. Profil ini menetapkan scan origin 56 piksel, scan bottom 416 piksel, garis kulit acuan 56 piksel, dan kedalaman scan 20 mm. Skala vertikal diperoleh melalui Persamaan (3.7); parameter tersebut menghasilkan sekitar 0,055556 mm/piksel.

[[EQ:3.7|s_y = D_scan / (y_bottom - y_origin) = 20 / (416 - 56) mm/piksel]]

Dengan garis kulit y_skin, kedalaman anterior, tengah, dan posterior dihitung melalui Persamaan (3.8). Variabel y menyatakan koordinat vertikal dalam piksel pada frame sumber dan hasil d berada dalam milimeter.

[[EQ:3.8|d_anterior = (y_anterior - y_skin)s_y; d_center = (y_center - y_skin)s_y; d_posterior = (y_posterior - y_skin)s_y]]

Jika resolusi sumber tidak cocok dengan profil atau geometri mask tidak valid, nilai kedalaman harus dianggap tidak tersedia dan antarmuka menampilkan `--`. Persamaan ini adalah konversi berbasis profil tampilan; persamaan tersebut belum merupakan bukti akurasi terhadap phantom, kaliper, maupun ground truth fisik independen.

[[FIGURE:reports/progress_report_revision/figures/Gambar_3_7_geometri_kedalaman.svg|14.0]]
[[CAPTION:Gambar 3.8 Geometri mask dan kalibrasi kedalaman vena]]

#### C. Rancangan Estimasi Kedalaman dan Sudut Inklinasi Jarum

Jika koordinat tip jarum (x_t, y_t) dan titik poros (x_s, y_s) tersedia di masa depan, sudut proyeksi dua dimensi dapat dihitung dengan Persamaan (3.9). Kedalaman tip kemudian dapat dihitung menggunakan skala profil yang sesuai. Nilai itu perlu dibandingkan dengan dinding anterior, tengah, dan posterior lumen untuk menyusun informasi spasial terhadap target.

[[EQ:3.9|θ_2D = atan2(y_t - y_s, x_t - x_s); d_tip = (y_t - y_skin)s_y]]

Sudut ini adalah sudut proyeksi pada bidang citra, bukan otomatis sudut aktual batang jarum dalam ruang tiga dimensi atau sudut lintasan klinis. Karena tip, shaft, dan asosiasinya belum diproduksi, Persamaan (3.9) merupakan rancangan geometris dan belum menghasilkan keluaran aplikasi.

### 3.2.7 Perancangan Output dan Visualisasi Sistem

#### A. OverlayView dan Interpolasi Visual

`OverlayView` menyajikan bbox, mask/contour lumen, reticle pusat, label confidence, dan kedalaman bila nilai tersedia. Tampilan menggunakan callback `Choreographer` sehingga penggambaran dapat mengikuti siklus vsync perangkat. Label `60 Hz` pada diagram menunjuk konteks pembaruan tampilan tersebut dan tidak menyatakan bahwa source frame, inferensi, atau fresh detection semuanya berjalan pada 60 FPS. Laju sumber frame, laju inferensi, pembaruan deteksi segar, dan refresh tampilan adalah besaran yang berbeda.

Ketika snapshot Anti-Blink LOCKED atau COAST memiliki hasil yang dapat ditampilkan, overlay menjaga representasi `lastFresh`; pada LOST, tampilan dan informasi kedalaman dibersihkan. Interpolasi visual berlangsung 75 ms untuk perubahan bbox pada hasil segar dan dikoreksi dengan snap ketika perubahan besar melebihi 110 piksel. Pengaturan ini bertujuan menjaga persepsi gerak overlay tanpa mengubah mask otoritatif atau status state machine.

#### B. Informasi Kedalaman, Sudut, dan HUD

HUD menampilkan status sistem, confidence, dan nilai kedalaman vena dalam milimeter apabila profil serta mask valid. Ketika kedalaman tidak valid, aplikasi tidak melakukan substitusi nilai; label ditampilkan sebagai `--`. Informasi mengenai sudut vena dan jarum, kedalaman ujung jarum, serta lintasan jarum tetap dikategorikan sebagai keluaran rancangan tahap lanjut. Dengan pembatasan tersebut, antarmuka tidak memberi kesan bahwa sistem telah memberikan panduan penusukan atau penilaian klinis otomatis.

### 3.2.8 Rancangan Pengujian dan Validasi Sistem

Rancangan pengujian dibagi menurut modul agar kegagalan dapat ditelusuri dari sumber frame hingga visualisasi. Hasil dan analisis kuantitatif tetap ditempatkan pada BAB 4; subbab ini mendefinisikan tujuan, metrik, metode, dan status bukti. Replay pada perangkat target memberi bukti untuk alur yang terkontrol, tetapi tidak menggantikan pengujian akuisisi live, akurasi fisik, atau evaluasi klinis.

[[TABLE:validation]]

Uji akuisisi live perlu memeriksa integritas frame dan ketiadaan umpan balik overlay. Uji pra-pemrosesan memeriksa pemetaan ROI dan pemulihan koordinat, sedangkan uji segmentasi perlu membandingkan mask dengan anotasi yang sesuai bila tersedia. Uji temporal mencatat transisi state, durasi COAST, kekonsistenan bbox–mask, dan penghapusan nilai kedalaman setelah LOST. Kalibrasi fisik memerlukan phantom atau acuan independen sehingga MAE/RMSE dapat dihitung; metrik tersebut belum diisi hanya dari konversi profil. Untuk jarum, ketersediaan data teranotasi menjadi prasyarat sebelum metrik tip, shaft, lintasan, kedalaman, atau sudut diinterpretasikan.

### 3.2.9 Tahapan Implementasi dan Pengembangan Sistem

Tahap I adalah implementasi subsistem vena: akuisisi frame, ROI dan tensor, inferensi segmentasi, pascapemrosesan mask, Anti-Blink FSM, estimasi kedalaman berbasis profil, serta overlay telah tersedia sebagai arah kerja aplikasi. Tahap II adalah penyempurnaan dan validasi subsistem vena, terutama uji live acquisition, stabilitas temporal terhadap sumber yang beragam, evaluasi segmentasi dengan anotasi, dan validasi kalibrasi fisik terhadap acuan independen.

Tahap III merupakan pengembangan subsistem jarum, meliputi akuisisi data yang relevan, anotasi, deteksi tip dan shaft, asosiasi spatiotemporal, serta evaluasi kedalaman dan sudut. Tahap IV mengintegrasikan geometri vena dan jarum, kemudian menguji hubungan spasial dan keluaran antarmuka secara menyeluruh. Urutan tersebut menempatkan jarum setelah subsistem vena memiliki dasar segmentasi, temporal, dan skala yang dapat dievaluasi, sehingga tidak menyamakan rancangan dengan fungsi yang telah tersedia.
