# BAB 4
# EKSPERIMEN DAN ANALISIS

Bab ini menyajikan bukti eksperimen yang tersedia untuk progres subsistem vena. Evaluasi mencakup kesesuaian pipeline segmentasi pada Android, perilaku inference replay, perbandingan model FP32 pada replay bersih, stabilisasi temporal, serta estimasi kedalaman berbasis profil. Hasil tidak dimaksudkan sebagai validasi klinis atau bukti deteksi jarum. Dengan ruang lingkup tersebut, setiap angka selalu disertai sumber data, konfigurasi, dan batas interpretasinya.

## PARAMETER EKSPERIMEN

### 4.1.1 Parameter Pra-pemrosesan Citra

Masukan model dibentuk dari ROI tengah-atas pada frame sumber. ROI memiliki rasio lebar 0,60, rasio tinggi 0,45, dan offset atas 0,07 terhadap dimensi frame. Area tersebut di-letterbox ke 320 × 320 piksel agar rasio bentuk lumen tidak berubah, kemudian nilai RGB dinormalisasi menjadi float32 dalam rentang 0 sampai 1 dan disusun ke NCHW. Parameter ini merupakan konfigurasi pipeline yang diverifikasi; bukan hasil optimasi adaptif terhadap setiap frame.

[[TABLE:preprocess]]

RML-BF dan CLAHE disebut pada batasan dan tujuan BAB 1, tetapi tidak dipanggil pada jalur produksi yang dievaluasi pada bab ini. Tidak tersedia percobaan terukur untuk membandingkan kedua metode tersebut terhadap pipeline aktif. Oleh sebab itu, BAB ini tidak memberikan klaim peningkatan kontras atau penurunan speckle akibat RML-BF maupun CLAHE.

### 4.1.2 Parameter Model Segmentasi Vena

Model aktif adalah YoloV8_320.tflite dengan keluaran segmentasi instance. Tensor masukan berukuran [1, 3, 320, 320]. Tensor keluaran deteksi [1, 37, 2100] terdiri dari empat parameter bbox, satu confidence, dan 32 koefisien mask untuk setiap proposal; keluaran prototype mask berukuran [1, 32, 80, 80]. Bukti konfigurasi pelatihan seperti ukuran batch, epoch, optimizer, augmentation, split train/validation/test, dan kurva loss tidak tersedia pada workspace aplikasi. Parameter tersebut tidak direkonstruksi dari asumsi framework.

[[TABLE:model]]

### 4.1.3 Parameter Inferensi dan Post-processing

Interpreter TensorFlow Lite menjalankan model FP32 pada CPU dengan empat thread. Konfigurasi akhir menetapkan XNNPACK nonaktif; GPU dan NNAPI bukan jalur produksi yang digunakan. Kandidat dengan confidence minimal 0,35 diproses dengan NMS IoU 0,45, threshold mask 0,45, serta ukuran bbox minimum 12 piksel. Mask didekode pada daerah crop kandidat dan dipetakan kembali ke koordinat frame sumber sehingga mask tidak diperlakukan sebagai citra 80 × 80 yang diregangkan ke seluruh layar.

[[TABLE:inference]]

### 4.1.4 Parameter Stabilisasi Temporal

Pengembangan historis memuat EMA, Kalman filter, dan Lucas–Kanade sebagai mode alternatif. Konfigurasi yang digunakan untuk service final adalah MINIMAL_ANTIBLINK. Pada konfigurasi ini, detector memilih kandidat confidence tertinggi dan Anti-Blink Finite State Machine mengelola state SEARCH, LOCKED, COAST, dan LOST. Hysteresis 0,55/0,40 berada pada jalur pemilihan alternatif; nilainya tidak digunakan bersama FSM minimal pada setiap inference. Interpolasi 75 ms berada di lapisan OverlayView dan tidak mengubah koordinat detector.

[[TABLE:temporal_params]]

### 4.1.5 Parameter Kalibrasi Kedalaman

Profil SM_T295_D20 digunakan bila geometri sumber cocok dengan 1280 × 800 piksel. Garis scan awal dan garis kulit acuan bernilai y = 56 piksel, batas bawah scan y = 416 piksel, dan kedalaman scan 20 mm. Dengan demikian skala vertikal adalah 20/(416−56) = 0,055556 mm/piksel. Dinding anterior, pusat mask, dan dinding posterior kemudian dikonversi dengan skala ini. Nilai akan dianggap invalid apabila profil atau geometri mask tidak valid.

