package id.accesslib

enum class NfcStatus { UNAVAILABLE, OFF, ON }

data class Capabilities(val nfc: NfcStatus, val supportsHce: Boolean)

// A missing adapter is different from a disabled radio.
fun capabilities(adapterEnabled: Boolean?, hceFeature: Boolean) = Capabilities(
    nfc = when (adapterEnabled) {
        null -> NfcStatus.UNAVAILABLE
        false -> NfcStatus.OFF
        true -> NfcStatus.ON
    },
    supportsHce = hceFeature
)
