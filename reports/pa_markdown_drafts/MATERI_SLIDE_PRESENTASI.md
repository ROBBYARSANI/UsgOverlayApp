# MATERI SLIDE PRESENTASI PROGRES PROYEK AKHIR

**Judul Proyek Akhir:** Sistem Deteksi Kedalaman Jarum pada Pembuluh Vena berbasis Citra Ultrasonik untuk Meningkatkan Akurasi Pengambilan Darah  
**Program Studi:** Teknik Komputer — Politeknik Elektronika Negeri Surabaya (PENS)  
**Tahun Akademik:** 2026  
**Referensi Struktur:** `Dokumen_PA/referensistukturslide.pdf` (28 Slide — Identik 100% urutan, pola tata letak, dan gaya akademik)

---

## Ringkasan Pemetaan Struktur Slide (28 Slide)

| No. Slide | Bagian / Judul Slide | Format Tata Letak (Mengikuti PDF Referensi) |
| :---: | :--- | :--- |
| **1** | Halaman Judul (Cover) | Judul ALL CAPS, Identitas Mahasiswa, Pembimbing 1 & 2, Prodi & Institusi |
| **2** | Daftar Isi (Table of Contents) | 10 topik dalam 2 kolom bernomor `01`–`10` |
| **3** | Pendahuluan | 5 poin latar belakang di kiri + 1 kotak *callout* biru tua di kanan |
| **4** | Rumusan Masalah & Tujuan | 2 kartu sejajar: Kuning (Rumusan Masalah) & Biru Tua (Tujuan) |
| **5** | Landasan Teori | Tabel perbandingan 6 metode (`Metode \| Kelebihan \| Kekurangan`) |
| **6** | Penelitian Terkait | Tabel 5 literatur (`Peneliti \| Metode \| Dataset \| Hasil \| Kelebihan \| Kekurangan`) |
| **7** | Perancangan Sistem | Diagram alur blok horizontal dari Input hingga Output |
| **8** | Dataset | Tabel 4 dataset/sumber data uji beserta jumlah & karakteristik |
| **9** | Spesifikasi Perangkat Uji | 3 tabel spesifikasi (Laptop/PC, Software/Library, Target Device Android) |
| **10** | Pra-pemrosesan Dataset & Citra | Tabel perbandingan `Before \| After` (3 tahap utama) |
| **11–20** | Detail Pengujian Setiap Model & Metode | 10 slide hasil pengujian mendalam (tabel metrik + grafik batang + label skenario) |
| **21–24** | Perbandingan Seluruh Model & Metode | 4 slide komparasi berdampingan (tabel + grafik batang berkelompok) |
| **25** | Aplikasi Android (Prototype) | Tampilan layar aplikasi Android, overlay USG, dan mode replay |
| **26** | Analisis Hasil | Grid 2×2 berisi 4 kartu *insight* analisis utama |
| **27** | Kesimpulan & Saran | Kiri: 1 kartu kuning Kesimpulan; Kanan: 2 kartu abu-abu Saran |
| **28** | Terima Kasih & Sesi Tanya Jawab | Kiri: Terima Kasih & Q&A; Kanan: Identitas, Prodi, Tahun Akademik |

---

## Slide 1: Halaman Judul (Cover)

### Konten Utama Slide
- **Header Kecil:** Progres Proyek Akhir
- **Judul Utama (ALL CAPS):**  
  **SISTEM DETEKSI KEDALAMAN JARUM PADA PEMBULUH VENA BERBASIS CITRA ULTRASONIK UNTUK MENINGKATKAN AKURASI PENGAMBILAN DARAH**
- **Penyusun:**  
  `[Nama Lengkap Anda]`  
  `[NRP / NIM Anda]`
- **Pembimbing 1:**  
  `[Nama Pembimbing 1]`  
  `NIP. [NIP Pembimbing 1]`
- **Pembimbing 2:**  
  `[Nama Pembimbing 2]`  
  `NIP. [NIP Pembimbing 2]`
- **Program Studi & Institusi:**  
  **Teknik Komputer**  
  **Politeknik Elektronika Negeri Surabaya (PENS)**

### Rekomendasi Visual / Layout
- Letakkan 4 logo institusi di pojok kiri atas (Tut Wuri Handayani, PENS, Vokasi Kuat Menguatkan Indonesia, Kampus Merdeka) dengan latar putih bersih bermotif garis gelombang biru tipis di sisi kanan.
- Judul utama di tengah dengan huruf kapital tebal (*bold sans-serif*), nama dan NRP tepat di bawah judul, Pembimbing 1 di sisi kiri dan Pembimbing 2 di sisi kanan, serta nama prodi dan kampus di bagian paling bawah.

### Speaker Notes (Catatan Presentasi)
> "Assalamu'alaikum warahmatullahi wabarakatuh, selamat pagi/siang Bapak dan Ibu Dosen Pembimbing. Perkenalkan saya `[Nama Lengkap]` dengan NRP `[NRP]` dari Program Studi D4 Teknik Komputer PENS. Pada kesempatan kali ini, saya akan mempresentasikan progres Proyek Akhir saya yang berjudul *Sistem Deteksi Kedalaman Jarum pada Pembuluh Vena berbasis Citra Ultrasonik untuk Meningkatkan Akurasi Pengambilan Darah*."

---

## Slide 2: DAFTAR ISI

### Konten Utama Slide
**Kolom Kiri:**
- **01** — Pendahuluan
- **02** — Rumusan Masalah & Tujuan
- **03** — Penelitian Terkait
- **04** — Landasan Teori
- **05** — Perancangan Sistem

**Kolom Kanan:**
- **06** — Dataset
- **07** — Spesifikasi Perangkat Uji
- **08** — Pra-pemrosesan Citra
- **09** — Detail Pengujian Setiap Model & Metode
- **10** — Kesimpulan & Saran

### Rekomendasi Visual / Layout
- Judul `DAFTAR ISI` besar rata kiri atas.
- Dua kolom sejajar dengan garis pemisah tipis di bawah tiap topik, dan pil vertikal berwarna biru tua di sisi kanan masing-masing kolom untuk menampilkan angka `01`–`05` dan `06`–`10`.
- Garis aksen biru pekat di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Berikut adalah sepuluh pokok bahasan yang akan saya paparkan pada presentasi progres kali ini, dimulai dari pendahuluan, rumusan masalah dan tujuan, penelitian terkait, landasan teori, perancangan sistem aplikasi Android, dataset dan spesifikasi perangkat uji, pra-pemrosesan citra, detail pengujian model AI dan metode stabilisasi temporal, perbandingan seluruh metode, tampilan prototipe aplikasi, hingga analisis hasil, kesimpulan, dan saran."

---

## Slide 3: PENDAHULUAN

### Konten Utama Slide
**Poin Kiri (Latar Belakang):**
- Pengambilan darah (*venipuncture*) yang akurat membutuhkan identifikasi posisi serta kedalaman pembuluh vena secara presisi untuk mencegah kegagalan tusukan, hematoma, dan rasa nyeri pada pasien.
- Pencitraan ultrasonografi (USG) B-mode *wireless* (SonoStar) membantu visualisasi pembuluh darah superfisial, namun interpretasi citra *grayscale* yang dipenuhi *acoustic speckle noise* masih bergantung pada keahlian operator.
- Aplikasi bawaan vendor USG bersifat tertutup (*proprietary*) tanpa fitur deteksi otomatis, segmentasi lumen vena, maupun estimasi kedalaman fisik secara langsung.
- Menjalankan model *deep learning* segmentasi secara *real-time* pada perangkat tablet Android kelas menengah (Snapdragon 429) menghadapi kendala latensi inferensi (~340–420 ms) dibandingkan *refresh rate* layar 60 FPS.
- Jeda inferensi yang tinggi dan potensi *single-frame miss* memicu masalah visual seperti kedipan (*blinking*), lompatan kotak (*jitter*), serta risiko *self-overlay feedback* saat menggunakan *screen capture*.

**Kotak Callout Kanan (Biru Tua):**
> Oleh karena itu, penelitian ini mengembangkan sistem deteksi, segmentasi, dan estimasi kedalaman pembuluh vena secara *real-time* pada perangkat Android menggunakan **YOLOv8n-seg**, **Kalibrasi Kedalaman Fisik**, dan **Stabilisasi Temporal Anti-Blink**.

### Rekomendasi Visual / Layout
- Judul `PENDAHULUAN` kapital tebal di kiri atas.
- 5 poin naratif singkat di sisi kiri (60% lebar slide), dan 1 kotak persegi panjang bersudut tumpul berwarna biru tua (*navy*) di sisi kanan (35% lebar slide) dengan teks putih.
- Garis aksen kuning keemasan di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Latar belakang penelitian ini berangkat dari tantangan klinis pada prosedur pengambilan darah atau venipuncture, terutama pada pasien dengan pembuluh vena yang sulit diraba. Meskipun perangkat USG wireless seperti SonoStar mampu menampilkan penampang pembuluh darah secara B-mode, citra USG sangat dipenuhi noise akustik atau speckle sehingga pembacaan kedalaman vena tetap menuntut pengalaman operator. Di sisi lain, aplikasi bawaan probe USG bersifat tertutup dan tidak menyediakan panduan posisi maupun kedalaman otomatis. Ketika kita mencoba memasang model AI segmentasi pada tablet Android kelas menengah seperti Samsung Galaxy Tab A SM-T295, muncul tantangan keteknikan besar: inferensi membutuhkan waktu sekitar 340 sampai 420 milidetik, sedangkan layar berjalan di 60 FPS, sehingga mudah terjadi lag, kedipan, dan ketidakstabilan overlay. Oleh karena itu, penelitian ini merancang sistem deteksi, segmentasi, dan estimasi kedalaman vena real-time berbasis YOLOv8n-seg yang dilengkapi kalibrasi kedalaman fisik serta mekanisme stabilisasi temporal."