[[TABLE:calibration]]

### 4.1.6 Metrik Evaluasi

Metrik pada bab ini dipisahkan berdasarkan jenis bukti. Pada replay model, precision dan recall dihitung terhadap referensi target pada video yang sama; metrik itu tidak disebut sebagai mAP atau IoU mask karena tidak ada ground truth mask per piksel. F1 dapat diturunkan dari precision P dan recall R seperti Persamaan (4.1), tetapi tidak dipakai untuk menyatakan generalisasi dataset.

[[EQ:4.1|F1 = 2PR / (P + R)]]

Fresh inference FPS memakai jumlah hasil segar N dibagi durasi sesi T dalam detik seperti Persamaan (4.2). Besaran ini berbeda dari refresh tampilan dan juga tidak dihitung sebagai kebalikan median latency.

[[EQ:4.2|FPS_fresh = N / T]]

Untuk validasi kedalaman fisik yang akan datang, galat pada titik referensi yang sama dinyatakan oleh Persamaan (4.3), dan MAE oleh Persamaan (4.4). Kedua metrik belum dihitung karena tidak ada kedalaman acuan independen pada data saat ini.

[[EQ:4.3|e_i = d_pred,i − d_ref,i]]
[[EQ:4.4|MAE = (1 / n) Σ_(i=1)^n |e_i|]]

[[TABLE:metric_status]]

## KARAKTERISTIK DATA

### 4.2.1 Dataset Citra Ultrasonografi Vena

Workspace aplikasi tidak memuat paket dataset pelatihan, anotasi mask, pembagian train/validation/test, atau log pelatihan yang dapat digunakan untuk menghitung metrik supervised secara menyeluruh. Oleh karena itu, karakteristik dataset pelatihan—termasuk jumlah subjek, variasi kedalaman, dan potensi kebocoran antarframe pada split—belum dapat dideskripsikan secara kuantitatif. Fakta ini membatasi evaluasi pada data replay yang memang tersedia, bukan pada klaim kualitas model untuk populasi baru.

### 4.2.2 Dataset Pengujian Video

Replay bersih yang digunakan pada perbandingan model berasal dari video MP4 pada direktori Subjek_1 dengan 199 frame, resolusi 1080 × 632 piksel, 24 fps, dan durasi 8,29 detik. Referensi internal video menandai 111 frame target valid dan 88 frame target tidak valid. Karena frame bertetangga berasal dari satu urutan video, hasilnya terutama menguji kontinuitas pada urutan tersebut dan tidak setara dengan evaluasi test set independen.

[[FIGURE:reports/bab4_progress_report/figures/Gambar_4_1_contoh_input_replay.png|11.5]]
[[CAPTION:Gambar 4.1 Contoh frame sumber pada replay sebelum inferensi]]

Gambar 4.1 merupakan sampel bitmap sumber sebelum inference dan bukan tangkapan layar overlay. Pemisahan sumber frame dan presentasi diperlukan karena pengujian awal berbasis MediaProjection memperlihatkan risiko piksel overlay aplikasi kembali tertangkap sebagai masukan model. Pada pengujian direct replay dan long-run, jumlah hasil inference jauh lebih kecil daripada jumlah frame video karena model memproses frame terbaru yang tersedia, bukan seluruh frame pada frekuensi video.

### 4.2.3 Data Pengujian Kalibrasi Kedalaman

Data geometri yang tersedia berasal dari mask hasil segmentasi dan profil citra 1280 × 800 D:20 mm. Data tersebut cukup untuk memeriksa apakah perhitungan dinding anterior, pusat, dan posterior mengikuti profil yang ditetapkan. Sebaliknya, berkas depth_physical_experiment.csv tidak memiliki baris pengukuran dengan phantom, kaliper, ataupun acuan fisik lain. Dengan demikian, data ini belum dapat digunakan untuk menilai galat kedalaman fisik.

### 4.2.4 Data Pendahuluan Citra Jarum

BAB 1 mencatat adanya citra pendahuluan jarum yang dicelupkan dalam air. Metadata jumlah citra, anotasi tip/shaft, kondisi media, dan hasil uji detector jarum tidak tersedia sebagai artefak evaluasi yang dapat direproduksi. Citra jarum dalam air juga tidak merepresentasikan penusukan pada jaringan dan vena. Oleh sebab itu, data tersebut hanya menjadi indikasi kebutuhan akuisisi dan anotasi tahap berikutnya, bukan dataset pengujian modul jarum.

