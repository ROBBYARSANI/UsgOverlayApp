# BAB 2
# KAJIAN PUSTAKA

Bab ini membahas permasalahan utama dalam prosedur *venipuncture* pada pasien dengan *Difficult Venous Access* (DVA) serta tantangan implementasi sistem bantuan visual secara *real-time* pada perangkat *mobile edge* Android. Pembahasan diawali dengan deskripsi permasalahan secara terperinci, dilanjutkan dengan teori penunjang yang mencakup karakteristik citra ultrasonografi (USG) B-mode, sifat *speckle noise*, pra-pemrosesan citra *real-time* untuk *edge device*, arsitektur *deep learning* untuk segmentasi instansi pembuluh vena berbasis YOLOv8n-seg, mekanisme stabilisasi temporal (*Adaptive EMA*, *Optical Flow*, *Bounded Kalman Filter*, serta *Anti-Blink State Machine*), ekstraksi fitur geometris dan kalibrasi kedalaman fisik, inferensi *TensorFlow Lite*, serta metrik evaluasi kinerja sistem. Bab ini ditutup dengan ulasan penelitian-penelitian terkait guna menegaskan posisi dan kebaruan (*novelty*) dari proyek akhir yang dikembangkan.

---

## 2.1 DESKRIPSI PERMASALAHAN

Prosedur pengambilan darah (*venipuncture*) dan pemasangan akses intravena perifer merupakan tindakan medis yang paling sering dilakukan dalam pelayanan kesehatan untuk keperluan diagnosis, pemantauan kondisi pasien, maupun pemberian terapi intravena. Keberhasilan prosedur ini sangat dipengaruhi oleh kondisi anatomis pembuluh darah pasien dan kemampuan operator dalam mengidentifikasi lokasi vena yang sesuai. Pada sebagian pasien, proses akses vena dapat dilakukan dengan mudah melalui observasi visual dan palpasi. Namun, pada kelompok pasien tertentu, prosedur ini menjadi lebih sulit karena karakteristik pembuluh darah yang tidak terlihat atau tidak dapat diraba dengan jelas [1].

Kondisi tersebut dikenal sebagai *Difficult Venous Access* (DVA), yaitu keadaan ketika tenaga medis mengalami kesulitan memperoleh akses vena perifer akibat ukuran vena yang kecil, posisi vena yang terlalu dalam, vena yang kolaps, atau tertutup oleh jaringan adiposa. Kasus DVA banyak ditemukan pada pasien obesitas, pasien geriatri, pasien pediatri, pasien dengan dehidrasi berat, maupun pasien dengan riwayat tindakan intravena berulang [1]. Pada kondisi ini, tingkat kegagalan penusukan pada percobaan pertama cenderung meningkat sehingga dapat menyebabkan rasa nyeri, ketidaknyamanan, trauma psikologis, serta meningkatnya risiko komplikasi seperti hematoma, infiltrasi, ekstravasasi, dan keterlambatan tindakan medis.

Untuk mengatasi permasalahan tersebut, ultrasonografi (USG) B-mode telah banyak digunakan sebagai alat bantu visualisasi pembuluh darah secara *real-time*. Teknologi ini memungkinkan tenaga medis mengamati struktur jaringan subkutan dan posisi vena yang tidak dapat diamati secara langsung dari permukaan kulit. Berbagai penelitian menunjukkan bahwa penggunaan panduan USG mampu meningkatkan tingkat keberhasilan akses vena dan mengurangi jumlah percobaan penusukan pada pasien dengan DVA [13], [14]. Oleh karena itu, USG saat ini menjadi salah satu pendekatan yang direkomendasikan dalam prosedur akses vena sulit.

Meskipun demikian, penggunaan USG belum sepenuhnya menghilangkan permasalahan yang ada. Citra ultrasonografi memiliki karakteristik khusus berupa keberadaan *speckle noise* multiplikatif, kontras lokal yang relatif rendah, serta variasi kualitas citra yang dipengaruhi oleh posisi dan tekanan transduser. Karakteristik tersebut menyebabkan batas antara lumen vena dan jaringan di sekitarnya sering kali sulit dikenali secara visual sehingga proses interpretasi citra masih sangat bergantung pada pengalaman dan keterampilan operator (*operator-dependent*) [15], [16]. Selain itu, terdapat kesenjangan kognitif antara informasi visual dua dimensi (2D) pada layar USG dengan tindakan penusukan dalam ruang tiga dimensi (3D), di mana operator harus memperkirakan sendiri kedalaman nyata vena dari permukaan kulit dalam satuan milimeter [2], [11].

Pada sisi implementasi perangkat lunak *mobile* menggunakan probe USG *wireless* (seperti SonoStar) dan tablet Android kelas menengah (seperti Samsung Galaxy Tab A SM-T295 berbasis CPU ARM Cortex-A53), muncul tantangan keteknikan tambahan yang krusial:
1. **Keterbatasan Komputasi *Edge Device*:** Inferensi model *deep learning* segmentasi pada CPU *mobile* tanpa NPU terdedikasi membutuhkan waktu sekitar 320–420 ms per *frame* (~2,3–3,1 FPS), sedangkan layar Android diperbarui pada 60 Hz (16,6 ms per *frame*). Kesenjangan laju pembaruan ini menyebabkan tampilan *overlay* melompat (*jittery*) saat probe digerakkan.
2. **Kedipan Visual (*Blinking*) dan *Speckle Drift*:** Kegagalan deteksi sesaat (*single-frame miss*) akibat atenuasi akustik memicu kotak *overlay* hilang-timbul secara tiba-tiba. Sebaliknya, penggunaan pelacakan berbasis *optical flow* untuk menjembatani jeda inferensi justru rentan mengalami *speckle decorrelation* sehingga *bounding box* terseret menjauh (*drift*) dari lumen vena dan meninggalkan kotak palsu (*ghost overlay*) saat probe diangkat.
3. **Umpan Balik *Overlay* (*Self-Overlay Feedback*):** Karena aplikasi bawaan vendor USG bersifat tertutup (*proprietary*), pendekatan penangkapan layar (*screen capture* via `MediaProjection`) berisiko menangkap kembali grafik *overlay* aplikasi itu sendiri apabila lapisan sumber citra tidak dipisahkan secara tegas.

Oleh karena itu, dibutuhkan sistem deteksi, segmentasi lumen, dan estimasi kedalaman fisik pembuluh vena secara *real-time* pada perangkat Android yang mengintegrasikan model *instance segmentation* efisien, kalibrasi kedalaman fisik terprofil, pemisahan sumber *frame*, serta stabilisasi temporal yang halus dan bebas kedipan.

---

## 2.2 TEORI PENUNJANG

Pada sub-bab ini diuraikan dasar-dasar teori yang menjadi landasan pengembangan sistem deteksi dan estimasi kedalaman pembuluh vena berbasis kecerdasan buatan pada perangkat Android. Setiap teori dilengkapi dengan formulasi matematis dan rujukan ilmiah yang relevan.

