# AccessLib

AccessLib memeriksa kemampuan HP Android, mengenali teknologi kartu Lift dan Parkir, lalu membuka aplikasi penerbit sesuai pilihan pengguna. AccessLib tidak menerbitkan kredensial, membuat kode QR, berkomunikasi dengan pembaca lewat Bluetooth, atau meniru kartu. Bawa kartu fisik sampai akses HP diaktifkan dan berhasil diuji pada masing-masing pembaca yang diizinkan.

## Pilihan untuk gedung ini

Kedua kartu sebelumnya terdeteksi sebagai MIFARE Classic pada Redmi Note 15 5G. [HCE Android](https://developer.android.com/develop/connectivity/nfc/hce) memakai ISO-DEP dan tidak dapat menggantikan kartu tersebut. Jika HP lain hanya mendeteksi NFC-A, jenis kartunya belum pasti karena [pengenalan MIFARE Classic bersifat opsional](https://developer.android.com/reference/android/nfc/tech/MifareClassic).

| Kondisi | Langkah yang bisa dipakai |
| --- | --- |
| Pengelola hanya menyediakan kartu fisik | Tetap pakai kartu. Tanyakan apakah tersedia tag fisik resmi berukuran kecil untuk casing HP. Uji tag dengan casing terpasang. |
| Pengelola mengizinkan dompet NFC | Periksa menu kartu akses pada model dan wilayah HP. Ikuti aktivasi resmi. Adanya NFC, HCE atau aplikasi dompet saja belum memastikan akses. |
| Pengelola ingin mendukung banyak merek, termasuk HP tanpa NFC | Cek merek dan model kedua pembaca. Tanyakan dukungan QR dinamis dari aplikasi penerbit atau Bluetooth LE, lisensi, aktivasi dan pencabutan. Pembaca lama mungkin perlu diperbarui atau diganti. |

Contoh teknologi yang perlu dicocokkan oleh pengelola ialah [QR dinamis pada pembaca ZKTeco QR600](https://zkteco.com/en/QR_Reader/QR600-Series) dan [akses Bluetooth LE melalui Armatura ID](https://www.zkteco.co.id/wp-content/uploads/download-manager-files/ARMATURA-Armatura-ID-User-Manual-EN-v1.3.pdf). Kompatibilitas kedua pembaca di gedung ini belum diketahui.

## Pakai di HP

1. Di **Akses HP**, buka **Pilihan akses di HP ini**. Periksa petunjuk menu atau cari aplikasi berdasarkan nama atau paket. Cocokkan paket dengan penerbit. Membuka aplikasi dari sini tidak menyimpan pintasan. Beberapa fitur bawaan hanya muncul di pengaturan.
2. Jika ada NFC, aktifkan lalu pilih **Cek kartu** di Lift atau Parkir. Tempel satu kartu sebelum 20 detik habis. Ulangi untuk layanan lainnya. Pemeriksaan ini opsional.
3. Gunakan **Lihat pesan untuk pengelola** untuk meminta informasi. Salin dan kirim sendiri jika diperlukan.
4. Tekan **Pilih jalur** untuk tiap layanan. Pilih **Tidak tersedia** bila akses HP belum didukung. Hanya centang konfirmasi jika pengelola menyetujui jalur itu. Setelah dikonfirmasi, pilih pintasan aplikasi bila diperlukan.
5. Buka **Akses HP** untuk menghentikan pemindaian sebelum mendekati pembaca. Tekan **Buka aplikasi** untuk menjalankan aplikasi pilihan. Lakukan aktivasi dan uji akses di sana. Catat juga cara mencabut akses jika HP hilang. Kotak centang hanya mencatat laporan pengguna.
6. Hanya jalur terkonfirmasi dan nama paket pintasan tersimpan di penyimpanan privat. Daftar aplikasi dimuat saat pemilih dibuka. Hasil pindai, pilihan sementara dan catatan uji hilang saat sesi berakhir. **Hapus sesi** juga menghapus pilihan tersimpan untuk kedua layanan. Pencabutan akses harus melalui penerbit.

## Batas dukungan perangkat

APK menargetkan perangkat yang dapat menjalankan aplikasi Android mulai API 21 (Android 5.0). Tidak ada syarat merek, Google Play Services, NFC, HCE atau Bluetooth untuk membuka aplikasi. Aplikasi penerbit bisa punya syarat tersendiri. Perangkat tanpa dukungan APK Android memerlukan aplikasi terpisah.

- [Xiaomi Indonesia](https://www.mi.co.id/id/support/faq/details/KA-660240/) menyebut emulasi kartu pada Redmi Note 15 5G dengan ketersediaan menurut wilayah. Menu kartu akses di HyperOS Indonesia belum terverifikasi.
- [OPPO](https://support.oppo.com/sg/answer/?aid=2228639), [vivo Indonesia](https://www.vivo.com/id/about-vivo/news/fitur-nfc-multifunction-vivox50series) dan [HUAWEI](https://consumer.huawei.com/en/mobileservices/wallet/accesscard/) mendokumentasikan fitur pada model tertentu. Keberhasilan Fineasy di OPPO A60 merupakan laporan pengguna.
- Merek hanya menentukan petunjuk pencarian. Perangkat lain seperti realme dan OnePlus mendapat petunjuk umum. Aplikasi memeriksa adaptor NFC, HCE dan perangkat keras Bluetooth LE secara terpisah. Status Bluetooth LE tidak menunjukkan apakah radionya sedang aktif.

## Build dan uji

Gunakan JDK 17 dan Android SDK 34. Atur lokasi SDK lewat Android Studio atau local.properties.

```sh
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:assembleRelease
```

Gunakan emulator atau perangkat uji untuk tes UI karena tes mengubah pilihan dan menghapus sesi. APK debug untuk uji lokal. APK release perlu ditandatangani oleh pemilik aplikasi sebelum distribusi.

- Cek NFC aktif, mati, tidak tersedia, dan layanan NFC dibatasi. Coba kembali dari pengaturan. Cek pilihan QR tanpa NFC dan Bluetooth LE sesuai perangkat. Buka pemilih, cari aplikasi, batalkan lalu periksa kedua jalur.
- Pindai kedua kartu dalam dua urutan. Coba batal, batas waktu, rotasi dan pindah aplikasi. ReaderSession menghentikan pembaca setelah hasil pertama atau interupsi. Callback terlambat diabaikan. AndroidReader hanya meneruskan nama teknologi.
- Uji tiap layanan secara terpisah, termasuk pembukaan ulang aplikasi dan penghapusan sesi. Untuk laporan diagnosis cukup catat model, versi OS, status perangkat dan nama teknologi.
