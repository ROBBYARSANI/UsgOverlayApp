# BAB 3
# DESAIN SISTEM

Bab ini menguraikan desain dan perancangan sistem deteksi kedalaman jarum pada pembuluh vena berbasis citra ultrasonografi (USG) B-mode yang diimplementasikan pada perangkat *mobile edge* Android (`UsgAndroidApp`). Pembahasan mencakup deskripsi solusi menyeluruh, perancangan arsitektur sistem beserta rincian tiap modul—dengan pemisahan yang tegas antara modul yang telah diimplementasikan serta tervalidasi pada perangkat fisik Samsung Galaxy Tab A 8.0 (`SM-T295`) dan rancangan modul integrasi deteksi jarum tahap lanjutan—teknik pengumpulan data, variabel konfigurasi produksi, serta rancangan pengujian dan analisis data.

---

## 3.1 DESKRIPSI SOLUSI

Sistem yang dirancang dalam proyek akhir ini merupakan aplikasi *assistive visual guidance* berbasis Android yang beroperasi secara *real-time* di atas citra ultrasonografi B-mode dari probe USG *wireless* SonoStar. Solusi ini dikembangkan untuk menjembatani kesenjangan kognitif antara tampilan citra USG dua dimensi (2D) yang dipenuhi *speckle noise* dan eksekusi tindakan *venipuncture* dalam ruang tiga dimensi (3D), sekaligus mengatasi kendala teknis eksekusi *deep learning* pada perangkat Android kelas menengah (Qualcomm Snapdragon 429, 4× ARM Cortex-A53).

Arsitektur solusi disusun ke dalam lima blok fungsional yang saling terintegrasi dari tahap akuisisi hingga visualisasi:
1. **Akuisisi *Frame* Terisolasi dan Pra-pemrosesan Citra *Edge* (`FrameSource` & `YoloDetector`) — *Terimplementasi*:**  
   Pengambilan citra dipisahkan melalui antarmuka `FrameSource` agar sistem mendukung akuisisi layar langsung (`MediaProjectionFrameSource`) pada mode penggunaan klinis maupun pembacaan video murni berbasis *decoder* (`RecordedVideoFrameSource`) pada mode pengujian deterministik untuk menghilangkan risiko *self-overlay feedback*. Pra-pemrosesan dilakukan secara ringan tanpa alokasi memori berulang (*Zero-GC*) melalui *Smart ROI Cropping*, *Letterbox Resizing* $320 \times 320$, dan normalisasi tensor Float32 NCHW.
2. **Deteksi dan Segmentasi Lumen Vena Berbasis YOLOv8n-seg (`YoloDetector`) — *Terimplementasi*:**  
   Model *single-stage instance segmentation* `YoloV8_320.tflite` (FP32, $320 \times 320$, 3.263.811 parameter) dijalankan secara lokal menggunakan TensorFlow Lite. Model menghasilkan *bounding box*, skor kepercayaan (*confidence score*), dan 32 peta prototipe *mask* secara simultan, diikuti *Non-Maximum Suppression* (NMS) dan *Cropped Mask Decoding* 1:1 untuk merekonstruksi batas dinding lumen vena secara proporsional.
3. **Stabilisasi Temporal Vena *Accuracy-First* dan *Anti-Blinking* (`AntiBlinkStateMachine` & `VeinKalmanTracker`) — *Terimplementasi*:**  
   Untuk mengatasi kesenjangan antara laju inferensi CPU (~340–420 ms per siklus) dan *refresh rate* layar 60 Hz serta mencegah kedipan visual akibat *single-frame miss*, sistem memposisikan keluaran YOLOv8 sebagai satu-satunya otoritas target. Konfigurasi produksi menerapkan `MINIMAL_ANTIBLINK` (4 *state*: `SEARCH`, `LOCKED`, `COAST` 344 ms, `LOST`) dipadukan dengan *Confidence Hysteresis* (`0,55` inisialisasi / `0,40` kelanjutan), serta menyediakan mode pembanding teruji (`RAW`, `EMA`, `LK_EXPERIMENTAL`, dan *Bounded Kalman Filter* 8-state *decoupled* 1D).
4. **Deteksi dan Pelacakan Jarum (*Needle Tip & Trajectory Tracking*) — *Rancangan Tahap Lanjutan*:**  
   Dirancang beroperasi secara paralel terhadap modul segmentasi vena dengan menerima masukan yang sama dari tahap pra-pemrosesan citra *edge*. Modul ini bertugas mendeteksi koordinat ujung dan poros jarum serta melacak trayektorinya secara *spatiotemporal* pada rangkaian *frame* USG untuk melengkapi panduan penusukan.