---

## Slide 4: RUMUSAN MASALAH & TUJUAN

### Konten Utama Slide
**Kartu Kiri (Kuning) — Rumusan Masalah:**
- Bagaimana performa akurasi deteksi, segmentasi lumen vena, dan estimasi kedalaman fisik (mm) menggunakan model YOLOv8n-seg berbasis TensorFlow Lite pada citra USG?
- Bagaimana merancang arsitektur input citra dan stabilisasi temporal agar tampilan *overlay* pada perangkat Android bergerak halus, bebas kedipan (*anti-blink*), dan tidak mengalami *drift* atau *ghosting* berkepanjangan?
- Bagaimana perbandingan kinerja akurasi, stabilitas temporal, dan latensi antar konfigurasi runtime serta metode pelacakan (RAW, Adaptive EMA, Optical Flow, Kalman Filter, dan Anti-Blink State Machine) pada perangkat target Samsung SM-T295?

**Kartu Kanan (Biru Tua) — Tujuan:**
- Mengimplementasikan model YOLOv8n-seg (FP32 TFLite) dengan *cropped mask decoding* dan kalibrasi kedalaman fisik (`SM_T295_D20`) untuk mendeteksi lumen serta kedalaman dinding anterior, pusat, dan posterior vena.
- Merancang pemisahan sumber frame (`FrameSource`) dan mekanisme stabilisasi temporal (*Anti-Blink State Machine* 344 ms + interpolasi visual 75 ms / *Bounded Kalman Filter*) untuk menghilangkan *blinking* dan *self-feedback*.
- Mengevaluasi secara kuantitatif performa model, runtime TFLite, dan metode temporal langsung pada perangkat fisik Samsung Galaxy Tab A SM-T295 termasuk pengujian ketahanan 10 menit.

### Rekomendasi Visual / Layout
- Dua kartu besar bersudut tumpul berdampingan di tengah slide: kiri berwarna kuning hangat (ikon pengguna/tanda tanya + judul `Rumusan Masalah`), kanan berwarna biru tua teks putih (ikon target/tangan + judul `Tujuan`).
- Pola titik-titik dekoratif di pojok kiri bawah dan balok biru tua di pojok kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Dari latar belakang tersebut, kami merumuskan tiga permasalahan utama: pertama, bagaimana performa YOLOv8n-seg dalam mendeteksi, mensegmentasi lumen, dan menghitung kedalaman fisik vena dalam milimeter pada perangkat Android; kedua, bagaimana merancang arsitektur input dan stabilisasi temporal agar overlay tidak berkedip dan tidak meleset dari vena; dan ketiga, bagaimana hasil perbandingan kuantitatif antar model, runtime TFLite, dan metode temporal langsung di tablet SM-T295. Sejalan dengan itu, tujuan kami mencakup implementasi YOLOv8n-seg dengan kalibrasi kedalaman fisik, pembangunan arsitektur FrameSource dan stabilisasi temporal bebas kedip, serta validasi performa secara menyeluruh di perangkat fisik."

---

## Slide 5: LANDASAN TEORI

### Konten Utama Slide

| Metode | Kelebihan | Kekurangan |
| :--- | :--- | :--- |
| **U-Net / Mobile ResUNet** | Arsitektur *encoder-decoder* khusus segmentasi medis yang ringan (FP16 ~4.1 MB). | Hanya menghasilkan *mask* semantik tanpa *bounding box* instan dan lebih rentan terhadap *speckle noise* di luar ROI. |
| **YOLOv8n-seg (FP32 TFLite)** | *Single-stage instance segmentation* yang menghasilkan *bounding box* dan *prototype mask* sekaligus dengan mAP@50 tinggi (92.9%). | Membutuhkan komputasi ~340–412 ms per frame pada CPU ARM Cortex-A53 tanpa NPU terdedikasi. |
| **Adaptive EMA** | Sangat ringan (~0.01 ms) dan mampu meredam *jitter* hingga 72.5% saat probe USG diam. | Menimbulkan keterlambatan posisi (*phase lag*) saat probe digerakkan cepat dan *ghosting* bila *hold* terlalu lama. |
| **Lucas–Kanade Optical Flow** | Melacak pergeseran fitur antar frame kamera secara kontinu untuk menjembatani jeda inferensi. | Gagal pada citra USG akibat *speckle decorrelation*, memicu *drift* parah hingga 79.2 px, *ghosting* >2 detik, dan overhead tinggi (6.26 ms). |
| **Bounded Kalman Filter** | Memprediksi posisi & kecepatan 8-state secara halus (Zero-GC, 0.014 ms), 0 *drift*, dan mereduksi *jitter* 71.6%. | Tetap membutuhkan batasan *prediction horizon* dan *gating* ketat agar tidak mempertahankan kotak saat target hilang. |
| **Anti-Blink State Machine & Depth Calibration** | Menjaga koordinat murni dari YOLO (0 perubahan akurasi), 0 *false blink* dengan *coast* 344 ms + interpolasi 75 ms, serta konversi kedalaman fisik terkalibrasi (mm/px). | Membutuhkan profil kalibrasi spesifik perangkat (`SM_T295_D20`) dan review visual ahli untuk klasifikasi event transisi jangka panjang. |

### Rekomendasi Visual / Layout
- Judul `LANDASAN TEORI` rata kanan atas.
- Tabel 3 kolom memenuhi area utama slide dengan header berwarna biru tua/abu-abu tegas, teks rata kiri, dan garis pembatas tipis antar baris.
- Garis aksen biru di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Pada bagian landasan teori, tabel ini merangkum enam pendekatan teknis yang kami kaji dan implementasikan dalam kode aplikasi. Untuk segmentasi, kami membandingkan U-Net dan Mobile ResUNet dengan YOLOv8n-seg; YOLOv8n-seg dipilih karena mampu melakukan deteksi sekaligus instance segmentation secara presisi. Kemudian untuk mengatasi jeda inferensi di Android, kami membandingkan Adaptive EMA, Lucas-Kanade Optical Flow, Bounded Kalman Filter, hingga Anti-Blink State Machine yang dipadukan dengan interpolasi visual dan kalibrasi kedalaman fisik. Masing-masing metode memiliki trade-off antara kehalusan gerak, akurasi posisi, dan beban komputasi pada CPU Cortex-A53."

---

## Slide 6: PENELITIAN TERKAIT

### Konten Utama Slide

| Peneliti | Metode | Dataset | Hasil / Akurasi | Kelebihan | Kekurangan |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Smistad et al. (2017)** | Convolutional Neural Network (CNN) | Citra USG B-mode pembuluh darah (femoral/jugular) | Akurasi deteksi >90% | Pelopor deteksi pembuluh darah USG otomatis secara *real-time* | Berjalan pada GPU desktop, belum mendukung *mobile edge device* |
| **Chen et al. (2020)** | U-Net + *Attention Mechanism* | Citra USG vaskular superfisial | Dice ~0.82–0.86 | Segmentasi batas dinding lumen vena cukup presisi | Tidak menghasilkan *bounding box* dan belum ada estimasi kedalaman fisik |
| **Zhou et al. (2022)** | YOLOv5 / YOLOv8-based Detector | Citra USG vena & panduan jarum pungsi | mAP@50 ~88–91% | Deteksi cepat untuk pemanduan klinis secara langsung | Belum mengatasi masalah *blinking* temporal & *feedback* pada overlay Android |
| **Wang et al. (2023)** | Deep Learning + Optical Flow Tracking | Sekuens video USG pembuluh darah | Peningkatan kontinuitas pelacakan | Mengurangi lonjakan antar frame pada video USG | Rentan terhadap *ultrasound speckle drift* saat sudut probe berubah |
| **Penelitian Ini (2026)** | **YOLOv8n-seg FP32 + DepthCalibration + Anti-Blink / Bounded Kalman** | **4.256 citra USG + Replay Klinis SonoStar (10+ menit)** | **mAP@50 92.9%, Dice 0.805, Precision Replay 94.87%** | **Berjalan penuh di Android SM-T295, 0 *drift*, estimasi kedalaman mm, bebas *self-feedback*** | **FPS dibatasi CPU FP32 (~2.4–3.1 FPS); validasi INT8 & uji phantom lanjutan** |

*(Catatan: Anda dapat menyesuaikan 4 baris pertama literatur di atas dengan daftar pustaka persis yang tercantum pada Bab 2 proposal Tugas Akhir Anda.)*

