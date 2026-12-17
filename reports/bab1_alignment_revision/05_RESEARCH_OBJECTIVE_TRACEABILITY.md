# 05. Ketertelusuran Tujuan Penelitian


**Tanggal audit:** 10 Desember 2026  
**Dokumen sumber yang tidak diubah:** `Progres_PA.docx`  
**SHA-256 sumber sebelum revisi:** `004BAE11F375EAC1A80D852651BE7BFA6D60317E24D034ADEBAD6849EDB95E4D`  
**Dokumen keluaran:** `Progres_PA_Revisi_BAB_1.docx`  
**SHA-256 keluaran:** `C752BB1C99D52167CF326F9068A087FE11D98F3DA8A33F1A2EE0B8F8AB7BEA6D`


| ID | Rumusan masalah | Tujuan khusus revisi | Implementasi/bukti | Status | Klaim yang diperbolehkan |
|---|---|---|---|---|---|
| RM-1 | Menyiapkan masukan frame USG Android | Akuisisi, sumber frame, ROI, letterbox, normalisasi | `FrameSource`, `MediaProjectionFrameSource`, `RecordedVideoFrameSource`, `YoloDetector` | Implementasi ada; validasi live belum lengkap | Pipeline masukan dan replay bersih tersedia. |
| RM-2 | Segmentasi vena dan kontinuitas antarframe | Segmentasi YOLOv8-Seg serta stabilisasi tampilan | `YoloV8_320.tflite`, mask decode, `AntiBlinkStateMachine`, telemetry replay | Implementasi ada; evaluasi terbatas | Mask vena dan anti-blink minimal diuji pada replay. |
| RM-3 | Kedalaman vena dari geometri | Kedalaman anterior/pusat/posterior berbasis mask dan profil | `DepthCalibration`; laporan kedalaman fisik tanpa baris acuan | Parsial | Konversi geometri/profil ada; akurasi fisik belum terbukti. |
| RM-4 | Tip-shaft, kedalaman, dan sudut jarum | Modul jarum tahap lanjut | Tidak ada detector/tracker produksi; citra awal di air | Direncanakan | Sasaran riset dipertahankan, bukan hasil periode ini. |

## Larangan inferensi

- RM-1 tidak membuktikan sumber live bebas overlay atau setara dengan replay.
- RM-2 tidak membuktikan tracking gerak prediktif, performa klinis, atau 60 FPS inferensi.
- RM-3 tidak membuktikan MAE/RMSE fisik tanpa phantom/kaliper referensi.
- RM-4 tidak dapat diklaim tercapai sebelum dataset, anotasi, implementasi, dan evaluasi tersedia.