5. **Kalibrasi Kedalaman Fisik, Kalkulasi Geometris, dan *Transparent Overlay* 60 Hz (`DepthCalibration` & `OverlayView`) — *Kalibrasi Vena & Overlay Terimplementasi; Sudut Jarum Tahap Lanjutan*:**  
   Geometri dinding anterior, pusat, dan posterior lumen vena diekstrak dari komponen terhubung terbesar (*8-connectivity*) pada *mask* segmentasi, kemudian dikonversi ke satuan milimeter menggunakan profil kalibrasi fisik eksplisit `SM_T295_D20` (`D:20mm`). Pada tahap integrasi jarum, skala kalibrasi yang sama digunakan untuk menghitung kedalaman ujung jarum dan sudut inklinasi penusukan ($\theta$). Hasil visualisasi dirender pada kanvas transparan tembus sentuhan (`FLAG_NOT_TOUCHABLE`) dengan interpolasi tampilan 75 ms.

---

## 3.2 PERANCANGAN SISTEM

Perancangan sistem disusun berdasarkan konsep *asynchronous processing pipeline* yang memisahkan *thread* akuisisi citra, *thread* inferensi TensorFlow Lite, dan *UI thread* 60 Hz (`Choreographer`) agar antarmuka pengguna tetap responsif meskipun inferensi berjalan pada ~2,4–3,1 FPS. Gambar 3.1 menunjukkan bagan desain sistem secara *high-level view* yang memetakan seluruh komponen mulai dari *Hardware & Akuisisi*, *Software Processing Pipeline (Android On-Device)*, hingga *Output & Visualisasi (60 Hz)*. Pada Gambar 3.1, kotak bergaris utuh (*solid*) merepresentasikan modul yang telah diimplementasikan dan tervalidasi pada Samsung SM-T295, sedangkan kotak bergaris putus-putus bertanda bintang (`*`) merepresentasikan rancangan integrasi modul deteksi dan sudut jarum pada tahap lanjutan.

```mermaid
flowchart LR
    subgraph HW["Hardware & Akuisisi"]
        H1["Transduser USG\nWireless SonoStar"]
        H2["Tablet Android\nSM-T295 (SD 429)"]
        H3["FrameSource\n(Projection / Video)"]
        H1 --> H2 --> H3
    end

    subgraph SW["Software Processing Pipeline (Android On-Device)"]
        subgraph P1["Pra-Pemrosesan Citra Edge"]
            A1["Smart ROI Cropping &\nLetterbox 320x320"]
            A2["Normalisasi Float32\nNCHW (Zero-GC)"]
            A1 --> A2
        end

        subgraph P2["Deteksi & Segmentasi Vena"]
            C1["YOLOv8n-seg FP32\n(TFLite CPU 4T)"]
            C2["NMS & Cropped Mask\nDecoding 1:1"]
            C1 --> C2
        end

        subgraph P3["Stabilisasi Temporal Vena"]
            D1["Anti-Blink FSM\n(Coast 344 ms)"]
            D2["Hysteresis (0.55/0.40)\n& Mode Kalman"]
            D1 --> D2
        end

        subgraph P4["Deteksi & Pelacakan Jarum* (Tahap Lanjutan)"]
            N1["Deteksi Ujung &\nPoros Jarum*"]
            N2["Pelacakan Trayektori\nSpatiotemporal*"]
            N1 --> N2
        end

        subgraph P5["Kalibrasi Kedalaman Fisik & Kalkulasi Geometris"]
            G1["Ekstraksi Dinding Vena\n(8-Connected Mask)"]
            G2["Kalibrasi SM_T295_D20\n(Kedalaman Vena mm)"]
            G3["Kedalaman & Sudut\nInklinasi Jarum*"]
            G1 --> G2 -.-> G3
        end

        A2 --> C1
        A2 -.-> N1
        C2 --> D1
        C2 --> G1
        D2 --> G2
        N2 -.-> G3
    end

    subgraph OUT["Output & Visualisasi (60 Hz)"]
        O1["OverlayView\n(Interp 75ms, Vena & Jarum*)"]
        O2["Kedalaman (mm),\nSudut* & Compact HUD"]
    end

    H3 --> A1
    G2 --> O1
    G3 -.-> O2
```

**Gambar 3.1 Diagram Desain Sistem *High-Level View* Panduan *Venipuncture* Berbasis Kecerdasan Buatan pada Android** *(versi gambar beresolusi tinggi 300 DPI tersimpan pada `reports/bab3_diagram_revision/diagram_desain_sistem_revisi.png`)*

Berdasarkan Gambar 3.1, aliran data dimulai dari akuisisi citra USG pada blok perangkat keras, dilanjutkan dengan pra-pemrosesan citra *edge*, pemrosesan paralel deteksi/segmentasi vena, stabilisasi temporal, serta rancangan deteksi jarum, kemudian disatukan pada modul kalibrasi kedalaman fisik dan kalkulasi geometris sebelum ditampilkan secara *real-time* pada lapisan *overlay* 60 Hz. Rincian teknis masing-masing bagian diuraikan pada sub-bab 3.2.1 hingga 3.2.5.