### 2.2.1. *Difficult Venous Access* (DVA)

*Difficult Venous Access* (DVA) merupakan kondisi ketika akses vena perifer sulit diperoleh menggunakan metode konvensional berupa inspeksi visual dan palpasi. Kondisi ini umumnya ditandai dengan vena yang tidak terlihat jelas, sulit diraba, berukuran kecil, atau berada pada kedalaman yang cukup jauh dari permukaan kulit [1]. DVA dapat disebabkan oleh berbagai faktor, seperti obesitas, dehidrasi, hipotensi, usia lanjut, usia anak, serta riwayat pemasangan akses intravena berulang. Pada pasien obesitas, vena sering tertutupi jaringan adiposa sehingga sulit divisualisasikan, sedangkan pada pasien geriatri elastisitas pembuluh darah cenderung menurun sehingga vena menjadi lebih rapuh dan mudah kolaps [1].

> *(Pertahankan Gambar 2.1: Ilustrasi Perbedaan Akses Vena Normal dan Difficult Venous Access (DVA))*

Kondisi DVA dapat meningkatkan jumlah percobaan penusukan, memperpanjang waktu tindakan, serta meningkatkan risiko komplikasi seperti hematoma dan infiltrasi. Oleh karena itu, tingkat keberhasilan pada percobaan pertama (*First Attempt Success Rate* atau FASR) sering digunakan sebagai indikator untuk mengevaluasi efektivitas prosedur akses vena [2] dan dapat dihitung menggunakan Persamaan (2.1).

$$\text{FASR} = \frac{N_{\text{sukses}}}{N_{\text{total}}} \times 100\% \tag{2.1}$$

**Keterangan:**
- $\text{FASR}$ = *First Attempt Success Rate* (%)
- $N_{\text{sukses}}$ = jumlah prosedur yang berhasil pada percobaan pertama
- $N_{\text{total}}$ = jumlah total prosedur yang dilakukan

Untuk meningkatkan keberhasilan akses vena pada pasien DVA, penggunaan ultrasonografi (USG) telah banyak diterapkan karena mampu memvisualisasikan pembuluh darah yang tidak dapat diamati secara langsung dari permukaan kulit [2].

---

### 2.2.2. Ultrasonografi Medis B-Mode

Ultrasonografi (USG) merupakan teknik pencitraan medis yang memanfaatkan gelombang suara berfrekuensi tinggi untuk menghasilkan visualisasi struktur jaringan di dalam tubuh secara non-invasif. Gelombang ultrasonik dipancarkan oleh transduser ke dalam jaringan tubuh, kemudian sebagian energi gelombang akan dipantulkan kembali (*echo*) akibat perbedaan impedansi akustik antar jaringan. *Echo* yang diterima kembali oleh transduser selanjutnya diproses menjadi citra yang dapat ditampilkan pada layar monitor [15].

Pada bidang medis, mode pencitraan yang paling umum digunakan adalah *Brightness Mode* (B-Mode). Dalam B-Mode, intensitas pantulan gelombang ultrasonik direpresentasikan dalam bentuk tingkat kecerahan piksel pada citra. Pantulan dengan amplitudo tinggi ditampilkan sebagai area yang lebih terang (*hyperechoic*), sedangkan pantulan dengan amplitudo rendah ditampilkan sebagai area yang lebih gelap (*hypoechoic*) [15].

> *(Pertahankan Gambar 2.2: Prinsip Pembentukan Citra Ultrasonografi B-Mode)*

Hubungan antara kecepatan rambat gelombang ultrasonik $c$, frekuensi $f$, dan panjang gelombang $\lambda$ dinyatakan pada Persamaan (2.2).

$$c = f \lambda \tag{2.2}$$

**Keterangan:**
- $c$ = kecepatan rambat gelombang ultrasonik ($\text{m/s}$)
- $f$ = frekuensi gelombang ($\text{Hz}$)
- $\lambda$ = panjang gelombang ($\text{m}$)

Pada jaringan lunak manusia, kecepatan rambat gelombang ultrasonik umumnya diasumsikan sekitar $1540\text{ m/s}$ [15]. Nilai ini digunakan oleh sistem USG untuk menghitung kedalaman objek berdasarkan waktu tempuh gelombang yang dipancarkan dan diterima kembali oleh transduser. Dalam prosedur akses vena berbantuan USG, lumen vena umumnya tampak sebagai area berwarna gelap (*anechoic*) karena sebagian besar gelombang ultrasonik diteruskan oleh cairan darah, sedangkan jaringan di sekitarnya seperti lemak, otot, dan dinding pembuluh darah menghasilkan refleksi lebih tinggi sehingga tampak lebih terang [15].

---

### 2.2.3. *Speckle Noise* pada Citra Ultrasonografi

Salah satu karakteristik utama citra ultrasonografi adalah adanya *speckle noise*, yaitu pola granular acak yang muncul akibat interferensi konstruktif dan destruktif dari gelombang ultrasonik yang dipantulkan oleh struktur jaringan mikroskopis. Berbeda dengan *noise* aditif pada citra digital umumnya, *speckle noise* bersifat multiplikatif sehingga nilainya bergantung pada intensitas piksel asli [16], [17].

> *(Pertahankan Gambar 2.3: Perbandingan Simulasi Speckle Gambar Original dan Gambar dengan Noise)*

Secara matematis, model *speckle noise* pada citra ultrasonografi dapat direpresentasikan sebagai *noise* multiplikatif yang dinyatakan pada Persamaan (2.3) [17].

$$I(x, y) = S(x, y) N(x, y) \tag{2.3}$$

**Keterangan:**
- $I(x, y)$ = citra hasil observasi (*observed image*)
- $S(x, y)$ = citra asli (*true image*)
- $N(x, y)$ = komponen *speckle noise*

Keberadaan *speckle noise* tidak hanya menurunkan kontras lokal dan mengaburkan batas lumen vena, tetapi juga menimbulkan fenomena ***speckle decorrelation*** pada citra video USG dinamis. Ketika sudut atau tekanan transduser berubah, pola interferensi *speckle* di jaringan sekitar vena berubah secara tidak linier [16]. Akibatnya, metode pelacakan berbasis korelasi piksel lokal (seperti *optical flow*) mudah kehilangan kuncian fitur dan terseret menjauh dari objek vena. Pada sistem *real-time* berbasis *edge device*, penerapan filter *despeckling* non-linier per piksel (seperti *Bilateral Filter* atau *RML-BF*) secara *online* menambah beban komputasi CPU yang signifikan. Oleh karena itu, pendekatan *deep learning* modern dilatih langsung secara *end-to-end* pada citra USG asli agar mampu mengekstraksi fitur semantik vena yang tangguh terhadap *speckle noise*, kemudian dikombinasikan dengan stabilisasi temporal berbasis otoritas detektor.

---

