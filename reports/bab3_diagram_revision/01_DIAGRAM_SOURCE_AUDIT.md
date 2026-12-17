# Audit Diagram dan Sumber Implementasi BAB 3

**Ruang lingkup.** Audit ini digunakan untuk restrukturisasi BAB 3. Tidak ada berkas aplikasi, model, konfigurasi produksi, dataset, hasil eksperimen, diagram sumber, maupun dokumen Word sumber yang diubah.

## Identitas artefak

| Artefak | Hasil verifikasi |
|---|---|
| Dokumen masukan | `Panduan_Progres_PA_SarjanaTerapan_A4 (1)_revisi_laporan_progres.docx`; 401 paragraf, 18 tabel, 14 gambar inline, 7 section. BAB 3 berada di antara BAB 2 dan BAB 4. |
| Diagram utama | `diagram_desain_sistem_revisi.png`; PNG RGBA 4693 × 2503 piksel; SHA-256 `aa411572e8ce652ae040fe78edef6dc6e6adc2d9007b671ec97db02465617232`. Digunakan apa adanya sebagai Gambar 3.1. |
| Jalur aktif | `VeinDetectionService` menggunakan `YoloV8_320.tflite`, CPU empat thread, dan mode default `MINIMAL_ANTIBLINK`. |
| Batas evidensi | Bukti replay pada SM-T295 tersedia. Akurasi kedalaman terhadap acuan fisik independen, evaluasi klinis, dan modul jarum belum terbukti sebagai keluaran produksi. |

## Inventaris blok diagram dan keterlacakan

| Blok diagram | Fungsi sistem | Implementasi terkait | Parameter aktual | Status implementasi | Status validasi | Subbab |
|---|---|---|---|---|---|---|
| Transduser USG wireless SonoStar | Sumber tampilan citra B-mode | Sumber luar aplikasi; profil `DepthCalibration` menyebut SonoStar D:20 mm | Protokol/frekuensi tidak tersedia | Di luar aplikasi | Tidak dievaluasi sebagai perangkat medis | 3.2.1 |
| Tablet Android SM-T295 | Platform on-device | Aplikasi Android, TFLite | SM-T295, Android 11, Snapdragon 429; bukti lingkungan tersedia | Digunakan | Bukti replay on-device tersedia | 3.2.1 |
| FrameSource / Projection / Video | Memisahkan asal frame | `FrameSource`, `MediaProjectionFrameSource`, `RecordedVideoFrameSource` | timestamp, indeks frame; slot frame terbaru di service | Ada | Replay lebih terisolasi; MediaProjection memiliki risiko memasukkan overlay | 3.2.1 |
| Smart ROI / letterbox 320×320 | Menyiapkan masukan model | `VeinDetectionService`, `YoloDetector` | ROI W 0,60; H 0,45; top 0,07; 320×320 | Ada | Diuji sebagai bagian replay | 3.2.2 |
| Normalisasi Float32 NCHW | Membentuk tensor masukan | `YoloDetector` | `[1,3,320,320]`, rentang 0–1 | Ada | Kontrak model didokumentasikan | 3.2.2 |
| YOLOv8n-seg FP32 | Deteksi instance dan mask vena | `YoloDetector` | model `YoloV8_320.tflite`; CPU 4 thread; keluaran `[1,37,2100]` dan `[1,32,80,80]` | Ada | Replay, bukan validasi klinis | 3.2.3 |
| NMS / cropped mask decoding 1:1 | Menyaring kandidat dan mengembalikan mask ke area deteksi | `YoloDetector` | confidence 0,35; IoU 0,45; mask 0,45; bbox min. 12 px | Ada | Konsistensi bbox–mask direkam pada replay | 3.2.3 |
| Anti-Blink FSM | Menahan hasil segar pada kehilangan sementara | `AntiBlinkStateMachine` | SEARCH, LOCKED, COAST, LOST; coast 344 ms | Jalur produksi | Replay temporal tersedia; bukan bukti klinis | 3.2.4 |
| Hysteresis / Kalman | Opsi pemilihan/pelacakan temporal | `VeinDetectionService`, `VeinKalmanTracker` | 0,55/0,40 untuk mode alternatif | Ada sebagai opsi, tidak bersama mode produksi minimal | Tidak dinarasikan sebagai jalur produksi | 3.2.4 |
| Deteksi dan pelacakan jarum | Tip, shaft, lintasan | Tidak dipanggil oleh service produksi | — | Rancangan tahap lanjut | Belum tervalidasi | 3.2.5 |
| Ekstraksi geometri mask | Dinding anterior, pusat, posterior | `DepthCalibration` | komponen terbesar ketetanggaan-8 | Ada | Validitas geometri internal, bukan akurasi fisik | 3.2.6 |
| Kalibrasi SM_T295_D20 | Piksel ke milimeter | `DepthCalibration` | 1280×800; y origin/skin 56; y bottom 416; D 20 mm; 0,055556 mm/px | Ada bila geometri cocok | Akurasi terhadap ground truth independen masih pending | 3.2.6 |
| OverlayView / HUD | Menampilkan mask, bbox, reticle dan kedalaman | `OverlayView` | interpolasi 75 ms; snap >110 px; `Choreographer` | Ada | 60 Hz adalah mekanisme vsync yang diminta, bukan FPS inferensi terukur | 3.2.7 |

## Jalur yang benar-benar aktif

Pada konfigurasi minimal, frame terbaru dipilih oleh service, dicrop pada ROI tetap, di-letterbox, dinormalisasi dan diinferensikan. Kandidat dengan confidence terbesar diteruskan ke `AntiBlinkStateMachine`; hasil segar membuat keadaan LOCKED, sedangkan miss dapat memasuki COAST hingga 344 ms sebelum LOST. `OverlayView` menginterpolasi presentasi secara visual tanpa mengganti koordinat otoritatif dari detector/state machine. Geometri mask dan profil kalibrasi dipakai untuk nilai kedalaman vena bila valid.

`RecordedVideoFrameSource` memberi jalur ulang yang deterministik dan mendokumentasikan bitmap pre-inference yang bersih dari jendela aplikasi. Jalur live memakai `MediaProjectionFrameSource`; karena sumber ini menangkap layar, isolasi citra dari overlay harus terus diperlakukan sebagai risiko yang perlu diuji pada perangkat.

## Hal yang sengaja tidak diklaim

Tidak terdapat dasar untuk mengklaim RML-BF atau CLAHE sebagai tahap produksi, normalisasi benar-benar bebas garbage collection, deteksi/pelacakan jarum telah aktif, sudut jarum telah dihitung, inference berjalan 60 FPS, atau akurasi kedalaman fisik/klinis telah terbukti. Buffer masukan dan keluaran yang dialokasikan saat inisialisasi hanya mendukung klaim pengurangan alokasi berulang, bukan klaim profil GC nol.