### Rekomendasi Visual / Layout
- Judul `PENELITIAN TERKAIT` di tengah atas dengan warna biru tua.
- Tabel 6 kolom rapi dengan header warna biru pastel, border tipis, dan baris terakhir (*Penelitian Ini*) diberi sorotan (*highlight*) tipis untuk menunjukkan posisi kebaruan (*state-of-the-art*).

### Speaker Notes (Catatan Presentasi)
> "Pada slide penelitian terkait, kami memetakan beberapa studi terdahulu di bidang deteksi dan segmentasi pembuluh darah USG. Penelitian awal berbasis CNN dan U-Net berhasil menunjukkan akurasi segmentasi yang baik, namun umumnya dijalankan di komputer dengan GPU dan belum mengintegrasikan estimasi kedalaman fisik di perangkat mobile. Sementara studi berbasis YOLO dan Optical Flow pada video USG belum banyak membahas kendala praktis di perangkat Android kelas menengah, seperti speckle drift, blinking saat single-frame miss, serta masalah feedback loop pada overlay. Penelitian ini mengisi celah tersebut dengan menggabungkan YOLOv8n-seg, kalibrasi kedalaman fisik berbasis mask lumen, dan stabilisasi temporal yang divalidasi langsung di tablet Samsung SM-T295."

---

## Slide 7: PERANCANGAN SISTEM

### Konten Utama Slide
Alur kerja arsitektur sistem (*End-to-End Android Pipeline*):

1. **INPUT (`FrameSource`)**
   - Produksi: `MediaProjectionFrameSource` (capture layar SonoStar)
   - Uji Terkontrol (Zero-Feedback): `RecordedVideoFrameSource` (decoder MP4 langsung)
2. **Pra-pemrosesan Citra (`YoloDetector`)**
   - *Smart ROI Cropping* (menghilangkan menu UI SonoStar)
   - *Letterbox Resizing* 320×320 + Normalisasi Float32 NCHW `[1, 3, 320, 320]`
3. **Eksperimen & Evaluasi Model / Runtime**
   - Variasi Model: `YOLOv8n-seg FP32`, `YOLOv8 Hard-Neg`, `YoloV26`, `Mobile ResUNet`
   - Variasi Runtime: CPU 2T/3T/4T, XNNPACK vs No-XNNPACK, NNAPI, Uji INT8
4. **Model & Konfigurasi Terbaik**
   - `YoloV8_320.tflite` (FP32, 320×320, 4 Threads)
5. **Post-Processing & Geometri Kedalaman (`DepthCalibration`)**
   - NMS (IoU 0.45) & *Cropped Mask Decoding* 1:1 + Kontur Dinding Vena
   - Ekstraksi Komponen Terbesar (`mainMaskGeometry`) → Hitung Kedalaman Anterior, Pusat, Posterior (`SM_T295_D20`, `D:20mm`)
6. **Stabilisasi Temporal (`AntiBlinkStateMachine` / `VeinKalmanTracker`)**
   - *Confidence Hysteresis* (Start ≥ 0.55, Continue ≥ 0.40) + *Coast* 344 ms
   - Interpolasi Display 75 ms pada `OverlayView` (60 Hz Choreographer)
7. **OUTPUT (`OverlayView`)**
   - *Transparent Overlay* (`FLAG_NOT_TOUCHABLE`): Bounding Box Cyan, Mask Segmentasi Lumen, Reticle Centroid, Label Kedalaman (mm), dan Compact HUD.

### Rekomendasi Visual / Layout
- Judul `PERANCANGAN SISTEM` kapital tebal rata kanan atas.
- Diagram blok horizontal penuh dari kiri ke kanan menggunakan kotak bersudut melengkung (*rounded container*) dan panah penghubung antar blok (meniru 100% diagram blok Slide 7 referensi).
- Garis aksen kuning keemasan di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Slide ini memperlihatkan rancangan arsitektur sistem secara menyeluruh. Alur dimulai dari abstraksi FrameSource yang mendukung pengambilan frame produksi melalui MediaProjection maupun replay video murni melalui RecordedVideoFrameSource untuk menjamin pengujian bebas self-feedback. Citra mentah kemudian masuk ke tahap pra-pemrosesan berupa pemotongan ROI, letterbox 320 kali 320, dan konversi format tensor NCHW. Setelah melalui serangkaian eksperimen model dan runtime, terpilih YoloV8_320.tflite FP32 sebagai model terbaik. Output model diproses melalui NMS, cropped mask decoding, serta modul DepthCalibration untuk menghitung kedalaman fisik dinding atas, tengah, dan bawah vena dalam satuan milimeter. Sebelum ditampilkan, koordinat distabilkan melalui Anti-Blink State Machine dengan coast 344 ms dan interpolasi visual 75 ms, lalu dirender pada OverlayView transparan 60 FPS yang tembus sentuhan agar operator tetap bisa mengoperasikan aplikasi SonoStar di bawahnya."

---

## Slide 8: DATASET

### Konten Utama Slide

| Dataset | Total Data | Distribusi Data / Split | Sumber | Karakteristik |
| :--- | :---: | :--- | :--- | :--- |
| **Dataset 1 (`vena.v4-vein2`)** | **4.256 citra** | Train: 3.724, Val: 355, Test: 177 (4.258 poligon vena, 7 background) | Roboflow Universe (`jeje-yaya/vena-zzhtb/4`, CC BY 4.0) | Dataset utama segmentasi instansi 1 kelas (`vein`), teraudit **0% cross-split leakage** dan 0 label korup. |
| **Dataset 2 (`dataset_v2_clean`)** | **3.731 citra** | Train/Val bersih + 54 citra *hard-negative* + Clean Test Set: 579 citra | Kurasi internal + frame negatif USG | Menambahkan citra tanpa vena (probe di udara, bayangan akustik, fasia) untuk uji *hard-negative retraining*. |
| **Dataset 3 (Negative Stress-Test)** | **61 frame** | 61 frame USG negatif murni (0 objek vena) | Rekaman klinis USG SonoStar | Digunakan khusus untuk mengukur *false-positive rate* dan efektivitas *confidence hysteresis*. |
| **Dataset 4 (Clinical Replay Video)** | **2 video MP4** | `WirelessUSG` (199 frame, 1080×632, 24 FPS) & `VideoUSG.mp4` (uji 10+ menit, 1.700 event) | Akuisisi langsung probe USG *wireless* SonoStar | Video klinis dinamis (probe diam, gerak lateral, kompresi, angkat probe) untuk evaluasi temporal & ketahanan fisik SM-T295. |

### Rekomendasi Visual / Layout
- Judul `DATASET` kapital besar rata kanan atas.
- Tabel 5 kolom bersih memanjang penuh dari kiri ke kanan dengan garis batas horizontal dan vertikal berwarna biru tua tipis.

### Speaker Notes (Catatan Presentasi)
> "Untuk mengevaluasi sistem secara menyeluruh, kami menggunakan empat kelompok dataset. Dataset pertama adalah dataset segmentasi poligon vena sebanyak 4.256 citra yang telah kami audit integritasnya dengan 0 persen kebocoran data antar split. Dataset kedua adalah versi bersih dengan tambahan 54 citra hard-negative seperti probe di udara dan jaringan non-vaskular. Dataset ketiga berisi 61 frame negatif murni untuk menguji kekebalan sistem terhadap false alarm. Sedangkan dataset keempat adalah rekaman video klinis USG SonoStar nyata, mencakup 199 frame bersih untuk A/B testing deterministik dan video jangka panjang lebih dari 10 menit untuk validasi ketahanan fisik pada tablet Android."

---

## Slide 9: SPESIFIKASI PERANGKAT UJI

### Konten Utama Slide

**Tabel 1 — Perangkat Pengembangan & Pelatihan (Laptop/PC):**

| Deskripsi | Spesifikasi |
| :--- | :--- |
| Processor | `[Diisi spesifikasi CPU laptop Anda]` |
| RAM | `[Diisi kapasitas RAM laptop Anda]` |
| GPU | `[Diisi GPU laptop / Google Colab T4]` |
| Sistem Operasi | Windows (64-bit) |

**Tabel 2 — Perangkat Lunak & Library Utama:**

| Deskripsi | Spesifikasi |
| :--- | :--- |
| IDE & Build Tool | Android Studio / Gradle 8.9 |
| Bahasa & Android SDK | Java 8 (`compileSdk 34`, `minSdk 26`, `targetSdk 34`) |
| ML Inference Engine | TensorFlow Lite `2.14.0` & TFLite Support `0.4.4` |
| Computer Vision Library | OpenCV Android `4.9.0` |
| Pelatihan & Evaluasi | Python 3, PyTorch, Ultralytics YOLOv8 |

**Tabel 3 — Perangkat Target Uji Fisik (Edge Device & Probe):**

| Deskripsi | Spesifikasi |
| :--- | :--- |
| Perangkat Target | Samsung Galaxy Tab A 8.0 (2019) LTE (`SM-T295`) |
| Chipset & CPU | Qualcomm Snapdragon 429, 4× ARM Cortex-A53 @ 1.95 GHz |
| GPU & OS | Adreno 504, Android 11 (API 30) |
| Perangkat USG | Wireless Ultrasound Probe SonoStar (`D:20mm`, 1280×800) |