### 2.2.4. Pra-pemrosesan Citra *Real-Time* untuk Inferensi *Edge Device*

Pada implementasi aplikasi Android yang bekerja di atas antarmuka perangkat USG *wireless* (resolusi layar $1280 \times 800$ piksel), citra masukan mentah tidak dapat langsung dimasukkan ke jaringan saraf tiruan karena memuat elemen antarmuka pengguna (menu, tombol, dan teks) serta memiliki dimensi yang berbeda dengan kontrak tensor model. Tahap pra-pemrosesan *real-time* yang diterapkan meliputi:

1. **Abstraksi Sumber *Frame* (`FrameSource`) dan Isolasi *Self-Overlay Feedback*:**  
   Pengambilan *frame* dipisahkan melalui antarmuka sumber citra yang mendukung akuisisi langsung (`MediaProjectionFrameSource`) dan pemutaran ulang deterministik berbasis *decoder* video (`RecordedVideoFrameSource`). Pemisahan ini memastikan pengujian dan evaluasi model dilakukan pada *bitmap* citra USG murni tanpa kontaminasi grafik *overlay* aplikasi (*zero-feedback*).
2. **Pemotongan Area Minat (*Smart ROI Cropping*):**  
   Citra masukan dipotong secara terukur ke area *Region of Interest* (ROI) yang hanya mencakup jendela pemindaian ultrasonografi, sehingga elemen antarmuka aplikasi vendor di tepi layar tereliminasi sebelum tahap inferensi.
3. **Penyesuaian Ukuran *Letterbox* (*Aspect-Ratio Preserving Resizing*):**  
   Citra ROI dengan lebar $W_{\text{roi}}$ dan tinggi $H_{\text{roi}}$ diubah ukurannya ke dimensi masukan model $S \times S$ ($320 \times 320$ piksel) tanpa merusak rasio aspek anatomis pembuluh darah dengan faktor skala $r$ dan bantalan (*padding*) $(p_x, p_y)$ sesuai Persamaan (2.4) dan (2.5).

$$r = \min\left(\frac{S}{W_{\text{roi}}}, \frac{S}{H_{\text{roi}}}\right) \tag{2.4}$$

$$p_x = \frac{S - r \cdot W_{\text{roi}}}{2}, \quad p_y = \frac{S - r \cdot H_{\text{roi}}}{2} \tag{2.5}$$

4. **Normalisasi *Float32* dan Susunan Tensor NCHW (*Zero-Allocation*):**  
   Nilai intensitas kanal warna RGB 8-bit $[0, 255]$ dinormalisasi ke rentang $[0.0, 1.0]$ dan disusun ulang ke format *Channel-First* (**NCHW**: $[1, 3, 320, 320]$) menggunakan *Look-Up Table* (LUT) pra-alokasi agar sesuai dengan kontrak pelatihan PyTorch tanpa memicu *garbage collection* (*Zero-GC*) pada *runtime* Android.

$$x_{c, y, x}^{\text{norm}} = \frac{I_{c}(x, y)}{255.0}, \quad c \in \{R, G, B\} \tag{2.6}$$

---

### 2.2.5. *Deep Learning* untuk Analisis Citra Medis

*Deep Learning* merupakan cabang dari *Machine Learning* yang menggunakan jaringan saraf tiruan (*Artificial Neural Network*) dengan banyak lapisan (*deep neural network*) untuk mempelajari representasi data secara otomatis. Berbeda dengan metode pembelajaran mesin konvensional yang memerlukan ekstraksi fitur secara manual, *Deep Learning* mampu mempelajari fitur-fitur penting secara langsung dari data melalui proses pelatihan (*training*) [18], [19].

Salah satu arsitektur *Deep Learning* yang paling banyak digunakan dalam pengolahan citra medis adalah *Convolutional Neural Network* (CNN). CNN memanfaatkan operasi konvolusi untuk mengekstraksi fitur secara hierarkis, mulai dari tepi (*edge*) dan tekstur pada lapisan awal hingga pola anatomis kompleks pada lapisan yang lebih dalam [19]. Operasi konvolusi dua dimensi dapat dinyatakan menggunakan Persamaan (2.7).

$$F(i, j) = \sum_{m} \sum_{n} I(i - m, j - n) K(m, n) \tag{2.7}$$

**Keterangan:**
- $F(i, j)$ = nilai piksel pada *feature map*
- $I(i, j)$ = citra masukan
- $K(m, n)$ = kernel konvolusi
- $m, n$ = indeks kernel

> *(Pertahankan Gambar 2.6: Arsitektur Dasar Convolutional Neural Network (CNN))*

Melalui operasi konvolusi, fungsi aktivasi, *pooling*, dan koneksi multi-skala, CNN memungkinkan pengembangan model deteksi serta segmentasi objek medis yang tangguh terhadap variasi bentuk, ukuran, dan kualitas citra ultrasonografi [18], [20].

---

### 2.2.6. Segmentasi Citra Medis dan Arsitektur YOLOv8n-seg

Segmentasi citra medis merupakan proses membagi citra menjadi wilayah-wilayah tertentu sehingga struktur anatomi target (seperti lumen pembuluh vena) dapat dipisahkan dari latar belakang secara otomatis [18], [20]. Secara umum terdapat dua paradigma utama, yaitu *semantic segmentation* (mengklasifikasikan setiap piksel ke dalam kelas tertentu) dan *instance segmentation* (mendeteksi setiap objek individual dalam bentuk *bounding box* sekaligus menghasilkan *mask* segmentasi piksel untuk tiap instansi objek).

Pada ranah *semantic segmentation* medis, arsitektur **U-Net** yang diperkenalkan oleh Ronneberger dkk. [8] menggunakan struktur *encoder–decoder* dengan *skip connection* untuk mempertahankan detail spasial, sedangkan **ResNet** [22] memperkenalkan *residual connection* ($y = F(x) + x$) untuk mengatasi *vanishing gradient*. Gabungan keduanya (**ResUNet**) sering digunakan untuk segmentasi citra medis secara *offline*. Namun, pada implementasi *mobile edge* yang membutuhkan *bounding box* objek, nilai kepercayaan (*confidence score*) untuk penyaringan *false positive*, serta *mask* segmentasi sekaligus dalam satu kali inferensi (*single-stage*), arsitektur **YOLOv8n-seg** (*You Only Look Once version 8 nano-segmentation*) `[CARI REFERENSI VALID: Ultralytics YOLOv8 Instance Segmentation Architecture & Medical Ultrasound]` menawarkan efisiensi yang jauh lebih tinggi.

