package id.accesslib

import org.junit.Assert.assertEquals
import org.junit.Test

class CapabilitiesTest {
    @Test fun missingAdapterIsUnavailable() {
        assertEquals(Capabilities(NfcStatus.UNAVAILABLE, false), capabilities(null, false))
    }

    @Test fun togglingNfcPreservesHardwareSupport() {
        for (hce in listOf(true, false)) {
            assertEquals(Capabilities(NfcStatus.OFF, hce), capabilities(false, hce))
            assertEquals(Capabilities(NfcStatus.ON, hce), capabilities(true, hce))
        }
    }
}
