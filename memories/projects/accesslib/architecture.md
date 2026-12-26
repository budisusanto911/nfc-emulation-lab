# Arsitektur AccessLib
Modul Android `:app`, paket `id.accesslib`. MainActivity memperbarui status adaptor NFC, HCE dan perangkat keras Bluetooth LE saat onResume dan saat menerima perubahan NFC. Merek hanya menentukan petunjuk menu dompet.
AndroidReader hanya meneruskan nama teknologi. ReaderSession membatasi satu percobaan di depan layar, berhenti setelah hasil, 20 detik, batal, gangguan NFC atau onPause. Callback lama diabaikan.
ReportModel menyimpan SessionReport selama sesi untuk Lift dan Parkir secara terpisah. Hasil pindai tidak menentukan izin akses. Rotasi mempertahankan hasil yang sudah selesai.
WalletPreferences hanya menyimpan jalur terkonfirmasi dan nama paket pintasan per layanan. Aktivasi, uji pembaca dan pencabutan adalah catatan pengguna selama sesi. Hapus sesi juga membersihkan preferensi.
DeviceOptions dan AccessControls menampilkan pilihan sesuai HP. Daftar aplikasi dimuat saat pemilih dibuka. Jalur aplikasi, dompet, QR dan Bluetooth LE membuka aplikasi pilihan tanpa data kartu. Tidak ada emulasi, pembuatan QR atau koneksi Bluetooth. OperatorQuestion hanya menyediakan draf.
