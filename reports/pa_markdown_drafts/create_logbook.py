from docx import Document
from docx.shared import Inches, Pt, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_SECTION
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

doc = Document()
sec = doc.sections[0]
sec.page_width = Cm(21.0)
sec.page_height = Cm(29.7)
sec.top_margin = Cm(2.2)
sec.bottom_margin = Cm(2.0)
sec.left_margin = Cm(2.5)
sec.right_margin = Cm(2.5)

styles = doc.styles
for name in ["Normal", "Title", "Heading 1", "Heading 2"]:
    st = styles[name]
    st.font.name = "Times New Roman"
    st._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
styles["Normal"].font.size = Pt(12)
styles["Normal"].paragraph_format.line_spacing = 1.08
styles["Normal"].paragraph_format.space_after = Pt(6)
styles["Title"].font.size = Pt(16)
styles["Title"].font.bold = True
styles["Title"].paragraph_format.space_after = Pt(12)

days = [
    ("Hari 1 - Analisis Arsitektur dan Kebutuhan Aplikasi Deteksi Vena USG", [
        "Pada hari pertama kegiatan difokuskan pada pemahaman menyeluruh terhadap aplikasi deteksi vena berbasis citra ultrasonografi. Analisis dimulai dari alur penggunaan aplikasi, yaitu pengguna membuka aplikasi, memberikan izin overlay dan perekaman layar, kemudian sistem menjalankan layanan deteksi melalui MediaProjection. Citra layar dari perangkat USG ditangkap sebagai frame, diteruskan ke tahap prapemrosesan, lalu dianalisis menggunakan model YOLOv8-segmentation.",
        "Struktur aplikasi dipelajari untuk membedakan tanggung jawab MainActivity, VeinDetectionService, MediaProjectionFrameSource, YoloDetector, OverlayView, serta komponen temporal dan depth. Pemisahan ini penting karena proses antarmuka tidak boleh menjadi satu-satunya pemilik proses deteksi yang harus tetap berjalan ketika aplikasi berpindah ke background. Layanan foreground digunakan agar proses penangkapan dan inferensi mempunyai siklus hidup yang lebih panjang daripada Activity.",
        "Selain arsitektur perangkat lunak, kebutuhan fungsional juga dicatat. Aplikasi harus mampu menampilkan bounding box dan mask segmentasi pada posisi yang sesuai, memberikan informasi confidence, menghitung kedalaman vena berdasarkan kalibrasi, serta mempertahankan target ketika terjadi kehilangan deteksi sesaat. Kebutuhan nonfungsional yang menjadi perhatian adalah latensi rendah, kestabilan frame, penggunaan memori yang terkendali, dan tidak adanya gangguan pada pemeriksaan ultrasonografi.",
        "Hasil analisis hari pertama menjadi dasar untuk kegiatan berikutnya. Setiap perubahan harus dapat diuji secara terpisah sehingga peningkatan akurasi model tidak tercampur dengan masalah capture, overlay, atau lifecycle Android. Pendekatan ini juga membantu menjaga model FP32, threshold, segmentasi, kalibrasi depth, dan parameter temporal tetap konsisten selama proses validasi."
    ]),
    ("Hari 2 - Implementasi Stabilitas Temporal, EMA, dan Anti-Blink", [
        "Kegiatan hari kedua berfokus pada pengolahan temporal untuk mengurangi kedipan hasil deteksi. Deteksi YOLO pada satu frame dapat berubah karena noise, perubahan kontras, gerakan probe, atau kualitas citra USG. Jika setiap hasil frame langsung dirender, bounding box dapat menghilang dan muncul kembali secara cepat sehingga mengurangi kepercayaan pengguna. Oleh sebab itu, hasil deteksi tidak hanya diperlakukan sebagai keputusan per frame, tetapi juga dibandingkan dengan riwayat frame sebelumnya.",
        "Exponential Moving Average atau EMA digunakan untuk menghaluskan perubahan koordinat bounding box dan parameter visual. Nilai baru diberi bobot tertentu, sedangkan nilai sebelumnya tetap dipertahankan sebagian. Mekanisme ini membuat posisi visual lebih stabil tanpa menambah antrean frame yang panjang. Pada kondisi objek bergerak cepat, bobot dapat dibuat lebih responsif agar tampilan tidak tertinggal dari posisi vena sebenarnya.",
        "AntiBlinkStateMachine digunakan untuk mengatur perpindahan keadaan target, misalnya SEARCH, LOCKED, COAST, dan LOST. Ketika satu frame tidak menghasilkan deteksi, sistem tidak langsung menghapus target. Sistem mempertahankan keadaan sementara selama toleransi coast 344 ms. Interpolasi visual 75 ms digunakan untuk membuat transisi posisi lebih halus. Parameter tersebut dipertahankan karena sudah menjadi bagian dari konfigurasi produksi yang dibekukan.",
        "Pengujian dilakukan dengan membandingkan hasil raw detection, hasil EMA, dan hasil temporal. Perbandingan tidak hanya melihat tampilan, tetapi juga memeriksa apakah state berubah secara logis, apakah target palsu tidak dipertahankan terlalu lama, dan apakah kehilangan target akhirnya menghasilkan LOST. Implementasi ini penting karena tujuan temporal bukan menciptakan deteksi baru, melainkan menjaga kontinuitas visual dari deteksi yang memang didukung oleh bukti citra."
    ]),
    ("Hari 3 - Validasi Replay, Segmentasi, dan Input Sebelum Inferensi", [
        "Hari ketiga digunakan untuk memastikan pipeline dapat diuji secara berulang menggunakan RecordedVideoFrameSource. Sumber video rekaman dipilih sebagai jalur validasi terkontrol karena frame, urutan waktu, dan kondisi pengujian dapat diulang tanpa ketergantungan pada perangkat fisik. Dengan demikian, perubahan pada YOLO, temporal state, segmentasi, atau depth dapat dibandingkan menggunakan masukan yang sama.",
        "Pada validasi replay, setiap proses inferensi dicatat ke dalam CSV, termasuk nomor frame, timestamp, hasil deteksi, keadaan temporal, nilai coast, validitas depth, dan status sesi. Smoke test yang tersedia mensyaratkan 20 inferensi selesai, 20 pembaruan temporal tercatat, serta adanya SESSION_START dan SESSION_END. Hasil tersebut digunakan sebagai pemeriksaan regresi agar perubahan pada lifecycle atau application ID tidak merusak jalur ilmiah yang sudah stabil.",
        "Audit penting lainnya adalah pemeriksaan bitmap tepat sebelum YOLO menerima input. Pemeriksaan ini berbeda dari screenshot layar setelah overlay dirender. Bitmap pre-inference harus mewakili citra sumber yang benar-benar dianalisis model. Jika bounding box, mask, HUD, atau teks depth ikut masuk ke bitmap, dapat terjadi self-feedback: keluaran model pada satu frame menjadi bagian dari masukan frame berikutnya.",
        "Kegiatan hari ketiga menghasilkan pemahaman bahwa validasi replay dan validasi live harus dipisahkan. Replay dapat menyatakan pipeline pemrosesan berjalan konsisten, tetapi tidak otomatis membuktikan MediaProjection bertahan ketika aplikasi masuk background. Sebaliknya, MediaProjection yang bertahan tidak otomatis membuktikan input YOLO bebas dari overlay. Kedua aspek tersebut harus dilaporkan secara terpisah."
    ]),
    ("Hari 4 - Diagnostik MediaProjection dan Perbandingan Identitas Package", [
        "Hari keempat berfokus pada masalah perangkat Samsung SM-T295 Android 11, yaitu MediaProjection berhenti ketika aplikasi berpindah ke background. Trace lifecycle menunjukkan PID dan foreground service tetap hidup, tetapi dumpsys media_projection menjadi null, VirtualDisplay dilepas oleh framework, dan callback MEDIA_PROJECTION_ON_STOP dipanggil. Hal ini membuktikan bahwa masalah awal bukan sekadar Activity berhenti atau service bound-only.",
    "Untuk membedakan masalah platform dan aplikasi, dibuat projection-probe yang hanya berisi Activity, foreground service mediaProjection, ImageReader, VirtualDisplay, dan penghitung frame. Probe independen mampu bertahan setelah HOME dan ketika SonoStar dibuka. Sebaliknya, logika capture yang sama ketika di-host oleh package produksi lama mengalami kegagalan. Pengujian 2x2 kemudian memperlihatkan bahwa package lama merupakan batas kegagalan yang paling konsisten.",
        "Sebagai kontrol, dibuat flavor clean dengan applicationId com.example.usgandroidapp.v2. Source namespace tetap dipertahankan sehingga eksperimen tidak tercampur dengan refactor Java package. APK clean memperoleh izin overlay dan consent MediaProjection baru. Pengujian awal menunjukkan capture-only dan full production clean-ID dapat mempertahankan projection lebih baik dibandingkan identitas legacy.",
        "Kesimpulan hari keempat masih harus dibatasi pada bukti yang benar-benar tersedia. Legacy package didokumentasikan sebagai identitas historis yang gagal pada runtime SM-T295, sedangkan clean-ID menjadi kandidat migrasi. Namun migrasi belum boleh dinyatakan tersertifikasi sebelum seluruh trial 120 detik, duplicate-session, explicit stop, restart, dan audit self-capture selesai."
    ]),
    ("Hari 5 - Validasi Clean Application ID dan Penyusunan Kesimpulan", [
        "Hari kelima digunakan untuk melanjutkan validasi applicationId baru com.example.usgandroidapp.v2. APK diperiksa kembali agar hash model FP32 tetap 778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE dan hash APK sesuai kandidat clean yang diuji. Pemeriksaan ini penting agar hasil fisik tidak tercampur dengan build lain atau perubahan model yang tidak disengaja.",
        "Beberapa quick gate clean-ID menunjukkan MediaProjection aktif setelah HOME dan ketika SonoStar berada di foreground. Satu sesi full production juga bertahan lebih dari 120 detik. Navigasi kembali ke aplikasi tidak menunjukkan duplikasi service atau projection pada pemeriksaan singkat, sedangkan Stop membuat dumpsys media_projection menjadi null dan Activity kembali ke status siap. Hasil ini merupakan indikasi positif, tetapi belum menggantikan persyaratan tiga trial independen untuk setiap skenario.",
        "Acceptance matrix kemudian diperbarui dengan status PASS, PARTIAL, atau NOT_RUN. Status NOT_RUN digunakan untuk gate yang belum mempunyai durasi atau jumlah trial yang disyaratkan, bukan dianggap sebagai kegagalan teknis. Self-capture pre-inference juga belum boleh diklasifikasikan bersih sebelum bitmap yang sama dengan input YOLO berhasil disimpan dalam tiga kondisi: sebelum overlay, saat bbox/mask terlihat, dan saat HUD/depth terlihat.",
        "Kesimpulan akhir kegiatan adalah clean application ID merupakan kandidat migrasi yang kuat dan legacy package tetap dipertahankan sebagai bukti historis. Akan tetapi, keputusan produksi final harus menunggu kelengkapan acceptance gate. Pendekatan ini menjaga integritas laporan karena tidak mengubah algoritma, tidak menutupi keterbatasan data, dan memisahkan keberhasilan background persistence dari keamanan input visual model."
    ])
]

for idx, (title, paras) in enumerate(days):
    if idx:
        doc.add_page_break()
    p = doc.add_paragraph(style="Title")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run(title)
    meta = doc.add_paragraph()
    meta.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = meta.add_run("Logbook kegiatan penelitian dan pengembangan aplikasi")
    run.italic = True
    run.font.size = Pt(11)
    for text in paras:
        p = doc.add_paragraph(text)
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

out = "Logbook_5_Hari_Validasi_Aplikasi_USG.docx"
doc.save(out)
print(out)