Arsitektur YOLOv8n-seg (varian *nano* dengan 3.263.811 parameter pada resolusi masukan $320 \times 320$) terdiri atas *backbone* CSPDarknet berbasis modul C2f, *neck* PAN-FPN untuk fusi fitur multi-skala, dan *decoupled segmentation head* yang menghasilkan dua tensor keluaran:
- **Tensor Deteksi** berukuran $[1, 37, 2100]$: memuat 2.100 kandidat proposal, masing-masing terdiri dari 4 parameter *bounding box* $(cx, cy, w, h)$, 1 skor kepercayaan kelas vena ($conf$), dan 32 koefisien *mask* ($\mathbf{c}_k \in \mathbb{R}^{32}$).
- **Tensor Prototipe *Mask*** berukuran $[1, 32, 80, 80]$: memuat 32 peta prototipe fitur spasial ($\mathbf{P} \in \mathbb{R}^{32 \times 80 \times 80}$) pada skala *stride* $4\times$.

Untuk kandidat deteksi terpilih yang lolos penyaringan *confidence threshold* ($\ge 0,35$) dan *Non-Maximum Suppression* (NMS, ambang IoU $= 0,45$), *mask* probabilitas biner vena pada koordinat prototipe $(p_x, p_y)$ di dalam area *cropped bounding box* direkonstruksi melalui kombinasi linear koefisien *mask* dan peta prototipe yang dilewatkan ke fungsi aktivasi Sigmoid sesuai Persamaan (2.8).

$$M(p_x, p_y) = \sigma\left(\sum_{m=1}^{32} c_m \cdot P_m(p_x, p_y)\right) = \frac{1}{1 + \exp\left(-\sum_{m=1}^{32} c_m \cdot P_m(p_x, p_y)\right)} \tag{2.8}$$

Piksel diklasifikasikan sebagai lumen vena apabila $M(p_x, p_y) \ge \tau_{\text{mask}}$ (dengan $\tau_{\text{mask}} = 0,45$). Pemotongan *bitmap mask* tepat seukuran proyeksi *bounding box* pada ruang prototipe (*Cropped Mask Decoding* 1:1) menjamin *mask* mengisi area lumen secara proporsional tanpa distorsi peregangan (*stretching*), serta memudahkan ekstraksi kontur tepi dinding pembuluh darah menggunakan pemeriksaan 4-ketetanggaan (*4-neighborhood boundary detection*).

#### 2.2.6.1. Perbandingan Arsitektur Segmentasi Citra Medis dan Alasan Pemilihan YOLOv8n-seg

Pemilihan arsitektur segmentasi pada penelitian ini mempertimbangkan keseimbangan antara akurasi segmentasi batas lumen vena, ketersediaan skor kepercayaan deteksi (*confidence gating*), ukuran model, dan efisiensi komputasi pada perangkat target Android (Snapdragon 429). Tabel 2.1 dan Tabel 2.2 menyajikan perbandingan berbagai arsitektur segmentasi terhadap kebutuhan sistem *real-time* pada perangkat *edge*.

**Tabel 2.1 Perbandingan Arsitektur Segmentasi Citra Medis**

| Arsitektur | Prinsip Kerja | Kelebihan | Keterbatasan | Kesesuaian untuk Sistem Vena USG Android |
| :--- | :--- | :--- | :--- | :--- |
| **FCN** | Menggantikan *fully connected layer* dengan lapisan konvolusi untuk segmentasi piksel *end-to-end*. | Arsitektur sederhana dan komputasi relatif ringan. | Detail batas objek tipis sering hilang akibat *upsampling* sederhana. | Kurang sesuai karena batas dinding vena tipis dan mudah kabur oleh *speckle*. |
| **SegNet** | Struktur *encoder–decoder* dengan *pooling indices* untuk *upsampling*. | Penggunaan memori relatif efisien. | Rekonstruksi objek kecil kurang optimal pada citra *noise* tinggi. | Kurang sesuai untuk variasi lumen vena USG B-mode. |
| **DeepLab (v3+)** | Menggunakan *Atrous Convolution* dan ASPP untuk fitur multi-skala. | Akurasi segmentasi multi-skala sangat baik. | Kompleksitas komputasi tinggi dan lambat pada CPU *mobile*. | Tidak efisien untuk inferensi *real-time* di Snapdragon 429. |
| **Mask R-CNN** | *Two-stage detector* (Faster R-CNN + cabang prediksi *mask*). | Akurasi *instance segmentation* tinggi. | Arsitektur berat, latensi inferensi sangat tinggi pada perangkat *edge*. | Tidak sesuai untuk panduan *real-time* pada tablet Android kelas menengah. |
| **U-Net / ResUNet** | *Encoder–decoder* dengan *skip connection* dan *residual block* [8], [22]. | Presisi piksel *semantic segmentation* baik pada citra medis statis. | Tidak menghasilkan *bounding box* dan *confidence score* instansi secara langsung; rentan *false positive* menyebar di luar ROI. | Digunakan sebagai pembanding eksperimental (*baseline semantic segmentation*). |
| **YOLOv8n-seg (Terpilih)** | *Single-stage instance segmentation* (CSPDarknet C2f + PAN-FPN + 32 *prototype mask maps*). | Menghasilkan *bounding box*, *confidence score*, dan *mask* sekaligus dalam 1 siklus; ringan (12,6 MB FP32); konsisten 100% di TFLite; mAP@50 tinggi (92,9%). | Resolusi prototipe $80 \times 80$ memerlukan *cropped mask decoding* 1:1 agar batas lumen tidak terdistorsi. | **Sangat sesuai** karena menggabungkan akurasi segmentasi, *confidence gating*, dan kelayakan eksekusi pada Android SM-T295. |

**Tabel 2.2 Analisis Kesesuaian Arsitektur terhadap Kebutuhan Sistem Android**

| Kriteria | FCN | SegNet | DeepLab | Mask R-CNN | U-Net / ResUNet | YOLOv8n-seg |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Segmentasi lumen vena | ✓ | ✓ | ✓ | ✓ | ✓ | **✓** |
| *Instance-level bounding box* & *confidence score* | ✗ | ✗ | ✗ | ✓ | ✗ | **✓** |
| Ketangguhan terhadap *speckle noise* | ✗ | ✗ | ✓ | ✓ | ✓ | **✓** |
| Efisiensi *single-stage* pada CPU *mobile* (TFLite) | ✓ | ✓ | ✗ | ✗ | ✓ | **✓** |
| Mendukung *temporal gating* & *anti-blink* langsung | ✗ | ✗ | ✗ | ✓ | ✗ | **✓** |
| Konsistensi numerik PyTorch → TFLite FP32 | ✓ | ✓ | ✓ | ✗ | ✓ | **✓** |

Berdasarkan analisis pada Tabel 2.1 dan Tabel 2.2 serta hasil pengujian empiris di perangkat Android, **YOLOv8n-seg** dipilih sebagai arsitektur utama karena mampu menyediakan *bounding box*, skor kepercayaan untuk *confidence hysteresis*, dan *mask* lumen vena secara simultan dengan konsistensi numerik penuh pada TensorFlow Lite.

---

### 2.2.7. Stabilisasi Temporal dan Pelacakan Objek pada Video Medis *Real-Time*