---

### 3.2.1 Akuisisi *Frame* dan Pra-pemrosesan Citra *Edge*

Bagian pertama bertugas memperoleh *bitmap* citra USG B-mode dari perangkat keras dan menyiapkannya sesuai kontrak tensor masukan model tanpa menimbulkan alokasi memori berulang pada *heap* Android.

**Perangkat Keras Akuisisi dan Abstraksi `FrameSource`**

Citra B-mode dipancarkan oleh transduser USG *wireless* SonoStar (`D:20mm`, resolusi layar $1280 \times 800$ piksel) menuju tablet target Samsung Galaxy Tab A 8.0 (`SM-T295`, Android 11). Aplikasi dibangun menggunakan Java 8 (`compileSdk 34`, `minSdk 26`) dengan antarmuka `FrameSource` yang memiliki dua implementasi konkret:
1. `MediaProjectionFrameSource`: digunakan pada layanan latar depan (`VeinDetectionService`, tipe `mediaProjection`) untuk menangkap tampilan aplikasi SonoStar melalui `VirtualDisplay` dan `ImageReader` dengan kebijakan *latest-frame dropping* agar antrean *frame* tidak menumpuk.
2. `RecordedVideoFrameSource`: digunakan pada `ReplayActivity` melalui `MediaMetadataRetriever.getFrameAtIndex()` untuk membaca *frame* video MP4 secara langsung tanpa `MediaProjection`. Mekanisme ini memastikan *bitmap* masukan detektor 100% bebas dari kontaminasi *overlay* aplikasi (*zero-feedback*).

**Pemotongan ROI, *Letterbox*, dan Normalisasi NCHW**

Citra masukan dipotong ke area pemindaian USG (*Smart ROI Cropping*) untuk menyingkirkan bilah menu antarmuka SonoStar. Citra ROI kemudian diubah ukurannya ke dimensi $320 \times 320$ piksel menggunakan metode *letterbox* agar rasio aspek penampang pembuluh vena tetap terjaga. Selanjutnya, intensitas piksel RGB $[0, 255]$ dinormalisasi menjadi rentang $[0,0;\, 1,0]$ menggunakan tabel prahitung (*Look-Up Table* `/255`) dan disusun ke dalam *pre-allocated* `ByteBuffer` berformat *Channel-First* (**NCHW**: $[1, 3, 320, 320]$) sesuai standar pelatihan PyTorch.

---

### 3.2.2 Deteksi dan Segmentasi Lumen Vena Berbasis YOLOv8n-seg

Bagian kedua mengeksekusi jaringan saraf tiruan untuk mendeteksi lokasi vena sekaligus mensegmentasi lumennya dalam satu kali lintasan inferensi (*single-stage*).

**Konfigurasi *Runtime* TensorFlow Lite**

Model `YoloV8_320.tflite` (FP32, 12,60 MB, terverifikasi identik terhadap checkpoint `YoloV8_320_best.pt` dengan *Mean BBox IoU* $= 1,0000$) dimuat langsung melalui `MappedByteBuffer` (`noCompress "tflite"` pada `app/build.gradle`) menggunakan TensorFlow Lite `2.14.0` dengan 4 *thread* CPU. Model memetakan tensor masukan $[1, 3, 320, 320]$ menjadi dua tensor keluaran: tensor deteksi berukuran $[1, 37, 2100]$ (4 koordinat *bounding box*, 1 skor kepercayaan, dan 32 koefisien *mask* per proposal) serta tensor prototipe *mask* berukuran $[1, 32, 80, 80]$.

***Non-Maximum Suppression* dan *Cropped Mask Decoding* 1:1**

Seluruh 2.100 proposal disaring berdasarkan ambang batas kepercayaan awal ($\text{conf} \ge 0,35$) dan ukuran kotak minimum ($\ge 12\text{ px}$), kemudian dipangkas duplikasinya menggunakan *Non-Maximum Suppression* (NMS) dengan ambang batas *Intersection over Union* ($\text{IoU} = 0,45$). Untuk kandidat terbaik yang lolos, proyeksi *bounding box* pada ruang prototipe $80 \times 80$ didekodekan tepat seukuran area terpotong (`cropW × cropH`) menggunakan kombinasi linear 32 koefisien *mask* $\mathbf{c}$ dan peta prototipe $\mathbf{P}$ melalui fungsi Sigmoid seperti ditunjukkan pada Persamaan 3.1.

$$M(p_x, p_y) = \frac{1}{1 + \exp\left(-\sum_{m=1}^{32} c_m \cdot P_m(p_x, p_y)\right)} \quad \text{(Persamaan 3.1)}$$