## TEMPAT UJICOBA

Tempat fisik seluruh eksperimen tidak dicatat secara konsisten oleh artefak yang tersedia. Pengembangan aplikasi berlangsung pada workspace proyek, sedangkan bukti device menunjukkan pengujian dilakukan pada tablet SM-T295 fisik melalui ADB. Laporan tidak menyediakan dasar untuk menyatakan seluruh proses berlangsung pada laboratorium tertentu atau pada lingkungan klinis. Tabel lokasi pada bab ini karena itu membedakan lokasi yang dapat diidentifikasi dari lokasi yang belum terdokumentasi.

[[TABLE:place]]

## WAKTU UJICOBA

Kronologi disusun dari tanggal yang dicantumkan eksplisit dalam laporan eksperimen, bukan dari tanggal modifikasi file. Audit teknis awal tercatat 29 Oktober 2026, profiling Android 30 Oktober 2026, dan validasi perangkat/replay serta validasi temporal tercatat 30 November 2026. Waktu pelatihan model, pengambilan video sumber, dan akuisisi jarum tidak dapat ditetapkan secara andal dari bukti yang ada.

[[TABLE:timeline]]

## SPESIFIKASI PERALATAN UJICOBA

### 4.5.1 Perangkat Keras

Perangkat target yang terdokumentasi adalah Samsung Galaxy Tab A 8.0 LTE SM-T295 dengan Snapdragon 429 dan Android 11. Tablet menjalankan inferensi serta presentasi overlay. Sumber tampilan USG disebut sebagai transduser wireless SonoStar; frekuensi probe, tipe model, dan protokol komunikasi tidak dicantumkan sebagai parameter pengujian aplikasi. Spesifikasi komputer pelatihan/pengembangan dan alat fisik kalibrasi tidak dimasukkan karena tidak ada metadata yang terverifikasi.

[[TABLE:hardware]]

### 4.5.2 Perangkat Lunak

Aplikasi menggunakan Java dengan kompatibilitas Java 8, TensorFlow Lite 2.14.0, TensorFlow Lite Support 0.4.4, dan OpenCV 4.9.0 sesuai berkas build. OpenCV tersedia untuk eksperimen terkait LK, bukan bukti bahwa mode produksi memakai optical flow. Python dan Matplotlib dipakai hanya untuk analisis ulang data pada laporan ini; versinya bukan konfigurasi runtime Android dan tidak dijadikan variabel eksperimen perangkat.

[[TABLE:software]]

## HASIL EKSPERIMEN

### 4.6.1 Eksperimen Pra-pemrosesan Citra

Pengujian yang dapat diverifikasi pada tahap pra-pemrosesan adalah keterhubungan pipeline dari sumber frame, ROI tetap, letterbox 320 × 320, normalisasi NCHW, hingga pemetaan kembali hasil deteksi. Sampel bitmap sebelum inference menunjukkan bahwa jalur replay dapat memberi input yang tidak mengandung bbox, mask, atau HUD aplikasi. Hasil ini mendukung penggunaan RecordedVideoFrameSource untuk evaluasi replay terkontrol. Tidak tersedia data eksperimen kuantitatif untuk membandingkan ROI alternatif maupun enhancement RML-BF/CLAHE.

### 4.6.2 Eksperimen Deteksi dan Segmentasi Vena

Perbandingan baseline YoloV8_320.tflite dan kandidat YoloV8_320_clean_hardneg_fp32.tflite dilakukan pada 199 frame replay bersih dengan referensi target yang sama. Kedua model memperoleh 111 true positive dan tidak memiliki false negative pada 111 frame referensi target valid. Perbedaan utama terdapat pada frame target tidak valid: baseline menghasilkan enam false positive, sedangkan kandidat hard-negative menghasilkan 48 false positive. Precision baseline adalah 94,87%, lebih tinggi daripada kandidat 69,81%; recall keduanya 100,00% dalam ruang lingkup replay tersebut.

[[FIGURE:reports/bab4_progress_report/figures/Gambar_4_2_perbandingan_model_replay.png|14.0]]
[[CAPTION:Gambar 4.2 Perbandingan baseline FP32 dan kandidat hard-negative pada replay bersih (N=199)]]