Pada sistem berbasis video medis, deteksi per *frame* ($I_t$) perlu dikombinasikan dengan pemrosesan temporal untuk menjaga kontinuitas posisi objek $T_t$ dari satu *frame* ke *frame* berikutnya sebagaimana dinyatakan secara umum pada Persamaan (2.9) [19].

$$T_t = f(I_t, T_{t-1}) \tag{2.9}$$

Pada perangkat *edge* Android dengan jeda inferensi 320–420 ms terhadap layar 60 Hz, penelitian ini mengkaji dan mengimplementasikan empat mekanisme stabilisasi temporal:

#### A. *Adaptive Exponential Moving Average* (Adaptive EMA)
Adaptive EMA menghaluskan koordinat *bounding box* secara adaptif berdasarkan besar perpindahan centroid (*displacement*, $d$) antara deteksi baru dan posisi sebelumnya dengan faktor pemulusan $\alpha(d)$ sesuai Persamaan (2.10).

$$\alpha(d) = \alpha_{\text{still}} + \text{clamp}\left(\frac{d - d_{\text{move}}}{d_{\text{jump}} - d_{\text{move}}}, 0, 1\right) \cdot (\alpha_{\text{fast}} - \alpha_{\text{still}}) \tag{2.10}$$

dengan $\alpha_{\text{still}} = 0,20$, $\alpha_{\text{fast}} = 1,00$, $d_{\text{move}} = 12\text{ px}$, dan $d_{\text{jump}} = 70\text{ px}$. Metode ini efektif meredam *jitter* saat probe diam, namun menimbulkan *phase lag* saat probe digerakkan secara kontinu.

#### B. *Lucas–Kanade Pyramidal Optical Flow*
Metode *optical flow* Lucas–Kanade menghitung vektor pergeseran $(u, v)$ titik fitur (*Shi-Tomasi corners*) antar *frame* berurutan dengan asumsi konsistensi intensitas (*brightness constancy*) sesuai Persamaan (2.11) `[CARI REFERENSI VALID: Pyramidal Lucas-Kanade Optical Flow & Ultrasound Speckle Tracking]`.

$$I_x u + I_y v + I_t = 0 \tag{2.11}$$

Pada citra USG nyata, asumsi konsistensi intensitas sering dilanggar oleh *speckle decorrelation* sehingga metode ini dievaluasi sebagai pembanding eksperimental dan tidak digunakan sebagai *default* produksi.

#### C. *Bounded Constant-Velocity Kalman Filter* (8-State Decoupled 1D)
Untuk memodelkan gerak kontinu probe tangan tanpa *speckle drift*, digunakan *Kalman Filter* kecepatan konstan yang memisahkan vektor keadaan 8-dimensi $\mathbf{x} = [cx, cy, w, h, v_{cx}, v_{cy}, v_w, v_h]^T$ menjadi empat sub-filter 2-state independen $\mathbf{x}_i = [p_i, v_i]^T$ ($i \in \{cx, cy, w, h\}$) dalam bentuk skalar *closed-form* (*Zero-GC*) `[CARI REFERENSI VALID: Constant-Velocity Kalman Filter Object Tracking Real-Time Video]`. Tahap prediksi dengan selang waktu dinamis $\Delta t$ (dari *hardware nano-timer*) dan faktor redaman kecepatan $\lambda = 0,95$ dinyatakan pada Persamaan (2.12)–(2.13):

$$\mathbf{x}_{k|k-1} = \mathbf{F}_k \mathbf{x}_{k-1|k-1}, \quad \mathbf{F}_k = \begin{bmatrix} 1 & \Delta t \\ 0 & \lambda \end{bmatrix} \tag{2.12}$$

$$\mathbf{P}_{k|k-1} = \mathbf{F}_k \mathbf{P}_{k-1|k-1} \mathbf{F}_k^T + \mathbf{Q} \tag{2.13}$$

Ketika pengukuran segar (*fresh measurement*) $z_k$ dari YOLOv8 tiba dan lolos *confidence hysteresis* ($\ge 0,55$ untuk inisialisasi, $\ge 0,40$ untuk kelanjutan) serta *spatial gate* ($D \le 75\text{ px}$), pembaruan dilakukan melalui Persamaan (2.14)–(2.16):

$$\tilde{y}_k = z_k - p_{k|k-1}, \quad S_k = P_{00, k|k-1} + r_{\text{meas}} \tag{2.14}$$

$$\mathbf{K}_k = \begin{bmatrix} P_{00, k|k-1} / S_k \\ P_{10, k|k-1} / S_k \end{bmatrix} \tag{2.15}$$

$$\mathbf{x}_{k|k} = \mathbf{x}_{k|k-1} + \mathbf{K}_k \tilde{y}_k, \quad \mathbf{P}_{k|k} = (\mathbf{I} - \mathbf{K}_k \mathbf{H}) \mathbf{P}_{k|k-1} \tag{2.16}$$

#### D. *Minimal Anti-Blink State Machine* dan Interpolasi Tampilan Visual
Untuk menjamin koordinat detektor tetap 100% otoritatif dari YOLOv8 sekaligus menghilangkan kedipan akibat *single-frame miss*, diterapkan mesin keadaan hingga (*Finite State Machine*) 4-tahap (`SEARCH`, `LOCKED`, `COAST`, `LOST`) dengan durasi toleransi *coast* $T_{\text{coast}} = 344\text{ ms}$ ($1,0\times$ median interval inferensi segar). Kegagalan deteksi pertama dari kondisi `LOCKED` selalu masuk ke `COAST` dengan tampilan solid identik (tanpa kedip/pudar), dan hanya berpindah ke `LOST` (menghapus *overlay* serta mereset pembacaan kedalaman menjadi `--`) apabila kegagalan berlanjut melampaui $T_{\text{coast}}$. Pada lapisan tampilan 60 Hz (`OverlayView`), perpindahan posisi *bounding box* dihaluskan hanya secara visual menggunakan interpolasi durasi singkat ($T_{\text{interp}} = 75\text{ ms}$) dengan pemutusan instan (*hard snap*) jika lonjakan melebihi ambang koreksi besar ($> 110\text{ px}$), sehingga akurasi koordinat detektor tidak berubah.

---

### 2.2.8. Ekstraksi Fitur Geometris dan Kalibrasi Kedalaman Fisik

Setelah proses segmentasi menghasilkan *bitmap mask* biner lumen vena, dilakukan ekstraksi fitur geometris untuk menentukan posisi dinding pembuluh darah dan mengonversinya menjadi satuan kedalaman fisik milimeter (mm).

#### A. Ekstraksi Komponen Terhubung Terbesar (*Connected Component*) dan Centroid
Untuk menolak bercak *speckle* terisolasi di dalam *bounding box*, dilakukan pencarian komponen piksel *foreground* terhubung terbesar dengan ketetanggaan-8 (*8-connectivity*). Dari piksel komponen terbesar $B$ dengan jumlah piksel $N = |B|$, ditentukan koordinat vertikal dinding atas (*anterior*), pusat (*centroid*), dan dinding bawah (*posterior*) lumen vena pada ruang citra asli sesuai Persamaan (2.17)–(2.19).