Persamaan 3.1 menghasilkan probabilitas piksel vena pada koordinat prototipe $(p_x, p_y)$. Piksel ditetapkan sebagai *foreground* lumen vena apabila memenuhi syarat ambang biner pada Persamaan 3.2.

$$B(p_x, p_y) = \begin{cases} 1, & \text{jika } M(p_x, p_y) \ge 0,45 \\ 0, & \text{lainnya} \end{cases} \quad \text{(Persamaan 3.2)}$$

Persamaan 3.2 memisahkan lumen vena dari jaringan sekitar. Pemotongan *bitmap mask* tepat seukuran `cropW × cropH` memperbaiki anomali peregangan *bitmap* $80 \times 80$ penuh pada implementasi awal (yang sebelumnya menyisakan 97,6% area transparan). Selain itu, piksel tepi dideteksi melalui pemeriksaan 4-ketetanggaan untuk memberikan garis kontur dinding vena yang tegas di atas *speckle noise*.

---

### 3.2.3 Modul Stabilisasi Temporal Vena (*Accuracy-First* dan *Anti-Blinking*)

Bagian ketiga bertugas menstabilkan keberadaan dan posisi target vena antar siklus inferensi tanpa menurunkan akurasi koordinat YOLOv8.

**Mesin Keadaan *Anti-Blink* (`AntiBlinkStateMachine`)**

Konfigurasi produksi terkunci menggunakan mode `MINIMAL_ANTIBLINK` yang menerapkan empat status visibilitas, yaitu `SEARCH`, `LOCKED`, `COAST`, dan `LOST`, sebagaimana diperlihatkan pada Gambar 3.2.

```mermaid
stateDiagram-v2
    [*] --> SEARCH
    SEARCH --> LOCKED : Deteksi segar YOLO (conf >= 0.55)
    LOCKED --> LOCKED : Deteksi segar YOLO (conf >= 0.40)
    LOCKED --> COAST : Kegagalan deteksi pertama (1-miss)
    COAST --> LOCKED : Deteksi segar YOLO kembali hadir
    COAST --> COAST : Miss lanjutan & age <= 344 ms
    COAST --> LOST : Miss lanjutan & age > 344 ms
    LOST --> LOCKED : Reakuisisi deteksi segar YOLO
```

**Gambar 3.2 Diagram *Finite State Machine* pada Modul `AntiBlinkStateMachine`**

Sebagaimana ditunjukkan pada Gambar 3.2, setiap deteksi segar yang memenuhi *Confidence Hysteresis* (ambang inisialisasi $0,55$ dan ambang kelanjutan $0,40$) mengunci status ke `LOCKED`. Apabila terjadi satu kali kegagalan deteksi (*single-frame miss*), sistem wajib masuk ke status `COAST` dengan tampilan visual solid yang identik dengan `LOCKED` sehingga kedipan layar dapat dicegah. Apabila kegagalan berlanjut melampaui jendela waktu toleransi $T_{\text{coast}} = 344\text{ ms}$ ($1,0\times$ median interval inferensi segar), sistem segera beralih ke `LOST` untuk menyembunyikan *overlay* dan menghapus angka kedalaman secara serentak.

**Mode Pembanding Temporal (`TemporalMode` & *Bounded Kalman Filter*)**

Untuk keperluan evaluasi ilmiah *live* di perangkat tanpa kompilasi ulang, `VeinDetectionService` dilengkapi *BroadcastReceiver* (`com.example.usgandroidapp.SET_MODE`) yang mendukung perpindahan mode `RAW`, `EMA`, `LK_EXPERIMENTAL` (OpenCV 4.9.0), `KALMAN`, dan `MINIMAL_ANTIBLINK`. Pada mode pembanding `VeinKalmanTracker`, digunakan *Bounded Constant-Velocity Kalman Filter* 8-state yang dipecah menjadi empat sub-filter 1D independen $(cx, cy, w, h)$ dengan prediksi kecepatan teredam ($\lambda = 0,95$) dan *spatial gate* ($\le 75\text{ px}$) sesuai Persamaan 3.3 dan Persamaan 3.4.

$$p_{k|k-1} = p_{k-1|k-1} + v_{k-1|k-1} \cdot \Delta t, \quad v_{k|k-1} = \lambda \cdot v_{k-1|k-1} \quad \text{(Persamaan 3.3)}$$

$$D = \sqrt{(cx_{\text{yolo}} - cx_{\text{pred}})^2 + (cy_{\text{yolo}} - cy_{\text{pred}})^2} \le 75,0\text{ px} \quad \text{(Persamaan 3.4)}$$