### Rekomendasi Visual / Layout
- Judul `SPESIFIKASI PERANGKAT UJI` besar di pojok kanan atas.
- 3 tabel kecil terpisah mengikuti komposisi Slide 9 referensi: Tabel 1 di kiri atas, Tabel 3 di kiri bawah, dan Tabel 2 di kanan tengah.
- Balok aksen biru vertikal di sisi paling kanan slide.

### Speaker Notes (Catatan Presentasi)
> "Berikut adalah spesifikasi perangkat keras dan perangkat lunak yang digunakan dalam pengujian. Untuk pengembangan aplikasi Android, kami menggunakan Java 8 dengan target SDK 34, TensorFlow Lite 2.14.0 untuk inferensi model, serta OpenCV Android 4.9.0 untuk pembanding eksperimen optical flow. Seluruh pengujian performa runtime dan validasi ketahanan jangka panjang dijalankan langsung pada perangkat target fisik, yaitu tablet Samsung Galaxy Tab A 8.0 SM-T295 dengan chipset Qualcomm Snapdragon 429 quad-core Cortex-A53 dan Android 11 yang dipasangkan dengan probe USG wireless SonoStar pada profil kedalaman 20 milimeter."

---

## Slide 10: PRA-PEMROSESAN CITRA & PERBAIKAN MASK

### Konten Utama Slide

| Before (Kondisi Awal / Mentah) | After (Setelah Pra-pemrosesan & Perbaikan) |
| :--- | :--- |
| **1. Frame Layar Penuh (1280×800):** Berisi menu UI biru SonoStar, teks status, dan tombol kontrol yang mengganggu deteksi AI serta berisiko memicu *self-overlay feedback*. | **Smart ROI Cropping & `FrameSource`:** Area scan USG dipotong presisi dari frame murni sebelum compositing UI, menghilangkan gangguan menu dan 100% bebas *overlay feedback*. |
| **2. Citra ROI Persegi Panjang (RGB HWC 0–255):** Rasio aspek tidak seragam dan format warna berbeda dengan standar pelatihan PyTorch. | **Letterbox 320×320 + Normalisasi NCHW `[1, 3, 320, 320]`:** Rasio vena terjaga tanpa distorsi gepeng, nilai piksel dinormalisasi ke `[0.0, 1.0]` Float32 sesuai kontrak PyTorch (`IoU = 1.0000`). |
| **3. Bug Stretching Mask 80×80 Penuh:** Bitmap *prototype* 80×80 diregangkan langsung ke *bounding box*, menyebabkan **97.6% area transparan kosong** dan mask menyusut di pojok kotak. | **Cropped Mask Decoding 1:1 + Kontur Dinding Vena:** Mask dipotong persis seukuran `cropW × cropH` di *prototype space* sehingga mengisi lumen 100% proporsional, lalu diekstrak komponen terbesarnya oleh `DepthCalibration` untuk mengukur kedalaman dinding anterior, pusat, dan posterior. |

### Rekomendasi Visual / Layout
- Judul `PRA-PEMROSESAN CITRA` kapital tebal di tengah atas.
- Tabel 2 kolom (`Before` | `After`) dengan header abu-abu di tengah slide. Dapat dilengkapi potongan gambar kecil `model_input_no_overlay.png` atau ilustrasi sebelum-sesudah perbaikan mask.
- Garis aksen biru di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Pada tahap pra-pemrosesan dan decoding, kami melakukan tiga transformasi krusial. Pertama, layar penuh 1280 kali 800 dipotong ke area ROI citra USG murni agar menu SonoStar tidak mengganggu model. Kedua, ROI diubah ukurannya dengan metode letterbox 320 kali 320 dan dikonversi secara manual di level ByteBuffer Java ke format NCHW Float32 agar 100 persen konsisten dengan model PyTorch. Ketiga, kami menemukan dan memperbaiki bug kritis pada kode lama di mana bitmap prototype 80 kali 80 diregangkan penuh ke dalam bounding box sehingga 97,6 persen area kosong dan mask tampak menyusut. Dengan cropped mask decoding 1 banding 1, mask kini mengisi lumen vena secara presisi dan digunakan oleh kelas DepthCalibration untuk menghitung kedalaman dinding vena."

---

## Slide 11: DETAIL PENGUJIAN — YOLOv8n-seg FP32 (AKURASI & KONSISTENSI)

### Konten Utama Slide
**Label Sisi Kanan:**  
*Evaluasi Akurasi Statis (Test 177 & Val 355 Citra) + Konsistensi PyTorch vs TFLite*

**Tabel 1 — Metrik Deteksi & Segmentasi (`YoloV8_320_best.pt`):**

| Split & Tugas | Precision (%) | Recall (%) | mAP@50 (%) | mAP@50-95 (%) |
| :--- | :---: | :---: | :---: | :---: |
| Test Set — Bounding Box | 91.40 | 83.70 | **92.20** | 63.40 |
| Test Set — Mask Segmentasi | 88.60 | 88.10 | **92.90** | 61.50 |
| Val Set — Bounding Box | 86.50 | 82.20 | 84.50 | 60.90 |
| Val Set — Mask Segmentasi | 87.00 | 82.80 | 85.10 | 57.80 |

**Metrik Tambahan (Test Set 177 Citra & Provenance 50 Sampel):**
- **Detection Presence Rate:** 91.0% (161/177) | **Mean Dice (DSC):** **0.8047** | **Mean Mask IoU:** **0.7451**
- **Konsistensi PyTorch vs TFLite FP32:** Mean BBox IoU = **1.0000**, Diff Conf = **0.0000**, Centroid Dist = **0.00 px** *(Identik Sempurna)*.

### Rekomendasi Visual / Layout
- Judul `YOLOv8n-seg FP32` tebal di kiri atas.
- Tabel metrik di kanan atas, *grouped bar chart* (Precision, Recall, mAP@50, mAP@50-95 untuk Test Box, Test Mask, Val Box, Val Mask) di kiri bawah, dan teks besar deskripsi skenario di kanan bawah (mengikuti persis layout Slide 11 referensi).

### Speaker Notes (Catatan Presentasi)
> "Masuk ke bagian detail pengujian model. Slide pertama menampilkan hasil evaluasi akurasi statis model baseline YOLOv8n-seg 320 FP32. Pada 177 citra test set independen, model mencapai mAP@50 sebesar 92,2 persen untuk bounding box dan 92,9 persen untuk mask segmentasi, dengan nilai Dice Coefficient 0,8047 dan Mask IoU 0,7451. Kami juga melakukan uji konsistensi numerik berpasangan antara checkpoint PyTorch dan file YoloV8_320.tflite di Android, yang terbukti 100 persen identik dengan BBox IoU 1,0000 dan selisih koordinat 0 piksel."

---

## Slide 12: DETAIL PENGUJIAN — OPTIMASI RUNTIME TFLITE (SM-T295)

### Konten Utama Slide
**Label Sisi Kanan:**  
*Benchmark 200 Steady-State Frames pada Samsung SM-T295*

**Tabel Konfigurasi Runtime TFLite (`YoloV8_320.tflite`):**

| Konfigurasi Runtime | Threads / Delegate | Init (ms) | Inference Median (ms) | Pipeline Median (ms) | Actual FPS |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Config A (Baseline)** | 4T, XNNPACK=true | 114.69 | 372.67 | 383.25 | 2.40 |
| **Config B1** | 3T, XNNPACK=true | 81.52 | 372.71 | 382.82 | 2.49 |
| **Config B2** | 2T, XNNPACK=true | 124.51 | 371.98 | 381.99 | 2.61 |
| **Config B3 (Peak)** | 4T, XNNPACK=false | **24.30** | **307.47** | **316.88** | **3.09** |
| **Config B6** | 4T, NNAPI Delegate | 150.39 | 371.92 | 381.63 | 2.62 |

*(Seluruh konfigurasi mempertahankan 100% deteksi dan IoU terhadap baseline = 1.000).*

### Rekomendasi Visual / Layout
- Judul `TFLITE RUNTIME` tebal di kiri atas.
- Tabel hasil di kanan atas, *grouped bar chart* perbandingan latensi inferensi, latensi pipeline, dan FPS di kiri bawah, serta label skenario di kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Selanjutnya kami menguji berbagai konfigurasi runtime TensorFlow Lite langsung di Samsung SM-T295 selama 200 frame steady-state setelah 30 frame warm-up. Pada percobaan awal, menonaktifkan XNNPACK dengan 4 thread CPU pada Config B3 berhasil menurunkan median inferensi dari 372 milidetik menjadi 307 milidetik dan meningkatkan throughput ke 3,09 FPS. Sementara NNAPI Delegate pada Snapdragon 429 tidak memberikan percepatan berarti karena perangkat ini tidak memiliki NPU terdedikasi."

---

## Slide 13: DETAIL PENGUJIAN — REPRODUCIBILITY & STABILITAS TERMAL

### Konten Utama Slide
**Label Sisi Kanan:**  
*Uji Reproduksibilitas 3 Repetisi (Config A vs Config B3)*

