# AccessLib

Aplikasi Android untuk mengecek NFC dan HCE, mengenali teknologi kartu Lift dan Parkir, serta membuka aplikasi penerbit yang dipilih pengguna. AccessLib tidak menerbitkan kredensial atau mengemulasikan kartu. Selama belum ada aktivasi resmi dan uji pembaca, bawa kartu fisik.

## Pakai di HP

1. Aktifkan NFC. Di **Akses HP**, tekan **Cek kartu** pada Lift atau Parkir dan tempelkan satu kartu sebelum hitung mundur 20 detik selesai. Ulangi untuk layanan lain. Teknologi yang sama belum tentu berarti sistem aksesnya sama.
2. Gunakan **Lihat pesan untuk pengelola** untuk menanyakan dukungan akses HP. Salin pesan jika perlu. Pengiriman dilakukan sendiri.
3. Pilih jalur per layanan. Jika sekadar mencoba, biarkan kotak konfirmasi kosong. Jika pengelola tidak mendukung, pilih **Tidak tersedia**.
4. Setelah konfirmasi, pilih pintasan opsional ke aplikasi yang sudah terpasang. Cocokkan nama paket dengan pengelola terlebih dahulu. Daftar aplikasi hanya dimuat saat pemilih dibuka. Pintasan membuka aplikasi tanpa mengirim data kartu.
5. Buka **Akses HP** untuk menghentikan pemindai sebelum mendekati pembaca. Pilih **Buka aplikasi** jika pintasan tersedia. Selesaikan aktivasi di aplikasi resmi dan uji di pembaca yang diizinkan. Catat hasil dan pastikan prosedur pencabutan jika HP hilang. Kotak centang hanya mencatat laporan pengguna.
6. Jalur terkonfirmasi dan nama paket pintasan tersimpan di penyimpanan privat aplikasi. Hasil pindai, pilihan sementara dan catatan uji hilang saat sesi berakhir. **Hapus sesi** juga menghapus pilihan tersimpan untuk kedua layanan. Pencabutan akses harus melalui penerbit.

## Build dan uji

Gunakan JDK 17 dan Android SDK 34. Atur lokasi SDK lewat Android Studio atau local.properties.

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:assembleRelease
```

Untuk pengujian UI, gunakan perangkat uji atau emulator. Gunakan APK debug untuk uji lokal. APK release perlu ditandatangani oleh pemilik aplikasi sebelum distribusi.

## Uji perangkat

- Periksa status saat NFC mati, aktif, dan tidak tersedia. Coba kembali dari pengaturan NFC.
- Batalkan pemindaian, tunggu batas waktu, lalu coba pindah aplikasi saat memindai. Pastikan pembacaan berhenti.
- Uji kedua urutan pemindaian dan rotasi layar. Perubahan jalur satu layanan tidak boleh mengubah layanan lainnya.
- Verifikasi pintasan, pembatalan dan penghapusan sesi. Simpan hanya model, versi OS, status perangkat dan nama teknologi dalam laporan diagnosis.

## Perilaku pemindai

ReaderSession mengatur satu percobaan per waktu. Tombol batal, batas waktu, NFC yang dimatikan, atau aplikasi yang kehilangan fokus menghentikan percobaan. Mulai lagi setelah kembali ke aplikasi. Rotasi layar membatalkan pemindaian aktif dan mempertahankan laporan yang sudah selesai. AndroidReader hanya meneruskan nama teknologi ke sesi.

Tes ReaderSessionTest memakai pembaca sintetis. Tes ini memeriksa callback terlambat, kegagalan driver, dan pembersihan timer tanpa memerlukan HP. Tes antarmuka bisa dikompilasi tanpa perangkat lewat `./gradlew :app:assembleDebugAndroidTest`.
# nfc-emulation-lab