Persamaan 3.3 memprediksi posisi dan kecepatan pada setiap *tick* tampilan secara *closed-form* (*Zero-GC*, latensi $0,014\text{ ms}$), sedangkan Persamaan 3.4 menyaring deteksi *outlier* acak di luar radius target yang valid.

---

### 3.2.4 Rancangan Modul Deteksi dan Pelacakan Jarum (*Tahap Lanjutan*)

Sesuai rancangan utuh proyek akhir pada Gambar 3.1 (ditandai garis putus-putus `*`), modul deteksi jarum dirancang berjalan secara paralel terhadap cabang deteksi vena dengan memanfaatkan *tensor* citra hasil pra-pemrosesan *edge* yang sama. Pada tahap progres saat ini, modul ini berada pada fase perancangan arsitektur dan belum diaktifkan pada APK produksi agar validasi fondasi deteksi vena, kalibrasi kedalaman fisik, dan stabilisasi temporal dapat diselesaikan secara terukur terlebih dahulu.

**Deteksi Ujung dan Poros Jarum**

Modul ini dirancang untuk melokalisasi titik ujung jarum (*needle tip*) $(x_{\text{tip}}, y_{\text{tip}})$ serta titik pangkal/masuk poros jarum (*needle entry/shaft*) $(x_{\text{entry}}, y_{\text{entry}})$ pada citra USG B-mode melalui perluasan kelas deteksi *multi-class* pada arsitektur *single-stage* (menambahkan kelas `needle_tip` / `needle_shaft` pada YOLOv8-seg atau detektor ringan TFLite terpisah). Pendekatan *single-stage* dipilih agar beban komputasi tambahan pada CPU Snapdragon 429 tetap terkendali.

**Pelacakan Trayektori *Spatiotemporal***

Karena refleksi akustik ujung jarum pada citra USG sering mengalami atenuasi sesaat akibat perubahan sudut insiden (*anisotropy*), keluaran koordinat ujung jarum dirancang untuk distabilkan menggunakan prinsip *temporal gating* dan *Bounded Constant-Velocity Kalman Filter* yang sama dengan cabang vena. Dengan demikian, pergerakan proyeksi ujung jarum menuju lumen vena tetap kontinu tanpa *flicker* dan langsung berhenti ditampilkan bila jarum keluar dari bidang pemindaian USG.

---

### 3.2.5 Modul Kalibrasi Kedalaman Fisik, Kalkulasi Geometris, dan Visualisasi *Transparent Overlay*

Bagian kelima mengonversi geometri *mask* segmentasi menjadi kedalaman fisik dalam satuan milimeter, menyediakan formulasi sudut inklinasi jarum untuk tahap integrasi jarum, serta merender panduan visual secara *real-time* di atas aplikasi USG.

**Ekstraksi Geometri Dinding Vena dan Kalibrasi Fisik (`DepthCalibration`)**

Kelas `DepthCalibration` mengekstrak komponen piksel *foreground* terhubung terbesar (*8-connectivity connected component*) dari *bitmap mask* hasil segmentasi (`mainMaskGeometry()`), sekaligus menolak bercak *speckle* kecil ($< \max(4, \text{total}/20)$ piksel). Dari himpunan piksel komponen terbesar $B$ ($N = |B|$), koordinat vertikal dinding atas (*anterior*), pusat lumen (*center*), dan dinding bawah (*posterior*) dipetakan ke ruang *frame* asli $[y_{\text{top}}, y_{\text{bottom}}]$ sesuai Persamaan 3.5.

$$y_{\text{anterior}} = y_{\text{top}} + y_{\min}^{\text{norm}} \cdot \Delta y_{\text{box}}, \quad y_{\text{center}} = y_{\text{top}} + \left(\frac{1}{N}\sum_{i \in B} y_i^{\text{norm}}\right) \cdot \Delta y_{\text{box}}, \quad y_{\text{posterior}} = y_{\text{top}} + y_{\max}^{\text{norm}} \cdot \Delta y_{\text{box}} \quad \text{(Persamaan 3.5)}$$

Persamaan 3.5 memastikan posisi dinding pembuluh darah diturunkan murni dari bentuk *mask* lumen, bukan sekadar dari batas *bounding box*. Selanjutnya, faktor skala fisik $s_{\text{mm/px}}$ dan kedalaman fisik dalam milimeter ($\text{Depth}_{\text{mm}}$) dihitung berdasarkan profil kalibrasi perangkat `SM_T295_D20` ($1280 \times 800$, $y_{\text{scanOrigin}} = 56\text{ px}$, $y_{\text{scanBottom}} = 416\text{ px}$, $y_{\text{skin}} = 56\text{ px}$, $D_{\text{fisik}} = 20\text{ mm}$) sesuai Persamaan 3.6 dan Persamaan 3.7.