$$x_c = \frac{1}{N} \sum_{i \in B} x_i, \quad y_{\text{center}} = \frac{1}{N} \sum_{i \in B} y_i \tag{2.17}$$

$$y_{\text{anterior}} = \min_{i \in B} y_i \tag{2.18}$$

$$y_{\text{posterior}} = \max_{i \in B} y_i \tag{2.19}$$

> *(Pertahankan Gambar 2.10: Penentuan Centroid Vena pada Hasil Segmentasi)*

#### B. Kalibrasi Kedalaman Fisik Terprofil
Konversi koordinat vertikal piksel $y$ menjadi kedalaman fisik dalam milimeter tidak boleh diturunkan dari densitas layar (*dp*), melainkan dari profil kalibrasi fisik perangkat USG yang tervalidasi (pada penelitian ini: profil `SM_T295_D20` untuk resolusi sumber $1280 \times 800$, batas atas pemindaian $y_{\text{scanOrigin}} = 56\text{ px}$, batas bawah $y_{\text{scanBottom}} = 416\text{ px}$, referensi permukaan kulit $y_{\text{skin}} = 56\text{ px}$, dan kedalaman fisik $D_{\text{fisik}} = 20\text{ mm}$). Faktor skala $s_{\text{mm/px}}$ dan kedalaman fisik $\text{Depth}_{\text{mm}}$ dinyatakan pada Persamaan (2.20) dan (2.21).

$$s_{\text{mm/px}} = \frac{D_{\text{fisik}}}{y_{\text{scanBottom}} - y_{\text{scanOrigin}}} \tag{2.20}$$

$$\text{Depth}_{\text{mm}}(y) = (y - y_{\text{skin}}) \cdot s_{\text{mm/px}}, \quad y_{\text{scanOrigin}} \le y \le y_{\text{scanBottom}} \tag{2.21}$$

Dengan Persamaan (2.21), sistem secara simultan memperoleh kedalaman dinding anterior, pusat lumen, dan dinding posterior vena. Nilai kedalaman hanya valid pada status deteksi aktif (`LOCKED`/`COAST`) dan wajib disetel menjadi tak terdefinisi (`--`) pada status `LOST`.

#### C. Hubungan Geometris Jarak dan Sudut Penusukan (Landasan Teoritis Panduan Jarum)
Secara geometris dalam ruang 2D, jarak Euclidean $d$ antar dua titik koordinat serta sudut inklinasi teoritis penusukan jarum $\theta$ terhadap permukaan kulit berdasarkan kedalaman vertikal $d_v$ dan jarak horizontal titik masuk $d_h$ dinyatakan pada Persamaan (2.22) dan (2.23).

$$d = \sqrt{(x_2 - x_1)^2 + (y_2 - y_1)^2} \tag{2.22}$$

$$\theta = \tan^{-1}\left(\frac{d_v}{d_h}\right) \tag{2.23}$$

> *(Pertahankan Gambar 2.11: Ilustrasi Perhitungan Sudut Venipuncture)*

Persamaan (2.22) digunakan secara langsung untuk pengukuran galat lokalisasi (*centroid error*) dan *spatial gating*, sedangkan Persamaan (2.23) menjadi landasan teoritis untuk pengembangan modul kalkulasi sudut jarum pada tahap lanjutan.

---

### 2.2.9. Inferensi *Edge AI* dengan TensorFlow Lite

Untuk menjalankan model *deep learning* secara lokal pada perangkat Android tanpa ketergantungan server *cloud*, digunakan *framework* **TensorFlow Lite (TFLite)** `[CARI REFERENSI VALID: TensorFlow Lite On-Device Mobile Inference & XNNPACK]`. TFLite memuat file model `.tflite` secara langsung ke memori menggunakan *memory-mapped file* (`MappedByteBuffer`) tanpa kompresi aset (`noCompress "tflite"`). Eksekusi inferensi pada perangkat Android mendukung berbagai konfigurasi *runtime* dan delegasi (*delegate*), yaitu:
- **CPU *Multithreading* dan XNNPACK:** Memanfaatkan instruksi SIMD ARM NEON untuk mempercepat operasi konvolusi *floating-point* (FP32) dengan stabilitas termal yang lebih terkendali pada prosesor *in-order* seperti ARM Cortex-A53.
- **NNAPI dan GPU Delegate:** Mendistribusikan beban ke akselerator perangkat keras bila tersedia; namun pada *chipset* kelas menengah tanpa NPU khusus (Snapdragon 429), eksekusi CPU tetap menjadi jalur paling konsisten.
- **Kuantisasi (*Post-Training Quantization* FP32 vs INT8):** Mengonversi bobot dan aktivasi dari 32-bit *floating-point* ke 8-bit *integer* berpotensi meningkatkan kecepatan, tetapi menuntut konsistensi skala pada seluruh operator graf (termasuk `CONCATENATION`) serta dataset kalibrasi berlabel agar tidak menurunkan akurasi klinis.

---

### 2.2.10. Metrik Evaluasi Kinerja Sistem

Kinerja model segmentasi, kestabilan temporal, dan efisiensi *runtime* pada perangkat fisik dievaluasi menggunakan metrik kuantitatif berikut:

1. **Precision, Recall, IoU, mAP, dan *Dice Similarity Coefficient* (DSC):**
   $$\text{Precision} = \frac{TP}{TP + FP}, \quad \text{Recall} = \frac{TP}{TP + FN} \tag{2.24}$$
   $$\text{IoU} = \frac{|A \cap B|}{|A \cup B|}, \quad \text{DSC} = \frac{2 |A \cap B|}{|A| + |B|} \tag{2.25}$$
   di mana $A$ adalah *mask* atau *bounding box* prediksi, $B$ adalah *ground truth*, $TP$ (*True Positive*), $FP$ (*False Positive*), dan $FN$ (*False Negative*). *Mean Average Precision* ($\text{mAP}@50$ dan $\text{mAP}@50\text{--}95$) merangkum luas di bawah kurva *Precision–Recall* pada ambang IoU tertentu.
2. **Stabilitas Temporal dan Kinerja *Real-Time*:**
   - ***Mean Centroid Error* (px):** Rata-rata jarak Euclidean antara centroid prediksi dan centroid referensi.
   - ***Jitter / Motion Roughness* (px/frame):** Rata-rata besar perubahan langkah posisi tampilan antar *frame* berurutan.
   - ***Latency* (p50, p95, max dalam ms) dan *Throughput* (FPS):** Mengukur waktu eksekusi inferensi, *pipeline* ujung-ke-ujung, serta kestabilan suhu perangkat (*thermal throttling*) selama pengujian jangka panjang.

---

## 2.3 PENELITIAN TERKAIT