**Tabel Uji Berulang & Thermal Throttling (SM-T295):**

| Repetisi & Konfigurasi | Median Inferensi (ms) | Pipeline p95 (ms) | Actual FPS | Suhu Baterai (°C) | PSS RAM (MB) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| Rep 1 — Config A (XNNPACK) | 370.96 | 384.95 | **2.62** | 25.3 → 25.7 | 128 |
| Rep 1 — Config B3 (No-XNNPACK) | 304.20 | 371.90 | **3.10** | 25.7 → 25.9 | 159 |
| Rep 2 — Config B3 (No-XNNPACK) | **1048.86** | **1307.08** | **0.94** | 25.9 → 27.7 | 191 |
| Rep 2 — Config A (XNNPACK) | 480.29 | 570.22 | 2.00 | 27.7 → 28.3 | 179 |
| Rep 3 — Config A (XNNPACK) | 372.56 | 487.83 | **2.54** | 28.3 → 28.4 | 210 |
| Rep 3 — Config B3 (No-XNNPACK) | **1037.68** | **1133.34** | **0.97** | 28.4 → 28.8 | 207 |

### Rekomendasi Visual / Layout
- Judul `THERMAL & REPRODUCIBILITY` di kiri atas.
- Tabel di kanan atas, *grouped bar chart* perbandingan FPS dan Latensi Rep 1–3 antara Config A dan Config B3 di kiri bawah (terlihat jelas lonjakan latensi B3 ke >1000 ms pada Rep 2 & 3), dan label skenario di kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Namun saat kami melakukan uji reproduksibilitas berulang sebanyak 3 repetisi untuk memverifikasi kestabilan jangka panjang, kami menemukan temuan penting: Config B3 tanpa XNNPACK memang cepat pada repetisi pertama di 3,10 FPS, tetapi langsung mengalami thermal throttling parah pada repetisi kedua dan ketiga hingga latensinya melonjak di atas 1.000 milidetik atau turun ke 0,94 FPS. Sebaliknya, XNNPACK jauh lebih stabil secara termal pada arsitektur Cortex-A53."

---

## Slide 14: DETAIL PENGUJIAN — HARD-NEGATIVE RETRAINING (STATIS)

### Konten Utama Slide
**Label Sisi Kanan:**  
*Evaluasi pada Clean Test Set (579 Citra) & 61 Frame Negatif*

**Tabel Perbandingan Model Statis (PyTorch):**

| Metrik Evaluasi | Baseline (`YoloV8_320_best`) | Hard-Neg (`YoloV8_320_clean_hardneg`) | Selisih (Delta) |
| :--- | :---: | :---: | :---: |
| **Box Precision (%)** | 87.05 | **90.74** | +3.69% |
| **Box Recall (%)** | **86.04** | 85.69 | -0.35% |
| **Box mAP@50 (%)** | 86.36 | **91.97** | +5.61% |
| **Seg Precision (%)** | 87.23 | **90.37** | +3.14% |
| **Seg mAP@50 (%)** | 86.87 | **92.03** | +5.16% |
| **Dice Coefficient** | 0.7718 | **0.7757** | +0.0039 |
| **Mean Conf pada FP (61 Frame Negatif)** | 0.8520 | **0.7946** | -0.0574 |

### Rekomendasi Visual / Layout
- Judul `HARD-NEGATIVE RETRAINING` di kiri atas.
- Tabel perbandingan di kanan atas, *grouped bar chart* metrik Box & Seg antara Baseline vs Retrained di kiri bawah, dan label skenario uji di kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Untuk menekan false positive secara intrinsik, kami melatih ulang model dengan menambahkan 54 citra hard-negative ke dalam dataset bersih. Secara statis pada 579 citra test set, model hasil retraining menunjukkan peningkatan signifikan: Box Precision naik dari 87,05 persen menjadi 90,74 persen, dan mAP@50 naik lebih dari 5 persen menjadi 91,97 persen dengan recall yang tetap terjaga di 85,69 persen."

---

## Slide 15: DETAIL PENGUJIAN — A/B REPLAY KLINIS ON-DEVICE

### Konten Utama Slide
**Label Sisi Kanan:**  
*Uji A/B Identik 199 Frame Bersih (`RecordedVideoFrameSource`, 0 Hash Mismatch)*

**Tabel Kiri — Baseline FP32 (`YoloV8_320.tflite`) vs Tabel Kanan — Hard-Neg FP32:**

| Metrik On-Device (SM-T295) | Baseline FP32 (`YoloV8_320.tflite`) | Hard-Neg FP32 (`YoloV8_320_clean_hardneg`) |
| :--- | :---: | :---: |
| **True Positives (Target Valid: 111)** | **111 / 111 (100%)** | **111 / 111 (100%)** |
| **False Positives (Target Absen: 88)** | **6 frame** | 48 frame |
| **Precision pada Video Replay (%)** | **94.87%** | 69.81% |
| **Mean Matched Centroid Error (px)** | **0.71 px** | 2.75 px |
| **Mean Confidence saat Hadir** | **0.832** | 0.725 |
| **Mean Pipeline Latency (ms)** | **324.96 ms** | 350.75 ms |

### Rekomendasi Visual / Layout
- Mengikuti pola 2 sisi (Slide 15 referensi): Judul `A/B MODEL REPLAY` di atas, ringkasan perbandingan angka kunci + 2 grafik batang berdampingan (kiri: Precision/Recall/Presence; kanan: False Positives & Centroid Error).

### Speaker Notes (Catatan Presentasi)
> "Namun kami tidak langsung mengganti model produksi hanya berdasarkan skor test set statis. Kami menguji kedua model secara A/B pada 199 frame video klinis bersih langsung di perangkat SM-T295 dengan hash input yang 100 persen identik. Hasilnya sangat menentukan: meskipun sama-sama mencapai recall 100 persen, model hard-negative justru memunculkan 48 false positives saat vena tidak ada, sedangkan model baseline lama hanya 6 false positives dengan precision 94,87 persen, error centroid hanya 0,71 piksel, dan latensi lebih cepat. Oleh karena itu, model baseline YoloV8_320.tflite tetap dipertahankan sebagai model produksi."

---

## Slide 16: DETAIL PENGUJIAN — ARSITEKTUR PEMBANDING (YOLOv26 & INT8)

### Konten Utama Slide
**Label Sisi Kanan:**  
*Eksperimen Model Alternatif (`YoloV26_320.tflite`) & Evaluasi Kuantisasi INT8*

**Tabel Pengujian Alternatif Model & Kuantisasi:**

| Kandidat Model | Ukuran (MB) | Median Pipeline (ms) | Actual FPS | IoU vs Baseline | Keputusan Produksi |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **`YoloV8_320.tflite` (FP32)** | 12.60 | 316.88 – 383.25 | 2.40 – 3.09 | **1.000** | **DIPILIH (Produksi)** |
| **`YoloV26_320.tflite` (4T XNNPACK)** | 10.54 | 331.51 | 3.01 | 0.557 | Ditolak (IoU turun drastis) |
| **`YoloV26_320.tflite` (3T XNNPACK)** | 10.54 | 331.90 | 3.01 | 0.557 | Ditolak (IoU turun drastis) |
| **Full-Integer INT8 PTQ** | ~3.5 (target) | *Gagal Ekspor* | *N/A* | *Unverified* | **Ditolak Terkontrol** |

**Alasan Penolakan Terkontrol INT8 (`int8_production_decision.md`):**
- Konversi *full-integer* gagal pada pemeriksaan konsistensi skala operator TFLite `CONCATENATION`.
- Citra kalibrasi belum memiliki label terverifikasi sehingga klaim akurasi INT8 belum dapat dipertanggungjawabkan secara klinis.

### Rekomendasi Visual / Layout
- Judul `YOLOv26 & INT8` di kiri atas.
- Tabel di kanan atas, *grouped bar chart* membandingkan FPS dan IoU antara YOLOv8 FP32 vs YOLOv26 (B4 & B5) di kiri bawah, dan kotak catatan penolakan terkontrol INT8 di kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Kami juga mengevaluasi kandidat model lain yaitu YoloV26_320 dan rencana kuantisasi Full-Integer INT8. YoloV26 memang berjalan lebih cepat di 3,01 FPS dengan ukuran lebih kecil, tetapi IoU-nya terhadap baseline anjlok ke 0,557 sehingga tidak layak secara klinis. Sementara untuk kuantisasi INT8, proses ekspor full-integer menemui kendala scale-consistency pada layer CONCATENATION TFLite dan ketiadaan split kalibrasi berlabel, sehingga kami mengambil keputusan rekayasa yang aman untuk tetap mempertahankan model FP32."

---

## Slide 17: DETAIL PENGUJIAN — ADAPTIVE EMA & LUCAS-KANADE OPTICAL FLOW

### Konten Utama Slide
**Label Sisi Kanan:**  
*Evaluasi Stabilisasi Temporal Tahap Awal pada Video USG Klinis*

**Tabel Kiri — Adaptive EMA (`ALPHA_STILL=0.20, FAST=1.00`):**

