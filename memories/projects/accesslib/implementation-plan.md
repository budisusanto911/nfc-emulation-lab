# Rencana implementasi AccessLib

Tujuan akhir adalah memakai Redmi Note 15 untuk akses lift dan parkir. Nilai kedua layanan secara terpisah, sekalipun memakai satu kartu. Fase 1–3 menghasilkan aplikasi diagnosis (MVP). Akses nyata perlu diuji lewat jalur resmi di fase 4.

## Fase 1 — Proyek Android dan pemeriksaan HP

- Siapkan Gradle Wrapper dan satu modul aplikasi. Usulan awal Kotlin, Jetpack Compose, dan minSdk 26. Cocokkan versi dengan JDK dan SDK yang tersedia.
- Tampilkan status NFC (tidak tersedia, mati, aktif) dan dukungan emulasi kartu Android (HCE) secara terpisah. Perbarui status saat kembali dari pengaturan.
- Sambil berjalan, cek varian HP, jumlah kartu, cara baca parkir (tap atau jarak jauh), dan opsi akses HP dari masing-masing pengelola. Jawaban ini tidak menghambat pembuatan aplikasi.

**Selesai bila** build debug dan tes pemetaan status lulus. Catat hasil uji perubahan NFC di Redmi secara terpisah dari simulasi.

## Fase 2 — Pemindai teknologi kartu

- Pilih Lift atau Parkir. Aktifkan NFC Reader Mode hanya saat layar pemindai aktif. Ambil nama teknologi dari daftar yang dilaporkan Android.
- Tampilkan keadaan siap, terdeteksi, belum terdeteksi, dan coba lagi. Cegah hasil ganda saat kartu tetap menempel. Jangan mencatat UID, kunci, atau isi kartu.

**Selesai bila** tes mencakup NFC mati, kartu ditempel berulang, batas waktu habis, dan keluar dari layar. Uji setiap kartu fisik yang tersedia. Catat yang belum diuji.

## Fase 3 — Laporan kompatibilitas per layanan

- Tampilkan hasil lift dan parkir berdampingan. Pisahkan kemampuan HP, hasil pemindaian, dan status dukungan akses digital dari pengelola.
- Jika kartu tidak terdeteksi, coba kartu NFC pembanding dan cek jenis pembaca ke pengelola. Untuk parkir jarak jauh, prioritaskan konfirmasi sistem parkir.
- Gunakan data sementara selama sesi. Tambahkan penyimpanan lokal hanya jika riwayat diperlukan.

**Selesai bila** tes dengan data sintetis mencakup lift terdeteksi dan parkir belum terdeteksi, serta kebalikannya. Hasil pindai saja tidak pernah menghasilkan label akses berhasil.

## Fase 4 — Akses digital resmi per layanan

- Jika pengelola menyediakan aplikasi atau dompet digital, uji aktivasi melalui jalur tersebut. Jika tersedia SDK resmi dan izin integrasi, gunakan lingkungan uji vendor untuk pendaftaran, penggunaan, dan pencabutan akses.
- Jika dukungan belum jelas, tandai menunggu konfirmasi. Jika tidak tersedia, hentikan integrasi untuk layanan itu dan pertahankan fungsi diagnosis. Layanan lain tetap bisa lanjut.

**Selesai per layanan bila** akses yang diizinkan berhasil diuji di pembaca terkait dan prosedur pencabutan dikonfirmasi. Catat apakah akses berjalan lewat AccessLib atau aplikasi pengelola.

## Fase 5 — Pengujian lintas perangkat

- Setelah alur Redmi stabil, ulangi tes pada perangkat Xiaomi/POCO, OPPO, vivo, atau realme yang tersedia. Catat model, versi OS, kondisi NFC, dan hasil tiap layanan.
- Uji kembali setelah aplikasi masuk latar belakang, NFC dimatikan, dan aplikasi dibuka ulang. Periksa log untuk memastikan data kartu tidak muncul.

**Selesai bila** setiap model yang diklaim didukung punya hasil uji fisik, batasan tercatat, dan APK kandidat rilis lolos pemeriksaan privasi.