$$s_{\text{mm/px}} = \frac{D_{\text{fisik}}}{y_{\text{scanBottom}} - y_{\text{scanOrigin}}} = \frac{20}{416 - 56} \approx 0,055556\text{ mm/px} \quad \text{(Persamaan 3.6)}$$

$$\text{Depth}_{\text{mm}}(y) = (y - y_{\text{skin}}) \cdot s_{\text{mm/px}} \quad \text{(Persamaan 3.7)}$$

Persamaan 3.6 menentukan rasio milimeter per piksel secara deterministik, dan Persamaan 3.7 menghitung kedalaman dinding anterior, pusat, serta posterior vena dalam satuan milimeter. Pada status `LOST`, keluaran kedalaman wajib diatur ke `Float.NaN` dan ditampilkan sebagai `Depth: --`.

**Kalkulasi Kedalaman dan Sudut Inklinasi Jarum (*Rancangan Tahap Lanjutan*)**

Ketika modul deteksi jarum pada sub-bab 3.2.4 telah terintegrasi, kedalaman fisik ujung jarum ($\text{Depth}_{\text{tip}}$) dihitung langsung menggunakan Persamaan 3.7 dengan mensubstitusikan koordinat vertikal ujung jarum $y_{\text{tip}}$. Jarak vertikal tersisa menuju pusat lumen vena ($\Delta d_v$) serta sudut inklinasi poros jarum terhadap permukaan kulit ($\theta$) dihitung melalui Persamaan 3.8 dan Persamaan 3.9.

$$\Delta d_v = \text{Depth}_{\text{mm}}(y_{\text{center}}) - \text{Depth}_{\text{mm}}(y_{\text{tip}}) \quad \text{(Persamaan 3.8)}$$

$$\theta = \arctan\left(\frac{\Delta y}{\Delta x}\right) \cdot \frac{180}{\pi} \quad \text{(Persamaan 3.9)}$$

Persamaan 3.8 menyatakan selisih kedalaman vertikal (dalam milimeter) antara ujung jarum dan pusat lumen vena, sedangkan Persamaan 3.9 menghitung sudut inklinasi penusukan jarum (dalam derajat) berdasarkan perubahan koordinat vertikal $\Delta y = y_{\text{tip}} - y_{\text{entry}}$ dan horizontal $\Delta x = x_{\text{tip}} - x_{\text{entry}}$ sepanjang trayektori jarum.

**Visualisasi *Transparent Overlay* dan Alur Layanan Android (`OverlayView`)**

`OverlayView` berjalan pada `WindowManager` dengan tipe `TYPE_APPLICATION_OVERLAY` dan flag `FLAG_NOT_TOUCHABLE` agar operator tetap dapat mengoperasikan antarmuka SonoStar di bawahnya. Tampilan diperbarui pada 60 Hz dengan **Display Interpolation 75 ms** khusus di lapisan visual (*hard snap* jika koreksi $> 110\text{ px}$). Elemen visual meliputi *bounding box* berkontras tinggi (*Vibrant Cyan* `#00F0FF`), *mask* lumen semi-transparan dengan kontur tepi terang, *reticle* centroid (titik merah + cincin putih), label kedalaman di luar lumen agar tidak menutupi vena, serta *Compact Bottom-Left HUD* dua baris di atas bilah kontrol USG. Alur interaksi antar komponen Android yang berjalan saat ini ditunjukkan pada Gambar 3.3.

```mermaid
sequenceDiagram
    participant User as Operator / Pengguna
    participant Main as MainActivity
    participant Svc as VeinDetectionService
    participant Src as FrameSource
    participant Yolo as YoloDetector + DepthCalibration
    participant FSM as AntiBlinkStateMachine
    participant UI as OverlayView (60 Hz)

    User->>Main: Tekan MULAI DETEKSI & Beri Izin
    Main->>Svc: startForegroundService(MediaProjection)
    loop Siklus Frame Asinkron
        Src-->>Svc: Bitmap USG (1280x800)
        Svc->>Yolo: detect(bitmap) + mainMaskGeometry() + depthMm()
        Yolo-->>Svc: Detection (BBox, Mask, Conf, Depth mm)
        Svc->>FSM: onFreshInference(detection, timestampNs)
        FSM-->>Svc: Snapshot (LOCKED / COAST / LOST)
        Svc->>UI: updateOverlay(snapshot)
        UI-->>User: Render BBox + Mask + Depth (Interp 75ms)
    end
```

**Gambar 3.3 Diagram Sekuens Interaksi Komponen Layanan Android `UsgAndroidApp`**

Sebagaimana terlihat pada Gambar 3.3, pemisahan siklus inferensi latar belakang dan pembaruan kanvas 60 Hz menjaga responsivitas layar sekaligus memastikan sinkronisasi penuh antara *bounding box*, *mask* segmentasi, dan nilai kedalaman.

