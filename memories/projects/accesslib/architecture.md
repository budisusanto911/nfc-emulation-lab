# Arsitektur fase 4
Modul Android `:app`, paket `id.accesslib`. MainActivity membaca status NFC/HCE saat onResume dan saat status adaptor berubah. Compose menampilkan Inspector dan Scanner. Capabilities.kt dan Scan.kt diuji di JVM.
Setiap percobaan memiliki identitas sendiri. Reader Mode berjalan hanya saat menunggu kartu, berhenti setelah hasil pertama, 20 detik, pembatalan, NFC mati atau onPause. Callback lama diabaikan.
Hanya nama teknologi dari techList ditampilkan selama sesi. Pemeriksaan NDEF dilewati. Tidak ada penyimpanan data kartu atau emulasi akses.
ReportModel menyimpan SessionReport di memori selama sesi. Hasil terakhir Lift dan Parkir terpisah, termasuk saat rotasi. Konfirmasi pengelola tidak disimpulkan dari pemindaian.
AccessRoute mencatat jawaban pengelola secara manual selama sesi. Operator.kt menyediakan draf untuk disalin. Tidak ada pengiriman atau aktivasi otomatis.
v0.5.0 — AccessPlan mencatat konfirmasi, aktivasi, uji pembaca dan prosedur pencabutan per layanan. AccessControls membuka aplikasi pilihan tanpa menyertakan data. Pilihan paket dan laporan dihapus saat sesi berakhir.
v0.6.0 — ReaderSession mengatur siklus pembaca dan batas waktu di thread utama. AndroidReader membungkus adaptor NFC. Tes ReaderSessionTest menggunakan pembaca sintetis.