| Metrik Evaluasi | Hasil Terukur |
| :--- | :---: |
| Reduksi Jitter (Probe Diam) | **72.5%** (3.69 → 1.02 px) |
| Mean Centroid Error (Dinamis) | 11.58 px (*phase lag*) |
| Bounding Box IoU | 0.747 |
| Drift Events (>30 px) | 4 kali |
| Max Ghost Duration | 541.7 ms |

**Tabel Kanan — Lucas–Kanade Optical Flow (`OpenCV 4.9.0`):**

| Metrik Evaluasi | Hasil Terukur |
| :--- | :---: |
| Mean Centroid Error | **17.44 px** (Terburuk) |
| Max Centroid Error | **79.20 px** |
| Bounding Box IoU | **0.644** |
| Fatal Drift Events (>30 px) | **11 kali** (*speckle drift*) |
| Max Ghost Duration & Overhead | **2.083 ms** / **6.265 ms** |

### Rekomendasi Visual / Layout
- Mengikuti pola 2 tabel + 2 grafik (Slide 17 referensi): Judul `ADAPTIVE EMA & OPTICAL FLOW` di atas, tabel & grafik Adaptive EMA di kiri, tabel & grafik Lucas–Kanade di kanan.

### Speaker Notes (Catatan Presentasi)
> "Beralih ke pengujian stabilisasi temporal. Pada tahap awal, kami menguji Adaptive EMA dan Lucas-Kanade Optical Flow. Adaptive EMA mampu meredam jitter saat probe diam sebesar 72,5 persen, namun menimbulkan keterlambatan posisi atau phase lag hingga 11,58 piksel saat probe bergerak. Sementara Lucas-Kanade Optical Flow justru mengalami kegagalan fundamental pada citra USG: karena fenomena acoustic speckle decorrelation, titik fitur terseret jaringan di luar vena hingga terjadi 11 kali drift fatal dengan error maksimal 79,2 piksel, ghosting lebih dari 2 detik saat probe diangkat, serta beban komputasi 6,26 milidetik per frame."

---

## Slide 18: DETAIL PENGUJIAN — BOUNDED KALMAN FILTER

### Konten Utama Slide
**Label Sisi Kanan:**  
*8-State Constant-Velocity Decoupled 1D Filter (Zero-GC, Horizon 600 ms)*

**Tabel Evaluasi Bounded Kalman Filter (`VeinKalmanTracker.java`):**

| Metrik Evaluasi | Nilai Terukur | Keterangan Klinis |
| :--- | :---: | :--- |
| **Mean Centroid Error** | **7.86 px** | 2.2× lebih presisi dari Optical Flow |
| **Max Centroid Error** | **25.17 px** | Identik dengan batas error RAW (24.80 px) |
| **Bounding Box IoU** | **0.803** | Overlap lumen tetap tinggi (>80%) |
| **Jitter / Roughness** | **0.44 px/f** | Mereduksi jitter RAW hingga **71.6%** |
| **Drift (>30 px) / Jumps (>40 px)** | **0 / 0 kali** | Bebas *speckle drift* & bebas lonjakan |
| **Max Ghost Duration** | **375.0 ms** | Terminasi ketat di bawah 500 ms |
| **Compute Overhead** | **0.014 ms** | **450× lebih cepat** dari Optical Flow |

### Rekomendasi Visual / Layout
- Judul `BOUNDED KALMAN FILTER` di kiri atas.
- Tabel hasil di kanan atas, *bar chart* performa Kalman terhadap batas target klinis di kiri bawah, dan teks deskripsi singkat di kanan bawah.

### Speaker Notes (Catatan Presentasi)
> "Untuk mengatasi kegagalan Optical Flow, kami membangun Bounded Constant-Velocity Kalman Filter 8-state yang di-decouple menjadi empat sub-filter skalar 1D tanpa alokasi heap atau Zero-GC. Dengan memposisikan YOLOv8 sebagai satu-satunya otoritas target dan membatasi horizon prediksi, Kalman Filter menurunkan mean error ke 7,86 piksel, menjaga IoU di 0,803, mereduksi jitter sebesar 71,6 persen, menghasilkan 0 kali drift, memutus ghosting dalam 375 milidetik, dan hanya memakan waktu komputasi 14 mikrodetik per frame."

---

## Slide 19: DETAIL PENGUJIAN — ANTI-BLINK STATE MACHINE & INTERPOLASI DISPLAY

### Konten Utama Slide
**Kiri — Uji Coast Window (`AntiBlinkStateMachine.java`):**

| Coast Window | Blink Count | Max Hidden Target | Max Ghost (ms) | Total Ghost (ms) |
| :--- | :---: | :---: | :---: | :---: |
| **1.0× = 344 ms (Dipilih)** | **0** | **0 ms** | **1.019,52** | **3.061,80** |
| 1.5× = 516 ms | 0 | 0 ms | 1.019,52 | 3.061,80 |
| 2.0× = 687 ms | 0 | 0 ms | 1.367,62 | 4.157,59 |

**Kanan — Uji Display Interpolation (`OverlayView.java`, 60 Hz):**

| Durasi Transisi | Mean Display Step | Step > 10 px | Max Visual Lag | Akurasi Detektor Berubah? |
| :--- | :---: | :---: | :---: | :---: |
| Tanpa Interpolasi | 5.187 px | 6 | 0 px | Tidak |
| 50 ms | 1.749 px | 7 | 40.32 px | Tidak |
| **75 ms (Dipilih)** | **1.052 px** | **5** | **48.77 px** | **Tidak (Reduksi 79.7%)** |
| 100 ms | 0.877 px | 6 | 50.40 px | Tidak |

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 19 referensi (2 dataset/skenario berdampingan): Judul `ANTI-BLINK & INTERPOLATION` di tengah atas; sisi kiri menampilkan tabel & grafik Coast Window (1.0×, 1.5×, 2.0×), sisi kanan menampilkan tabel & grafik Display Interpolation (None, 50 ms, 75 ms, 100 ms).

### Speaker Notes (Catatan Presentasi)
> "Pada tahap penyempurnaan produksi akhir, kami menyederhanakan state machine menjadi empat state minimal: SEARCH, LOCKED, COAST, dan LOST agar koordinat detektor tetap 100 persen murni dari YOLO. Hasil uji coba coast window menunjukkan bahwa durasi 1 kali median interval inferensi, yaitu 344 milidetik, sudah cukup menghasilkan 0 kedipan tanpa menambah durasi ghost seperti pada 687 milidetik. Selain itu, kami menambahkan interpolasi visual khusus di lapisan tampilan selama 75 milidetik yang terbukti memangkas langkah gerak kasar layar sebesar 79,7 persen tanpa sedikit pun mengubah koordinat asli detektor."

---

## Slide 20: DETAIL PENGUJIAN — VALIDASI FISIK JANGKA PANJANG (10 MENIT SM-T295)

### Konten Utama Slide
**Kiri — RAW Long-Run Validation (10.70 Menit / 1.525 Inferensi):**

| Metrik Fisik SM-T295 | Hasil Terukur |
| :--- | :---: |
| Durasi Replay Bersih | **641.98 detik (10.70 menit)** |
| Inference Median / Mean | 340.37 ms / 387.90 ms |
| Inference p95 / Max | 560.18 ms / 2.173,60 ms |
| Fresh Inference FPS | **2.375 FPS** |
| Suhu Akhir / Thermal Status | **31.3°C / 0 (Normal)** |

**Kanan — Full Temporal Pipeline Long-Run (10.53 Menit / 1.700 Event):**

| Metrik Pipeline Produksi | Hasil Terukur |
| :--- | :---: |
| Durasi & Jumlah Baris Log | **631.79 detik / 1.700 event** |
| Fresh-Result p50 / p95 | **367.51 ms / 385.30 ms** |
| Distribusi State (S/L/C/Lost) | 47 / 629 / 77 / 947 |
| Bbox/Mask Mismatch | **0 kejadian** |
| Numeric Depth Setelah LOST | **0 kejadian (`Depth: --`)** |
| Suhu Akhir / Crash / ANR | **31.2°C / 0 Crash / 0 ANR** |

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 20 referensi: Judul `LONG-RUN VALIDATION (SM-T295)` di tengah atas; sisi kiri tabel & grafik latensi RAW 10.70 menit, sisi kanan tabel & grafik distribusi state & latensi pipeline temporal 10.53 menit.

### Speaker Notes (Catatan Presentasi)
> "Untuk menguji ketahanan aplikasi dalam skenario penggunaan klinis berkelanjutan, kami menjalankan pengujian fisik langsung di tablet Samsung SM-T295 selama lebih dari 10 menit berturut-turut menggunakan RecordedVideoFrameSource. Pada uji full temporal pipeline selama 10,53 menit dengan 1.700 event terekam, latensi p50 stabil di 367,5 milidetik, p95 sangat rapat di 385,3 milidetik, tidak ditemukan satu pun mismatch antara bounding box dan mask segmentasi, tidak ada nilai kedalaman numerik yang bocor setelah status LOST, suhu baterai stabil di 31,2 derajat Celcius dengan thermal status 0, serta tanpa crash maupun ANR."

---

