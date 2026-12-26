package id.accesslib

enum class AccessRoute(val label: String, val instruction: String) {
    UNKNOWN("Belum dikonfirmasi", "Tanyakan pilihan akses HP kepada pengelola."),
    APP("Aplikasi resmi", "Minta tautan resmi dan aktivasi akun dari pengelola."),
    WALLET("Dompet digital", "Pastikan dompet mendukung layanan ini dan minta aktivasi resmi."),
    QR("QR resmi", "Minta aktivasi QR. Tampilkan kode dari aplikasi resmi di pemindai pengelola."),
    BLE("Bluetooth LE", "Minta aktivasi akses Bluetooth LE dan ikuti petunjuk aplikasi resmi di dekat pembaca."),
    UNSUPPORTED("Tidak tersedia", "Gunakan kartu fisik untuk layanan ini.")
}

data class Finding(
    val status: String,
    val technologies: List<String> = emptyList(),
    val advice: String = "Pindai satu kartu untuk melihat teknologinya."
)

data class SessionReport(
    private val results: Map<Service, Finding> = emptyMap(),
    private val plans: Map<Service, AccessPlan> = emptyMap()
) {
    fun plan(service: Service) = plans[service] ?: AccessPlan()
    fun route(service: Service) = plan(service).route
    fun withRoute(service: Service, route: AccessRoute) = withPlan(service, plan(service).choose(route))
    fun withPlan(service: Service, plan: AccessPlan) = copy(plans = plans + (service to plan))
    operator fun get(service: Service) = results[service] ?: Finding("Belum dipindai")

    fun record(scan: Scan): SessionReport {
        val result = when (scan) {
            is Scan.Detected -> scan.service to Finding(
                "Terdeteksi", scan.technologies,
                scan.advice
            )
            is Scan.Timeout -> scan.service to Finding(
                "Belum terdeteksi", advice = if (scan.service == Service.PARKING)
                    "Jika terbaca dari jauh, cek jenis pembaca ke pengelola. Untuk kartu tap, coba kartu NFC pembanding."
                else "Coba kartu NFC pembanding dan cek jenis pembaca ke pengelola."
            )
            is Scan.Failed -> scan.service to Finding("Gagal memindai", advice = "Periksa NFC dan coba lagi.")
            else -> return this
        }
        return copy(results = results + result)
    }
}

val Scan.Detected.advice: String
    get() = when {
        "MifareClassic" in technologies ->
            "HCE Android tidak bisa meniru MIFARE Classic. Gunakan kartu fisik kecuali pengelola menyediakan akses HP terpisah."
        "IsoDep" in technologies ->
            "ISO-DEP terdeteksi. Akses HP tetap memerlukan kredensial resmi yang cocok dengan pembaca."
        technologies == listOf("NfcA") ->
            "HP hanya melaporkan NFC-A. Jenis kartu belum pasti karena dukungan teknologi tambahan berbeda tiap HP."
        else -> "Pemindaian tidak menyalin akses. Tanyakan dukungan HP kepada pengelola."
    }