Penelitian mengenai sistem bantuan tindakan *venipuncture* berbasis ultrasonografi terus berkembang seiring meningkatnya kebutuhan terhadap metode yang mampu mengatasi permasalahan *Difficult Venous Access* (DVA). Berbagai penelitian sebelumnya telah mengembangkan pendekatan klinis berbasis USG, peningkatan kualitas citra, segmentasi pembuluh darah dengan *deep learning*, pelacakan objek pada video USG, hingga sistem navigasi terintegrasi.

### 2.3.1. Penggunaan Ultrasonografi pada *Difficult Venous Access*

Penggunaan ultrasonografi sebagai alat bantu pada kasus DVA telah banyak diteliti karena mampu memberikan informasi visual mengenai posisi pembuluh darah secara *real-time*. Blaivas dan Lyon melakukan penelitian mengenai penggunaan panduan ultrasonografi pada akses vena perifer oleh tenaga medis dan menunjukkan bahwa penggunaan USG dapat membantu mengurangi tingkat kesulitan dalam proses pemasangan akses intravena [3].

Sou et al. mengembangkan *clinical pathway* untuk manajemen DVA dengan memanfaatkan pendekatan sistematis dalam identifikasi pasien serta pemilihan metode akses vena yang sesuai. Penelitian tersebut menunjukkan bahwa strategi berbasis USG mampu meningkatkan efektivitas tindakan pada pasien dengan akses vena sulit [1]. Selanjutnya, studi meta-analisis oleh Egan et al. [13] serta Poulsen et al. [14] mengonfirmasi bahwa panduan USG secara signifikan meningkatkan keberhasilan pemasangan akses vena perifer pada percobaan pertama (*first-attempt success rate*) dibandingkan metode palpasi konvensional. Meskipun demikian, keberhasilan tindakan tetap sangat bergantung pada kemampuan operator dalam menginterpretasikan citra USG sehingga dibutuhkan sistem bantu berbasis *computer vision* dan *artificial intelligence*.

### 2.3.2. Peningkatan Kualitas Citra dan Tantangan *Real-Time Edge* USG

Kualitas citra ultrasonografi menjadi faktor penting dalam analisis medis karena keberadaan *speckle noise*. Li et al. mengembangkan metode *Rayleigh-Maximum-Likelihood Bilateral Filter* (RML-BF) untuk mereduksi *speckle noise* sekaligus mempertahankan detail tepi objek pada citra ultrasonografi [6]. Sementara itu, Singh et al. menerapkan metode *Contrast Limited Adaptive Histogram Equalization* (CLAHE) pada video ultrasonografi untuk meningkatkan kontras lokal dan visibilitas struktur jaringan [21].

Meskipun metode *image enhancement* klasik tersebut efektif secara *offline*, penerapannya secara *online* per *frame* pada perangkat *mobile edge* berdaya komputasi terbatas menambah latensi pemrosesan yang signifikan. Penelitian terkini mulai mengarah pada pemrosesan ringan (*ROI cropping*, *letterbox*, normalisasi tensor) dan optimasi inferensi *on-device* menggunakan *framework* seperti TensorFlow Lite agar model *deep learning* dapat dijalankan langsung pada perangkat portabel `[CARI REFERENSI VALID: Real-Time Mobile Edge Ultrasound Deep Learning TensorFlow Lite]`.

### 2.3.3. Segmentasi Pembuluh Darah pada Citra Ultrasonografi

Noble dan Boukerroui melakukan kajian komprehensif mengenai metode segmentasi citra ultrasonografi dan menegaskan bahwa *speckle noise* serta batas objek yang kabur merupakan tantangan utama [5]. Pada era *deep learning*, Ronneberger et al. memperkenalkan arsitektur U-Net dengan mekanisme *skip connection* yang menjadi standar *semantic segmentation* citra biomedis [8], sementara He et al. memperkenalkan *Deep Residual Learning* (ResNet) yang meningkatkan stabilitas pelatihan jaringan dalam [22].

Secara khusus pada pembuluh darah USG, Jiang et al. mengembangkan *Automatic Ultrasound Vessel Segmentation with Deep Spatiotemporal Context Learning* yang memanfaatkan konteks spasial dan temporal [10]. Wu et al. juga mengembangkan sistem pengenalan pembuluh darah berbasis *deep learning* pada citra USG B-mode untuk membantu prosedur *venipuncture* [4]. Selain arsitektur *encoder–decoder* murni, pendekatan *single-stage instance segmentation* berbasis keluarga YOLO kini banyak diteliti untuk aplikasi medis *real-time* karena mampu mendeteksi *bounding box*, skor kepercayaan, dan *mask* segmentasi secara simultan `[CARI REFERENSI VALID: YOLOv8 Instance Segmentation Blood Vessel Ultrasound Real-Time]`.

### 2.3.4. Pelacakan Objek dan Stabilisasi Temporal pada Video Ultrasonografi

Pada video ultrasonografi *real-time*, identifikasi objek tidak cukup dilakukan per *frame* secara terpisah. Pada domain pelacakan jarum, Mwikirize et al. menggunakan CNN untuk deteksi dan lokalisasi jarum secara *real-time* pada USG 2D [7]. Zade et al. meneliti pelacakan jarum yang sulit terlihat (*invisible needle tracking*) melalui analisis dinamika *speckle* spasial-temporal dengan CNN [23], sedangkan Che et al. [24] dan Daoud et al. [25] meningkatkan akurasi lokalisasi ujung jarum pada sistem navigasi berbasis video USG.

Di sisi lain, untuk pelacakan pembuluh darah pada video USG dengan laju inferensi rendah di perangkat *mobile*, tantangan utamanya adalah menjaga stabilitas tampilan *overlay* (menghilangkan *blinking* dan *jitter*) tanpa menimbulkan *speckle drift* atau *ghost detection*. Penggunaan filter temporal seperti *Kalman Filter* serta mekanisme *state machine* anti-kedip pada sistem deteksi berbasis *deep learning* menjadi pendekatan kunci untuk menjaga keandalan visual di lingkungan klinis `[CARI REFERENSI VALID: Kalman Filter Temporal Stabilization Ultrasound Vessel Tracking Anti-Flicker]`.

### 2.3.5. Sistem Terintegrasi *Venipuncture* dan Posisi Penelitian

Upaya mengintegrasikan ultrasonografi, kecerdasan buatan, dan panduan intervensi telah dilakukan oleh Brattain et al. melalui pengembangan AI-GUIDE, yaitu sistem robotik genggam berbasis AI untuk akses vaskular femoral menggunakan panduan USG [11]. Namun, sistem berbasis perangkat robotik khusus tersebut memiliki kompleksitas perangkat keras dan biaya tinggi sehingga kurang fleksibel untuk penggunaan klinis harian yang luas.

Berdasarkan kajian terhadap penelitian-penelitian terdahulu yang dirangkum pada Tabel 2.3, terlihat bahwa mayoritas studi masih memisahkan aspek akurasi segmentasi, pelacakan temporal, kalibrasi kedalaman fisik, dan kelayakan implementasi pada perangkat *mobile* kelas menengah.