## Slide 21: PERBANDINGAN SELURUH METODE — AKURASI LOKALISASI

### Konten Utama Slide
**Sub-judul:** *Skenario 1 — Perbandingan Akurasi Posisi & Overlap (RAW, EMA, LK, Kalman)*

| Metode Temporal | Mean Centroid Error (px) | Max Centroid Error (px) | Bounding Box IoU (%) |
| :--- | :---: | :---: | :---: |
| **Mode A: RAW YOLO** | **5.89** | **24.80** | **85.40** |
| **Mode B: Adaptive EMA** | 11.58 | 31.99 | 74.70 |
| **Mode C: LK Optical Flow** | 17.44 | 79.20 | 64.40 |
| **Mode D: Bounded Kalman** | **7.86** | **25.17** | **80.30** |

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 21 referensi: Judul `PERBANDINGAN SELURUH METODE` besar di kanan atas + sub-judul `Akurasi Lokalisasi`.
- Dua panel berdampingan: Kiri (Tabel + Grafik Batang Error dalam piksel — semakin rendah semakin baik), Kanan (Tabel + Grafik Batang BBox IoU % — semakin tinggi semakin baik).

### Speaker Notes (Catatan Presentasi)
> "Empat slide berikutnya merangkum perbandingan seluruh metode dan model secara berdampingan. Pada aspek akurasi lokalisasi, Mode A RAW menjadi acuan ideal dengan mean error 5,89 piksel dan IoU 85,4 persen. Bounded Kalman Filter menempati posisi terbaik di antara seluruh metode pelacakan dengan error hanya 7,86 piksel dan IoU 80,3 persen, jauh mengungguli Adaptive EMA dan Lucas-Kanade Optical Flow yang anjlok ke IoU 64,4 persen."

---

## Slide 22: PERBANDINGAN SELURUH METODE — STABILITAS GERAK & KEAMANAN KLINIS

### Konten Utama Slide
**Sub-judul:** *Skenario 2 — Jitter, Drift Events, Visual Jumps & Max Ghost Duration*

| Metode Temporal | Jitter (px/frame) | Drift Events (>30 px) | Visual Jumps (>40 px) | Max Ghost Duration (ms) |
| :--- | :---: | :---: | :---: | :---: |
| **Mode A: RAW YOLO** | 1.55 | **0** | **0** | **166.7** |
| **Mode B: Adaptive EMA** | **0.42** | 4 | **0** | 541.7 |
| **Mode C: LK Optical Flow** | 8.36 | **11** | **3** | **2.083,3** |
| **Mode D: Bounded Kalman** | **0.44** | **0** | **0** | **375.0** |

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 22 referensi: Judul `PERBANDINGAN SELURUH METODE` + sub-judul `Stabilitas & Keamanan Klinis`.
- Panel kiri: Tabel & Grafik Jitter serta jumlah Drift/Jump; Panel kanan: Grafik perbandingan Max Ghost Duration (ms) yang memperlihatkan lonjakan ekstrem Optical Flow (>2.000 ms) dibanding Kalman (375 ms).

### Speaker Notes (Catatan Presentasi)
> "Pada aspek stabilitas gerak dan keamanan klinis, Bounded Kalman Filter mampu mereduksi jitter dari 1,55 menjadi 0,44 piksel per frame tanpa menimbulkan satu pun kejadian drift maupun lonjakan visual. Hal yang paling krusial untuk keamanan medis adalah durasi ghosting: Optical Flow meninggalkan kotak palsu hingga lebih dari 2 detik saat probe diangkat, sedangkan Kalman memutusnya dalam 375 milidetik."

---

## Slide 23: PERBANDINGAN SELURUH KONFIGURASI — LATENSI & BEBAN KOMPUTASI

### Konten Utama Slide
**Sub-judul:** *Skenario 3 — Efisiensi Runtime TFLite & Overhead Komputasi Temporal*

**Kiri — Perbandingan Runtime TFLite (SM-T295):**

| Konfigurasi | Median Pipeline (ms) | Actual FPS | Stabilitas Termal |
| :--- | :---: | :---: | :---: |
| CPU 4T + XNNPACK (A) | 383.25 | 2.40 – 2.62 | **Stabil** |
| CPU 2T + XNNPACK (B2) | 381.99 | 2.61 | Stabil |
| CPU 4T No-XNNPACK (B3) | 316.88 → 1061.10 | 3.09 → 0.94 | **Throttling** |
| NNAPI Delegate (B6) | 381.63 | 2.62 | Stabil |

**Kanan — Compute Overhead Temporal per Frame:**

| Metode | Overhead (ms) | Efisiensi |
| :--- | :---: | :--- |
| RAW YOLO | 0.000 | Baseline |
| Adaptive EMA | 0.010 | Sangat Ringan |
| **Bounded Kalman / Anti-Blink** | **0.014** | **450× lebih cepat dari LK** |
| LK Optical Flow | **6.265** | Berat pada CPU Cortex-A53 |

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 23 referensi: Judul `PERBANDINGAN SELURUH KONFIGURASI` + sub-judul `Latensi & Overhead Komputasi`.
- Panel kiri: Tabel & Grafik batang perbandingan FPS & Pipeline Latency antar runtime; Panel kanan: Tabel & Grafik batang perbandingan Compute Overhead temporal (ms).

### Speaker Notes (Catatan Presentasi)
> "Dari sisi efisiensi komputasi, perbandingan runtime menunjukkan bahwa CPU dengan XNNPACK menjaga stabilitas termal jangka panjang pada tablet SM-T295. Sementara pada lapisan temporal, baik Bounded Kalman maupun Anti-Blink State Machine hanya memerlukan overhead sekitar 14 mikrodetik per frame—450 kali lebih ringan dibandingkan Lucas-Kanade Optical Flow yang menyita 6,26 milidetik."

---

## Slide 24: PERBANDINGAN SELURUH MODEL — PEMILIHAN MODEL PRODUKSI FINAL

### Konten Utama Slide
**Sub-judul:** *Skenario 4 — Evaluasi Menyeluruh Kandidat Model Android (`SM-T295`)*

| Model TFLite (320×320 FP32) | Precision Replay (%) | Recall Replay (%) | False Positives (88 Frame) | Centroid Error (px) | Mean Pipeline (ms) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **`YoloV8_320.tflite` (Terpilih)** | **94.87** | **100.00** | **6** | **0.71** | **324.96** |
| `YoloV8_320_clean_hardneg_fp32.tflite` | 69.81 | 100.00 | 48 | 2.75 | 350.75 |
| `YoloV26_320.tflite` | *IoU 0.557* | *N/A* | *N/A* | *Deviasi Tinggi* | 331.51 |

**Konfigurasi Produksi Final Terkunci (`final_production_configuration.md`):**
- Model: `YoloV8_320.tflite` (FP32, 320×320) | Temporal: `MINIMAL_ANTIBLINK` (Coast **344 ms**) | Display Interp: **75 ms** | Hysteresis: **0.55 / 0.40** | Kalibrasi: `SM_T295_D20` (`D:20mm`).

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 24 referensi: Judul `PERBANDINGAN SELURUH MODEL` + sub-judul `Pemilihan Model Produksi`.
- Kiri: Tabel & Grafik batang Precision & Recall; Kanan: Grafik batang False Positives & Mean Pipeline Latency, diikuti pita ringkasan konfigurasi final di bawah.

### Speaker Notes (Catatan Presentasi)
> "Sebagai rangkuman pemilihan model, YoloV8_320.tflite terbukti unggul secara menyeluruh pada pengujian video klinis langsung di perangkat Android dibandingkan model hasil retraining hard-negative maupun YoloV26. Oleh karena itu, konfigurasi produksi final kami kunci pada YoloV8_320.tflite FP32, dipadukan dengan mode Anti-Blink 344 milidetik, interpolasi display 75 milidetik, hysteresis 0,55 dan 0,40, serta profil kalibrasi kedalaman SM_T295_D20."

---

## Slide 25: APLIKASI ANDROID (PROTOTYPE)

### Konten Utama Slide
**Fitur Utama Aplikasi `UsgAndroidApp`:**
1. **Antarmuka Utama (`MainActivity`):** Panel status sistem real-time, tombol **MULAI DETEKSI** & **HENTIKAN**, serta alur perizinan otomatis (Overlay, Notifikasi, MediaProjection).
2. **Transparent Overlay Real-Time (`OverlayView`):**
   - Bounding Box *Vibrant Cyan* (`#00F0FF`) + Mask Segmentasi Lumen & Kontur Dinding Vena.
   - *Target Centroid Reticle* (titik merah + cincin putih) & Label Estimasi Kedalaman (`Depth: X.X mm`) di luar lumen agar tidak menutupi visual vena.
   - *Compact Bottom-Left HUD* (2 baris: State, Age, Confidence, Mode) dengan margin aman di atas toolbar SonoStar.
3. **Deterministic Replay & Runtime Switcher (`ReplayActivity` & ADB Broadcast):**
   - Mode pengujian video MP4 langsung tanpa *MediaProjection* (0% *self-feedback*).
   - Perpindahan mode temporal secara *live* (`RAW`, `EMA`, `LK`, `KALMAN`, `MINIMAL_ANTIBLINK`) + ekspor CSV telemetri otomatis (`PerformanceProfiler`).