Rata-rata galat centroid baseline pada true positive sebesar 0,708 piksel, sedangkan kandidat 2,748 piksel. Baseline juga memiliki latency pipeline rata-rata 324,958 ms dibanding kandidat 350,749 ms pada data yang sama. Dengan kombinasi false positive lebih rendah dan latency lebih kecil, baseline dipertahankan sebagai aset FP32 aktif. Hasil ini tidak dapat dibaca sebagai mAP, Dice, ataupun akurasi segmentasi per piksel karena referensi replay tidak menyediakan ground truth mask.

### 4.6.3 Eksperimen Implementasi Model pada Android

Direct replay pada SM-T295 membuktikan model FP32 dapat dieksekusi pada perangkat target melalui RecordedVideoFrameSource. Sesi berdurasi 641,977 detik menghasilkan 1.525 inference segar. Median inference 340,372 ms, p95 561,324 ms dari CSV event, dan throughput fresh tercatat 2,375 FPS pada ringkasan sesi. Suhu baterai akhir 31,3 °C dan thermal status 0 tercatat, tetapi checkpoint memori tidak tersedia dan sesi ini tidak dapat membuktikan kestabilan temporal karena permukaan replay RAW tidak mengeluarkan state FSM.

[[TABLE:direct_replay]]

### 4.6.4 Eksperimen Optimasi dan Kuantisasi Model

Benchmark konfigurasi sebelumnya memperlihatkan bahwa konfigurasi FP32 dengan empat thread dan XNNPACK nonaktif memiliki median pipeline 316,88 ms serta throughput aktual 3,09 FPS dalam benchmark yang tercatat. Nilai tersebut merupakan kondisi benchmark tersendiri dan tidak digabung dengan hasil long-run lain. Konfigurasi aktif tetap memakai CPU empat thread serta XNNPACK nonaktif karena tidak mengubah aset model dan memiliki keluaran yang sama pada benchmark pembanding.

[[TABLE:optimization]]

Konversi full-integer INT8 tidak menghasilkan kandidat yang dapat dideploy karena pemeriksaan skala kuantisasi pada operator CONCATENATION gagal. Artefak float16 atau dynamic-range yang mungkin terbentuk bukan pengganti model INT8 penuh. FP32 dipertahankan bukan karena INT8 telah terbukti tidak akurat, melainkan karena tidak ada kandidat full-integer yang valid dan belum ada evaluasi terkontrol yang memenuhi syarat deployment.

### 4.6.5 Eksperimen Awal Stabilisasi Temporal

Eksperimen historis membandingkan RAW YOLO, EMA, Lucas–Kanade, dan Kalman. Hasil historis menunjukkan setiap pendekatan memiliki trade-off antara jitter, drift, dan overlay lama. Karena konfigurasi dan sumbernya tidak identik dengan validasi produksi akhir, angka tersebut digunakan untuk menjelaskan proses pemilihan metode, bukan untuk menyimpulkan hubungan sebab-akibat terhadap kinerja long-run.

[[TABLE:temporal_history]]

Kelemahan penting pengujian awal berbasis MediaProjection adalah self-overlay feedback: piksel overlay dapat muncul pada bitmap masukan. Penggunaan replay bersih mengisolasi sumber video dari presentasi dan memungkinkan hasil detector ditafsirkan tanpa umpan balik tersebut. Pergeseran ini mengubah metodologi evaluasi, sehingga hasil sebelum dan sesudahnya tidak digabung sebagai satu metrik tunggal.

### 4.6.6 Eksperimen Anti-Blink State Machine

FSM minimal dirancang untuk menahan hasil deteksi segar ketika terjadi miss sementara, tanpa memprediksi lokasi baru. Pada percobaan durasi COAST di replay bersih, 1,0× interval median menghasilkan 344 ms setelah pembulatan. Nilai 1,0× dan 1,5× sama-sama memiliki total ghost 3.061,796 ms dalam referensi replay, sedangkan 2,0× meningkatkan total ghost menjadi 4.157,588 ms. Oleh karena itu 344 ms dipilih karena tidak memperbesar anggaran penahanan dibanding kandidat yang lebih panjang.

[[FIGURE:reports/bab4_progress_report/figures/Gambar_4_4_perbandingan_durasi_coast.png|13.0]]
[[CAPTION:Gambar 4.3 Perbandingan total ghost untuk kandidat durasi COAST pada replay referensi]]

Nilai zero false blink pada percobaan kandidat coast hanya berlaku terhadap referensi replay tersebut. Pada validasi long-run, event COAST→LOST dan LOST→LOCKED tidak diberi label target-valid oleh reviewer independen. Oleh sebab itu, hasil coast tidak dipakai untuk mengklaim hilangnya blink pada kondisi klinis atau semua video USG.