**Tabel 2.3 Ringkasan Penelitian Terkait dan Posisi Penelitian**

| Peneliti & Tahun | Metode & Platform | Temuan Utama | Kesenjangan (*Gap*) Penelitian |
| :--- | :--- | :--- | :--- |
| **Sou et al. (2017)** [1] | *Clinical pathway* manajemen DVA dengan panduan USG | Pendekatan sistematis berbasis USG meningkatkan efektivitas penanganan pasien DVA. | Berfokus pada protokol klinis; belum memanfaatkan AI untuk deteksi maupun estimasi kedalaman otomatis. |
| **Blaivas & Lyon (2006)** [3] | Panduan USG B-mode pada akses vena perifer | Mengurangi tingkat kesulitan akses vena dibanding palpasi konvensional. | Masih sangat bergantung pada interpretasi manual operator. |
| **Egan et al. (2013)** [13] | Meta-analisis panduan USG pada pasien DVA | USG meningkatkan keberhasilan pemasangan akses vena dibanding metode konvensional. | Tidak menyediakan sistem komputasional untuk segmentasi maupun kalkulasi kedalaman vena. |
| **Poulsen et al. (2023)** [14] | Meta-analisis *Ultrasound-Guided Peripheral IV Catheterization* | Panduan USG meningkatkan *First Attempt Success Rate* (FASR) pada pasien DVA. | Evaluasi klinis murni tanpa pengembangan sistem bantu berbasis AI. |
| **Li et al. (2017)** [6] | *Rayleigh-Maximum-Likelihood Bilateral Filter* (RML-BF) | Mereduksi *speckle noise* sekaligus mempertahankan tepi citra USG. | Hanya tahap *image enhancement offline*; komputasi berat untuk CPU *mobile real-time*. |
| **Singh et al. (2020)** [21] | CLAHE pada video ultrasonografi | Meningkatkan kontras lokal dan visibilitas struktur anatomi pada video USG. | Berhenti pada peningkatan kontras; belum terintegrasi dengan deteksi vena dan estimasi kedalaman. |
| **Noble & Boukerroui (2006)** [5] | Survei metode segmentasi citra ultrasonografi | Memetakan tantangan segmentasi akibat *speckle noise* dan kontras rendah. | Bersifat survei literatur; tidak menawarkan implementasi sistem panduan *real-time*. |
| **Ronneberger et al. (2015)** [8] & **He et al. (2015)** [22] | Arsitektur U-Net (*skip connection*) & ResNet (*residual learning*) | Menjadi fondasi utama segmentasi medis dan ekstraksi fitur jaringan dalam. | Arsitektur *semantic segmentation* umum; tidak menghasilkan *confidence score* instansi maupun stabilisasi temporal *mobile*. |
| **Jiang et al. (2021)** [10] | *Deep Spatiotemporal Context Learning* untuk segmentasi pembuluh USG | Segmentasi pembuluh lebih akurat dengan memanfaatkan konteks spasial-temporal. | Berfokus pada segmentasi; belum menghitung kedalaman fisik (mm) dan belum diuji di perangkat Android *edge*. |
| **Wu et al. (2024)** [4] | *Deep Learning* pengenalan pembuluh darah pada USG B-Mode | Mampu mengenali pembuluh darah secara otomatis untuk membantu *venipuncture*. | Belum menangani stabilisasi temporal *anti-blink*, isolasi *self-overlay feedback*, dan ketahanan *long-run* di tablet Android. |
| **Mwikirize et al. (2018)** [7] | CNN untuk deteksi & lokalisasi jarum pada USG 2D | Mendeteksi posisi jarum secara *real-time* pada citra USG. | Hanya mendeteksi jarum tanpa segmentasi lumen vena dan kalibrasi kedalaman pembuluh. |
| **Zade et al.** [23], **Che et al. (2024)** [24], **Daoud et al. (2025)** [25] | CNN *spatiotemporal speckle* & *deep learning* pelacakan ujung jarum | Meningkatkan akurasi lokalisasi dan pelacakan jarum pada video USG. | Berfokus pada lokalisasi jarum di workstation; belum terintegrasi dengan segmentasi vena *mobile* dan *overlay* klinis. |
| **Brattain et al. (2021)** [11] | AI-GUIDE (sistem robotik genggam berbasis AI & USG) | Mengintegrasikan visualisasi pembuluh, estimasi jarum, dan panduan akses vaskular. | Memerlukan perangkat robotik khusus yang kompleks dan mahal sehingga kurang portabel. |
| **`[CARI REFERENSI VALID]`** | *YOLOv8 Instance Segmentation / Mobile Edge Ultrasound Vessel Tracking* | *Diisi hasil temuan literatur terkait implementasi YOLO/TFLite & tracking temporal pada USG.* | *Diisi gap spesifik terhadap stabilisasi anti-blink & kalibrasi kedalaman fisik pada tablet Android kelas menengah.* |
| **Penelitian Ini (2026)** | **YOLOv8n-seg FP32 (TFLite) + *Cropped Mask Decoding* + `DepthCalibration` (`SM_T295_D20`) + *Anti-Blink State Machine* (344 ms) / *Bounded Kalman* + `FrameSource` pada Android SM-T295** | **Segmentasi instansi lumen vena *real-time* (mAP@50 92,9%, Precision replay 94,87%), estimasi kedalaman fisik dinding vena (mm), reduksi langkah tampilan 79,7%, bebas *speckle drift*, tervalidasi >10 menit di SM-T295 (0 *mismatch*, 0 *crash*).** | **Posisi Kebaruan:** Integrasi *end-to-end* pada tablet Android kelas menengah tanpa perangkat robotik tambahan, dengan validasi isolasi *self-overlay feedback* dan stabilisasi temporal *accuracy-first*. |

Dengan demikian, penelitian ini mengembangkan kontribusi dari studi-studi sebelumnya dengan merancang sistem *assistive visual guidance* yang portabel dan langsung dapat dijalankan pada tablet Android (Samsung Galaxy Tab A SM-T295) bersama probe USG *wireless* SonoStar. Melalui integrasi **YOLOv8n-seg FP32 (TFLite)**, perbaikan ***cropped mask decoding* 1:1**, **kalibrasi kedalaman fisik berbasis komponen terbesar *mask* (`DepthCalibration`)**, **pemisahan sumber *frame* (`FrameSource`)**, serta **stabilisasi temporal *Anti-Blink* (344 ms) dan interpolasi tampilan (75 ms)** (dengan *Bounded Kalman Filter* sebagai pembanding teruji), sistem diharapkan mampu memberikan panduan posisi dan kedalaman pembuluh vena yang akurat, stabil, bebas kedipan, dan aman secara klinis bagi tenaga medis pada pasien dengan *Difficult Venous Access* (DVA).
