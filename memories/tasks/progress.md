# Progres
2026-12-23 — Panduan bersama dan skill memori dibuat. Belum ada uji perangkat.

2026-12-23 — Rencana lima fase tersedia dari tugas aktif. Implementasi belum dimulai.
2026-12-23 — Fase 1. Build debug berhasil, 2 tes JVM lulus. APK dipasang via USB dan dibuka pada Redmi Note 15 5G (25098RA98G, Android 16 API 36). Teks UI NFC aktif dan HCE didukung cocok dengan sistem. NFC mati dan adaptor absen diuji di JVM saja.
2026-12-23 — Fase 2 v0.2.0. Build debug berhasil, 7 tes JVM lulus termasuk pemindaian berulang, batas waktu, pembatalan, NFC mati dan pergantian layanan. APK dipasang dan layar NFC mati terverifikasi di Redmi. Setelah NFC aktif, pemindaian fisik Parkir menampilkan NfcA dan MifareClassic. Pindai ulang berhasil masuk ke layar menunggu.
2026-12-23 — Fase 3 v0.3.0 dipasang di Redmi. Laporan dua kolom terverifikasi di perangkat. 10 tes JVM lulus termasuk kedua kombinasi hasil sintetis. Belum ada uji fisik dua kartu dalam satu sesi.
2026-12-23 — Terverifikasi pada layar Redmi v0.3.0 dalam satu sesi. Lift dan Parkir masing-masing terdeteksi NfcA dan MifareClassic. Pengguna belum tahu dukungan akses digital.
2026-12-23 — v0.4.0 build debug dan 12 tes JVM lulus. Instalasi Redmi berhasil, tampilan belum diverifikasi karena layar tidur.
2026-12-23 — APK v0.4.0 di Redmi cocok dengan build lokal. NFC aktif. UI menampilkan dua tombol Pilih jalur serta Lihat pesan untuk pengelola. Android menolak input ketukan melalui ADB.
2026-12-23 — v0.5.0 debug di Redmi. Tes JVM 17/17 dan Compose di perangkat 3/3 lulus. Draf, konfirmasi, pembatalan pemilih pintasan, pembuatan ulang aktivitas dan hapus sesi diuji. Paket tes dicopot.
Build release tanpa tanda tangan berhasil. Lint 0 error, 6 peringatan dependensi dan backup. Arsip sumber di build/deliverables.
2026-12-23 — v0.6.0 kode lokal. 23/23 tes JVM lulus. APK debug, release tanpa tanda tangan, dan paket tes UI berhasil dikompilasi. Lint 0 error, 5 peringatan versi dependensi. ZIP sumber dan tanda tangan debug terverifikasi. Tanpa pemasangan ke HP.
2026-12-23 — v0.6.0 debug dipasang dan dijalankan di Redmi. NFC aktif, layar tidur. Android melaporkan pemasangan paket tes dibatalkan, sehingga tes UI belum dijalankan.
2026-12-23 — v0.6.0 di Redmi Note 15 5G. Tes UI 3/3 lulus (draf, pemilihan pintasan, perubahan jalur dan reset sesi). Paket tes dicopot dan AccessLib dibuka kembali. Layar menunjukkan NFC aktif, Lift dan Parkir belum dipindai.
2026-12-25 — v0.7.0 debug berhasil dibangun. JVM 24/24, lint 0 error dan 5 peringatan. UI 4/4 di emulator API 33 sebelum penyesuaian teks terakhir. NFC fisik dan pembaca tidak diuji. Redmi tidak terhubung.
2026-12-25 — Redmi Note 15 5G terhubung via USB, Android 16 HyperOS OS3.0.303.0.WPQIDXM (kunzite_id_global), NFC mati, HCE tersedia. Xiaomi Wallet tidak ditemukan sebagai aplikasi yang dapat dibuka. AccessLib v0.6.0 masih terpasang.
2026-12-26 — v0.8.0 debug terverifikasi dan terpasang di Redmi. Lift dan Parkir tampil, NFC mati. JVM 26/26. Lint 0 error, 5 peringatan dependensi. UI emulator API 33 sempat gagal saat menunggu tampilan, lalu 6/6 lulus dengan layar aktif dan animasi mati. Belum uji kartu atau pembaca.
2026-12-26 — v0.9.0 debug. APK minimum API 21, tanda tangan debug v1/v2 terverifikasi. JVM 31/31, lint 0 error dan 5 peringatan versi. Setelah perbaikan pemilih tes Bluetooth LE, UI 9/9 di emulator API 33 tanpa NFC. Pencarian dan pembukaan Pengaturan berhasil tanpa mengubah jalur. Belum diuji pada Android 5, HP fisik atau pembaca.