### 4.6.7 Pengujian Performa dan Stabilitas Jangka Panjang

Pipeline temporal berjalan selama 631,788 detik dengan 1.700 event inference pada SM-T295. Statistik interval hasil segar dihitung dari 1.699 interval setelah interval pertama: mean 371,225 ms, p50 367,512 ms, p95 385,321 ms, dan maksimum 751,273 ms. Kolom inference_ms sendiri memiliki mean 340,379 ms, p50 336,816 ms, p95 350,344 ms, dan maksimum 708,655 ms. Perbedaan ini mencerminkan definisi interval antarcompletion dan durasi inference, sehingga keduanya tidak dipertukarkan.

[[FIGURE:reports/bab4_progress_report/figures/Gambar_4_3_latensi_dan_state_long_run.png|14.0]]
[[CAPTION:Gambar 4.4 Distribusi latensi inference dan state pada long-run temporal (N=1.700)]]

State setelah inference terdiri dari SEARCH 47, LOCKED 629, COAST 77, dan LOST 947. Terdapat 77 transisi LOCKED→COAST, 20 COAST→LOCKED, 57 COAST→LOST, dan 56 LOST→LOCKED. Tidak ada mismatch bbox–mask pada baris state yang tersimpan dan tidak ada nilai kedalaman numerik setelah LOST. Temuan ini mendukung konsistensi pembaruan state, mask, dan kedalaman pada telemetry. Namun, karena video sumber untuk review visual yang andal tidak tersedia, 57 dan 56 event tersebut tetap berstatus ambigu, bukan otomatis false blink atau true reacquisition.

[[TABLE:long_run]]

### 4.6.8 Eksperimen Estimasi Kedalaman Vena

Perubahan utama metode kedalaman adalah penggunaan geometri mask, bukan pusat bbox, untuk mengambil dinding anterior, pusat, dan dinding posterior. Profil SM_T295_D20 memberikan skala tetap 0,055556 mm/piksel pada geometri sumber tertentu. Saat profil tidak cocok atau mask tidak valid, sistem menolak nilai kedalaman dan menampilkan tanda tidak tersedia. Perilaku tersebut mencegah label numerik tetap muncul ketika target berada pada LOST.

Pengujian yang tersedia membuktikan konsistensi konfigurasi dan penanganan invalid, bukan akurasi fisik. Tidak ada reference_depth_mm, phantom, ataupun kaliper pada data pengujian fisik sehingga MAE, RMSE, bias, dan repeatability tidak dihitung. Nilai kedalaman pada aplikasi harus dibaca sebagai estimasi geometris terkalibrasi yang masih memerlukan pembandingan independen.

### 4.6.9 Pengujian Visualisasi Aplikasi

Overlay menampilkan bbox, mask/contour, reticle, confidence, dan kedalaman bila valid. Pada FSM minimal, LOCKED dan COAST mempertahankan keluaran visual yang sama; HUD dapat menampilkan state, tetapi tidak dijadikan indikator kebenaran posisi. Interpolasi 75 ms hanya menghaluskan perpindahan tampilan dan memakai snap pada koreksi besar. Eksperimen display mencatat rata-rata langkah tampilan 1,052 piksel untuk 75 ms pada dataset perbandingan, tanpa perubahan koordinat detector.

Perekaman layar untuk klasifikasi visual long-run tidak dapat digunakan karena artefaknya hampir kosong. Karena itu, BAB ini tidak menampilkan screenshot tiruan atau menyatakan bahwa ghost overlay telah dinilai sempurna secara visual. Bukti yang ada dibatasi pada sampel input replay serta telemetry sinkronisasi.

### 4.6.10 Eksperimen Pendahuluan Citra Jarum

Akuisisi pendahuluan jarum dalam air memberi indikasi bahwa objek jarum dapat tampak pada citra USG, tetapi belum menampilkan hubungan tip jarum dengan vena pada jaringan. Tidak tersedia detector jarum aktif, label tip/shaft, tracking, kedalaman tip, atau hasil sudut. Oleh sebab itu, tidak ada precision, tracking error, error kedalaman, atau error sudut yang dilaporkan untuk modul jarum.

## ANALISIS HASIL EKSPERIMEN

### 4.7.1 Analisis Kinerja Deteksi dan Segmentasi Vena

