package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class CapabilitiesTest {
    @Test fun missingAdapterIsDifferentFromUnavailableService() {
        assertEquals(NfcStatus.UNAVAILABLE, nfcStatus(false) { null })
        assertEquals(NfcStatus.INACCESSIBLE, nfcStatus(true) { null })
        assertEquals(NfcStatus.INACCESSIBLE, nfcStatus(true) { throw SecurityException() })
        assertEquals(NfcStatus.INACCESSIBLE, nfcStatus(false) { throw UnsupportedOperationException() })
        assertEquals(NfcStatus.INACCESSIBLE, nfcStatus(true) { throw IllegalStateException() })
    }

    @Test fun adapterWinsOverHardwareFlag() {
        for (declared in listOf(true, false)) {
            assertEquals(NfcStatus.OFF, nfcStatus(declared) { false })
            assertEquals(NfcStatus.ON, nfcStatus(declared) { true })
        }
    }

    @Test fun alternativesDependOnlyOnBleHardware() {
        for (nfc in NfcStatus.values()) {
            for (hce in listOf(false, true)) {
                assertEquals("QR", Capabilities(nfc, hce, false).alternatives)
                assertEquals("QR atau Bluetooth LE", Capabilities(nfc, hce, true).alternatives)
            }
        }
    }

    @Test fun brandHintsAreConditionalAndHaveAGenericFallback() {
        for (brand in listOf("Redmi", " POCO ", "XIAOMI")) {
            assertTrue(walletHint(brand, "").contains("Xiaomi Wallet"))
        }
        assertTrue(walletHint("", "OPPO").contains("Fineasy"))
        assertTrue(walletHint("iQOO", "").contains("NFC Multifunctions"))
        assertTrue(walletHint("HONOR", "HUAWEI").contains("HONOR"))
        assertTrue(walletHint("huawei", "").contains("HUAWEI Wallet"))
        for (brand in listOf("realme", "OnePlus", "ZTE", "Infinix", "")) {
            assertTrue(walletHint(brand, "").contains("Access Card"))
        }
    }
}