---

## 3.3 TEKNIK PENGUMPULAN DATA DAN VARIABEL PENELITIAN

Pengumpulan data dilakukan untuk memenuhi kebutuhan pelatihan, validasi akurasi statis, pengujian *false positive*, serta validasi temporal jangka panjang pada perangkat target Android, disertai rencana akuisisi data tusukan jarum pada *phantom* gelatin untuk tahap lanjutan. Ringkasan seluruh kelompok dataset disajikan pada Tabel 3.1.

**Tabel 3.1 Spesifikasi Dataset dan Sumber Data Uji Penelitian**

| Kelompok Dataset | Jumlah Data | Komposisi / Split | Sumber Data | Status & Kegunaan |
| :--- | :---: | :--- | :--- | :--- |
| **Dataset 1 (`vena.v4-vein2`)** | 4.256 citra | Train: 3.724, Val: 355, Test: 177 (4.258 poligon, 0% *cross-split leakage*) | Roboflow Universe (`jeje-yaya/vena-zzhtb/4`, CC BY 4.0) | **Selesai** — Pelatihan & evaluasi akurasi statis *baseline* (`YoloV8_320_best.pt`) |
| **Dataset 2 (`dataset_v2_clean`)** | 3.731 citra | Dataset bersih + 54 citra *hard-negative*; Clean Test Set: 579 citra | Kurasi internal + frame negatif USG | **Selesai** — Eksperimen *hard-negative retraining* (`YoloV8_320_clean_hardneg`) |
| **Dataset 3 (Negative Stress-Test)** | 61 frame | 61 frame USG murni tanpa lumen vena (probe di udara/fasia) | Rekaman klinis probe SonoStar | **Selesai** — Evaluasi *False Positive Rate* & efektivitas *confidence hysteresis* |
| **Dataset 4 (Clinical Replay MP4)** | 2 video MP4 | `WirelessUSG` (199 frame, $1080 \times 632$, 24 FPS) & `VideoUSG.mp4` (uji >10 menit) | Akuisisi langsung USG *wireless* SonoStar | **Selesai** — Uji A/B *on-device* bebas *feedback*, komparasi temporal, & *long-run* SM-T295 |
| **Dataset 5 (*Phantom* & Jarum\*)** | *Tahap Lanjutan* | Sekuens video USG penusukan jarum pada *phantom* pembuluh darah gelatin | Akuisisi SonoStar + anotasi ujung/poros jarum & kedalaman fisik | **Rencana Lanjutan** — Pelatihan detektor jarum & validasi MAE kedalaman/sudut jarum |

Berdasarkan Tabel 3.1, seluruh data yang telah dievaluasi melalui proses verifikasi integritas *hash* (SHA-256) untuk menjamin ketiadaan kebocoran data antar *split* dan konsistensi masukan selama pengujian A/B pada perangkat fisik. Adapun variabel konfigurasi produksi yang dikunci sebagai acuan implementasi dan pengujian tercantum pada Tabel 3.2.

**Tabel 3.2 Variabel dan Konfigurasi Produksi Terkunci (`UsgAndroidApp`)**

| Variabel / Parameter | Nilai Terkunci | Komponen Kode Sumber |
| :--- | :--- | :--- |
| Model Aktif & Format | `YoloV8_320.tflite` (FP32, $320 \times 320$, NCHW) | `YoloDetector.java` |
| Ambang Deteksi & NMS | `CONF = 0.35`, `NMS_IOU = 0.45`, `MASK = 0.45` | `YoloDetector.java` |
| Mode Temporal Produksi | `MINIMAL_ANTIBLINK` | `VeinDetectionService.java` |
| Jendela *Coast* & Interpolasi | `MINIMAL_COAST_MS = 344 ms`, `INTERP = 75 ms` | `AntiBlinkStateMachine.java`, `OverlayView.java` |
| *Confidence Hysteresis* | `START = 0.55`, `CONTINUE = 0.40` | `VeinDetectionService.java`, `VeinKalmanTracker.java` |
| Profil Kalibrasi Kedalaman | `SM_T295_D20` ($1280 \times 800$, `D:20mm`, $0,055556\text{ mm/px}$) | `DepthCalibration.java` |
| Sumber *Frame* | `MediaProjectionFrameSource` (live) / `RecordedVideoFrameSource` (replay) | `FrameSource.java`, `ReplayActivity.java` |

Tabel 3.2 menjadi acuan baku bagi sistem pencatatan otomatis (`production_config` *startup logger*) sehingga setiap sesi pengujian pada perangkat fisik dapat diaudit reproduksibilitasnya.

---

## 3.4 RANCANGAN PENGUJIAN DAN ANALISIS DATA