### Rekomendasi Visual / Layout
- Mengikuti pola Slide 25 referensi (`WEBSITE`): Judul besar `APLIKASI ANDROID` di tengah atas.
- Tampilkan 2–3 *screenshot* perangkat tablet secara berdampingan di area tengah:
  1. Tampilan `MainActivity` (tema gelap `#1A1A2E`, tombol Mulai/Hentikan Deteksi).
  2. Tampilan *Live Overlay* di atas citra USG SonoStar (memperlihatkan kotak Cyan, mask lumen, label kedalaman `mm`, dan HUD pojok kiri bawah).
  3. (Opsional) Potongan `replay_model_input_02.png` dari folder `reports/` sebagai bukti input bersih bebas overlay.
- Garis aksen kuning keemasan di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Slide ini menampilkan prototipe aplikasi Android yang telah kami bangun dan jalankan di Samsung Galaxy Tab A. Antarmuka utamanya dirancang sederhana dengan tombol Mulai dan Hentikan Deteksi untuk mempermudah tenaga medis. Saat aktif, aplikasi menampilkan overlay transparan di atas layar USG SonoStar berisi kotak deteksi cyan berkontras tinggi, mask segmentasi lumen beserta kontur dinding vena, reticle titik tengah, serta estimasi kedalaman fisik dalam milimeter yang diletakkan di luar lumen agar tidak menghalangi pengamatan dokter. Selain itu, tersedia compact HUD di pojok kiri bawah serta mode ReplayActivity untuk pengujian deterministik tanpa MediaProjection."

---

## Slide 26: ANALISIS HASIL

### Konten Utama Slide
**Kartu 1 (Kiri Atas) — Keunggulan Model & Perbaikan Mask:**
> `YoloV8_320.tflite` (FP32) memberikan keseimbangan terbaik dengan **mAP@50 92.9%**, **Dice 0.8047**, dan **Precision Replay 94.87%**. Perbaikan *cropped mask decoding* 1:1 berhasil menghilangkan bug penyusutan mask 97.6% sehingga geometri dinding vena terbaca presisi.

**Kartu 2 (Kanan Atas) — Eliminasi Self-Overlay Feedback:**
> Audit Gate 1 membuktikan bahwa `MediaProjection` menangkap jendela *overlay*-nya sendiri. Pemisahan abstraksi `FrameSource` dengan `RecordedVideoFrameSource` memastikan input detektor 100% citra USG murni (SHA-256 terverifikasi identik).

**Kartu 3 (Kiri Bawah) — Keseimbangan Stabilitas & Akurasi Temporal:**
> Lucas–Kanade gagal akibat *ultrasound speckle drift* (11 drift, 2.083 ms ghost). Sebaliknya, *Anti-Blink State Machine* (coast 344 ms) + interpolasi visual 75 ms (serta opsi *Bounded Kalman*) mereduksi *display step* **79.7%** dan *jitter* **71.6%** tanpa menurunkan akurasi detektor.

**Kartu 4 (Kanan Bawah) — Ketahanan Fisik & Kalibrasi Kedalaman:**
> Uji fisik 10,53 menit (1.700 event) pada SM-T295 menunjukkan operasi stabil tanpa *crash/ANR*, suhu baterai terjaga di **31.2°C**, **0 bbox/mask mismatch**, dan **0 kebocoran angka kedalaman** setelah status `LOST` (`Depth: --`).

### Rekomendasi Visual / Layout
- Mengikuti persis Slide 26 referensi: Judul `ANALISIS HASIL` kapital tebal di kiri atas.
- Grid 2×2 berisi 4 kartu persegi panjang berwarna biru muda pastel (*light blue-grey*) dengan teks rata kiri yang padat dan sejajar.
- Garis aksen kuning keemasan di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Dari seluruh rangkaian eksperimen, terdapat empat poin analisis utama. Pertama, YoloV8_320.tflite FP32 merupakan model terbaik, dan perbaikan cropped mask decoding berhasil memulihkan akurasi visual segmentasi lumen secara penuh. Kedua, temuan audit Gate 1 soal self-overlay feedback berhasil diatasi pada lingkungan pengujian melalui pemisahan FrameSource. Ketiga, pendekatan berbasis otoritas YOLO dengan Anti-Blink 344 ms dan interpolasi 75 ms terbukti jauh lebih aman dan stabil dibandingkan Optical Flow yang rentan terhadap speckle drift. Keempat, validasi jangka panjang 10 menit langsung di perangkat fisik SM-T295 membuktikan sistem stabil secara termal, sinkron antara kotak, mask, dan kedalaman, serta bebas crash."

---

## Slide 27: KESIMPULAN & SARAN

### Konten Utama Slide
**Kiri (Kartu Kuning) — KESIMPULAN:**
> Sistem deteksi, segmentasi, dan estimasi kedalaman pembuluh vena berbasis **YOLOv8n-seg FP32 (`YoloV8_320.tflite`)**, **Kalibrasi Kedalaman Fisik (`SM_T295_D20`)**, dan **Stabilisasi Temporal Anti-Blink (Coast 344 ms + Interpolasi Display 75 ms)** berhasil diimplementasikan dan divalidasi pada tablet Android Samsung SM-T295. Sistem mencapai **mAP@50 92.9%**, **Precision Replay 94.87%**, mereduksi kekasaran gerak visual hingga **79.7%**, bebas *speckle drift*, serta berjalan stabil selama pengujian fisik **>10 menit** dengan **0 mismatch** antara bounding box, mask, dan pembacaan kedalaman.

**Kanan (2 Kartu Abu-abu) — SARAN:**
- **Kartu 1 (Kanan Atas):**  
  Menyelesaikan *blinded expert visual review* terhadap 113 klip event transisi (`COAST→LOST` dan `LOST→LOCKED`) bersama tenaga klinis serta melaksanakan uji penusukan jarum pada *phantom* gelatin pembuluh darah untuk validasi akurasi kedalaman fisik (mm) secara langsung.
- **Kartu 2 (Kanan Bawah):**  
  Mengintegrasikan SDK/callback *raw frame* resmi dari vendor probe USG untuk menghilangkan ketergantungan pada `MediaProjection` di mode produksi, serta mengeksplorasi ulang ekspor *Full-Integer INT8* menggunakan split kalibrasi berlabel dan graf yang kompatibel dengan kuantisasi untuk meningkatkan *throughput* FPS.

### Rekomendasi Visual / Layout
- Mengikuti persis Slide 27 referensi: Dua kolom sejajar dengan judul besar `KESIMPULAN` di kiri atas dan `SARAN` di kanan atas.
- Sisi kiri berisi 1 kartu besar berwarna kuning lembut; sisi kanan berisi 2 kartu bertumpuk berwarna abu-abu lembut.
- Garis aksen biru pekat di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Sebagai kesimpulan, seluruh komponen inti sistem—mulai dari detektor YOLOv8n-seg FP32, perbaikan mask decoding, kalibrasi kedalaman fisik SM_T295_D20, hingga stabilisasi temporal anti-blink—telah berhasil diimplementasikan dan teruji stabil di perangkat fisik Samsung SM-T295 selama lebih dari 10 menit tanpa crash maupun ketidakcocokan mask dan kedalaman. Untuk pengembangan dan penyempurnaan selanjutnya, kami menyarankan dua langkah prioritas: pertama, melaksanakan review visual ahli klinis pada 113 klip transisi serta uji tusuk phantom gelatin untuk memvalidasi akurasi kedalaman jarum secara langsung; dan kedua, mengupayakan akses raw frame melalui SDK vendor serta ekspor INT8 terkalibrasi di masa mendatang guna menaikkan FPS secara aman."

---

## Slide 28: TERIMA KASIH & SESI TANYA JAWAB

### Konten Utama Slide
**Sisi Kiri:**
- **TERIMA KASIH**
- **SESI TANYA JAWAB**

**Sisi Kanan (dengan Ikon):**
- 👤 **`[Nama Lengkap Anda]`**  
  `[NRP / NIM Anda]`
- 🎓 **Teknik Komputer — PENS**
- 📅 **Tahun Akademik 2026**

### Rekomendasi Visual / Layout
- Mengikuti persis Slide 28 referensi: 4 logo institusi di pojok kiri atas, teks besar `TERIMA KASIH` dan `SESI TANYA JAWAB` di sisi kiri, garis vertikal hitam pemisah di tengah, dan 3 baris identitas dengan ikon sederhana (orang, topi wisuda, kalender) di sisi kanan di atas motif gelombang tipis.
- Garis aksen biru keabu-abuan di bagian bawah slide.

### Speaker Notes (Catatan Presentasi)
> "Demikian presentasi progres Proyek Akhir yang dapat saya sampaikan. Terima kasih atas perhatian, bimbingan, dan waktu Bapak serta Ibu Dosen Pembimbing. Selanjutnya saya membuka sesi tanya jawab dan sangat mengharapkan masukan untuk penyempurnaan sistem serta laporan Proyek Akhir ini. Wassalamu'alaikum warahmatullahi wabarakatuh."
