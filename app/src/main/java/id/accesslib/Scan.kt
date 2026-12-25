package id.accesslib

enum class Service(val label: String) { LIFT("Lift"), PARKING("Parkir") }

// Each attempt has its own identity, including retries for the same service.
class Attempt(val service: Service)

sealed interface Scan {
    object Idle : Scan
    class Waiting(val attempt: Attempt) : Scan
    class Detected(val service: Service, val technologies: List<String>) : Scan
    class Timeout(val service: Service) : Scan
    class Failed(val service: Service) : Scan
}

fun startScan(service: Service, nfc: NfcStatus): Scan =
    if (nfc == NfcStatus.ON) Scan.Waiting(Attempt(service)) else Scan.Idle

fun Scan.interrupt(): Scan = if (this is Scan.Waiting) Scan.Idle else this

fun Scan.finish(attempt: Attempt, result: Scan): Scan =
    if (this is Scan.Waiting && this.attempt === attempt) result else this

fun Scan.detect(attempt: Attempt, names: List<String>): Scan {
    val technologies = names.map { it.substringAfterLast('.') }.filter { it.isNotBlank() }.distinct()
    return finish(attempt, Scan.Detected(attempt.service, technologies))
}