Pengujian sistem dirancang secara bertingkat menggunakan instrumen telemetri bawaan (`BenchmarkSuite.java`, `PerformanceProfiler.java`, dan `ReplayActivity.java`) yang mengekspor log eksperimen dalam format CSV untuk dianalisis secara kuantitatif. Alur tahapan validasi sistem, termasuk tahap lanjutan integrasi jarum dan *phantom*, ditunjukkan pada Gambar 3.4.

```mermaid
flowchart TD
    S1["1. Validasi Akurasi Statis & Provenance\n(Test 177 Citra + PyTorch vs TFLite IoU)"]
    S2["2. Audit Gate 1 (Zero-Feedback)\n(Verifikasi SHA-256 Bitmap Pre-Inference)"]
    S3["3. Benchmark Runtime & Reproduksibilitas\n(200 Steady-State Frames x 3 Repetisi di SM-T295)"]
    S4["4. A/B Model & Komparasi Temporal\n(Baseline vs Hard-Neg; RAW / EMA / LK / Kalman / Anti-Blink)"]
    S5["5. Validasi Fisik Long-Run >10 Menit\n(1.525 - 1.700 Event di SM-T295 + Audit Termal & Sinkronisasi)"]
    S6["6. Validasi Integrasi Jarum & Uji Phantom* (Tahap Lanjutan)\n(Localization Error Jarum, MAE Kedalaman mm & MAE Sudut)"]

    S1 --> S2 --> S3 --> S4 --> S5 -.-> S6
```

**Gambar 3.4 Diagram Alur Pengujian dan Validasi Sistem Bertingkat**

Sebagaimana diilustrasikan pada Gambar 3.4, tahapan 1 hingga 5 telah dilaksanakan secara menyeluruh pada perangkat fisik Samsung SM-T295, sedangkan tahap 6 merupakan rencana validasi fisik lanjutan setelah modul deteksi jarum terintegrasi. Rincian modul uji, parameter yang diamati, dan metrik evaluasi disajikan pada Tabel 3.3.

**Tabel 3.3 Matriks Rancangan Pengujian dan Metrik Evaluasi Sistem**

| Tahap / Modul Pengujian | Parameter yang Dievaluasi | Metrik Evaluasi | Status |
| :--- | :--- | :--- | :---: |
| **Akurasi Deteksi & Segmentasi Vena** | Ketepatan *bounding box* dan *mask* lumen terhadap *ground truth* poligon | Precision, Recall, mAP@50, mAP@50-95, Dice Similarity Coefficient (DSC), Mask IoU | **Terlaksana** |
| **Konsistensi Numerik (*Provenance*)** | Kesesuaian keluaran PyTorch (`.pt`) vs TFLite (`.tflite`) | Mean BBox IoU, Mean Abs Conf Diff, Mean Centroid Distance (px) | **Terlaksana** |
| **Audit Isolasi Input (Gate 1)** | Pembuktian ketiadaan *self-overlay feedback* pada *bitmap* masukan | Kesamaan *hash* SHA-256 & inspeksi visual *pre-inference PNG* | **Terlaksana** |
| **Optimasi *Runtime* & Reproduksibilitas** | Kecepatan inferensi, kestabilan *multithreading*, dan *thermal throttling* | Init Time (ms), Latency (p50, p95, max), Actual FPS, Suhu Baterai (°C), PSS RAM (MB) | **Terlaksana** |
| **Stabilisasi Temporal & Interpolasi** | Kehalusan gerak, ketahanan *drift*, eliminasi *blink*, dan durasi *ghosting* | Mean/Max Centroid Error (px), BBox IoU, Jitter (px/f), Drift Events ($>30\text{ px}$), Blink Count, Max Ghost (ms), Display Step (px), Overhead (ms) | **Terlaksana** |
| **Sinkronisasi Mask, Kedalaman, & *Long-Run*** | Keandalan operasi >10 menit pada SM-T295 | Jumlah *Bbox/Mask Mismatch*, kebocoran angka kedalaman pasca-`LOST`, Thermal Status, Crash/ANR | **Terlaksana** |
| **Deteksi Jarum & Uji *Phantom*** (`*`) | Ketepatan ujung jarum, kedalaman fisik, dan sudut inklinasi | Localization Error (px), MAE & RMSE Kedalaman (mm), MAE Sudut (°) | **Tahap Lanjutan** |

Melalui rancangan pengujian pada Tabel 3.3, seluruh klaim performa akurasi segmentasi vena, stabilitas visual, validitas pembacaan kedalaman fisik, dan ketahanan perangkat keras pada Samsung Galaxy Tab A `SM-T295` dievaluasi secara objektif pada Bab 4 (Eksperimen dan Analisis), sekaligus menetapkan tolok ukur yang jelas bagi integrasi modul deteksi jarum pada tahap lanjutan.
