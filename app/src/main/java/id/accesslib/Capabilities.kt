package id.accesslib

enum class NfcStatus(val title: String, val hint: String) {
    UNAVAILABLE("NFC tidak tersedia", "Android tidak mendeteksi adaptor NFC."),
    INACCESSIBLE("NFC tidak bisa diakses", "Periksa pengaturan atau pembatasan NFC di HP, lalu coba lagi."),
    OFF("NFC mati", "Aktifkan NFC di pengaturan HP."),
    ON("NFC aktif", "HP siap memeriksa jenis kartu.")
}

data class Capabilities(val nfc: NfcStatus, val supportsHce: Boolean, val supportsBle: Boolean) {
    val alternatives get() = if (supportsBle) "QR atau Bluetooth LE" else "QR"

    val summary get() = when (nfc) {
        NfcStatus.ON -> "Pindai hanya untuk mengenali kartu. Akses HP perlu aktivasi dari pengelola."
        NfcStatus.OFF -> "Aktifkan NFC untuk memindai. Tanyakan juga akses $alternatives ke pengelola."
        NfcStatus.UNAVAILABLE, NfcStatus.INACCESSIBLE ->
            "Pemindai tidak tersedia. Tanyakan akses $alternatives lewat aplikasi resmi."
    }
}

// Trust a working adapter even when the ROM omits the hardware flag.
fun nfcStatus(declared: Boolean, enabled: () -> Boolean?): NfcStatus =
    tryNfc(NfcStatus.INACCESSIBLE) {
        when (enabled()) {
            null -> if (declared) NfcStatus.INACCESSIBLE else NfcStatus.UNAVAILABLE
            false -> NfcStatus.OFF
            true -> NfcStatus.ON
        }
    }

// Brand only changes the search hints. Never infer access from a brand or app name.
fun walletHint(brand: String, manufacturer: String): String {
    val names = listOf(brand, manufacturer).map { it.trim().lowercase() }
    return when {
        names.any { it in setOf("xiaomi", "redmi", "poco") } ->
            "Cari Kartu akses di pengaturan NFC atau Xiaomi Wallet. Fitur bisa berbeda menurut wilayah HyperOS atau MIUI."
        "oppo" in names ->
            "Cari Kartu akses di pengaturan NFC ColorOS. Pada beberapa HP, periksa juga apakah Fineasy tersedia."
        names.any { it == "vivo" || it == "iqoo" } ->
            "Cari Access Card di NFC Multifunctions atau dompet bawaan, jika tersedia."
        "honor" in names -> "Periksa apakah dompet bawaan HONOR menyediakan Kartu akses."
        "huawei" in names -> "Periksa apakah HUAWEI Wallet menyediakan Access Card pada model dan wilayah ini."
        else -> "Cari Kartu akses, Access Card atau 门禁卡 di pengaturan NFC atau dompet bawaan."
    }
}