Pada replay bersih, baseline mempertahankan seluruh 111 detection pada interval target-valid referensi dan hanya menghasilkan enam false positive pada 88 frame target-invalid. Kandidat hard-negative mempertahankan recall yang sama tetapi false positive meningkat menjadi 48. Keputusan mempertahankan baseline karenanya berasal dari kondisi pembanding yang sama, bukan hanya dari confidence rata-rata. Akan tetapi, satu video replay dengan frame bertetangga tidak cukup untuk menyatakan generalisasi ke variasi subjek, kualitas probe, kedalaman, dan kondisi klinis lain.

### 4.7.2 Analisis Kinerja Inferensi pada Perangkat Android

Fresh throughput 2,375 FPS pada direct replay dan interval fresh p50 367,512 ms pada long-run menunjukkan bahwa pembaruan hasil model berlangsung jauh di bawah refresh tampilan. Sistem masih layak memperlihatkan informasi bantuan secara on-device dalam konfigurasi yang diuji, tetapi tidak boleh disebut inference 60 FPS. Variasi p95 dan maksimum pada direct replay menunjukkan adanya variasi waktu yang perlu dipertimbangkan pada penggunaan lebih lama. Thermal status akhir bernilai 0 tidak cukup untuk menyimpulkan tidak adanya throttling tanpa trace frekuensi dan telemetry memori.

### 4.7.3 Analisis Stabilitas Temporal

FSM minimal memberi batas yang eksplisit: satu miss tidak langsung menghapus target, tetapi hasil lama tidak dipertahankan tanpa batas setelah 344 ms. Dengan demikian mekanisme ini lebih konservatif daripada prediksi gerak. Telemetry membuktikan overlay dan kedalaman dibersihkan bersama ketika LOST pada baris yang direkam. Sebaliknya, telemetry tidak mengetahui apakah target benar-benar masih ada di citra; stabilitas overlay tidak otomatis berarti segmentasi benar. Penilaian independen atas 113 event yang masih UNREVIEWED diperlukan sebelum menghitung false-blink rate, ghost duration klinis, atau claim keberhasilan visual.

### 4.7.4 Analisis Estimasi Kedalaman Vena

Mask menyediakan batas anatomi yang lebih bermakna daripada pusat bbox karena anterior, pusat, dan posterior lumen dapat dibedakan. Namun kedalaman d = (y−y_skin)s_y sensitif terhadap dua asumsi: posisi garis kulit dan skala s_y. Dengan s_y = 0,055556 mm/piksel, pergeseran satu piksel pada posisi mask atau skin reference mengubah estimasi sekitar 0,055556 mm; pergeseran 10 piksel mengubahnya sekitar 0,556 mm. Analisis sensitivitas tersebut adalah konsekuensi matematis profil, bukan pengukuran galat fisik. Perubahan resolusi atau posisi garis kulit dapat membuat profil tidak lagi berlaku.

### 4.7.5 Analisis Perbandingan dengan Penelitian Terkait

Kajian pada BAB 2 menunjukkan bahwa penelitian terkait menggunakan objek, dataset, sensor, dan metrik yang beragam. Penelitian ini berfokus pada integrasi segmentasi instance FP32 pada Android, pemisahan input replay dari overlay, stabilisasi presentasi konservatif, dan estimasi geometri vena berbasis mask. Angka precision replay atau latency SM-T295 tidak dibandingkan langsung dengan angka akurasi penelitian lain karena protokol, data, dan definisi metrik berbeda. Deteksi jarum dan validasi klinis juga belum menjadi keluaran penelitian saat ini.

### 4.7.6 Analisis Ketercapaian Tujuan Penelitian

[[TABLE:objectives]]

### 4.7.7 Keterbatasan dan Rencana Pengembangan

Keterbatasan utama adalah tidak tersedianya dataset pelatihan dan ground truth mask pada workspace, referensi replay yang terbatas pada satu video, perbedaan kondisi replay dan akuisisi live, ketiadaan review temporal independen, serta ketiadaan acuan kedalaman fisik. Performa CPU juga membatasi frekuensi pembaruan hasil model. Pengembangan berikutnya perlu mengumpulkan data vena dan jarum dengan anotasi yang sesuai, memvalidasi profil kedalaman pada phantom/acuan independen, memperoleh bukti visual temporal yang dapat direview, dan mengevaluasi tip/shaft serta geometri jarum sebelum output sudut atau kedalaman jarum diinterpretasikan.
