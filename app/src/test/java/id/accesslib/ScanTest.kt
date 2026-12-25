package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class ScanTest {
    private val lift = Service.LIFT
    private val waiting = startScan(lift, NfcStatus.ON) as Scan.Waiting
    private val attempt = waiting.attempt

    @Test fun disabledOrMissingNfcBlocksScan() {
        assertSame(Scan.Idle, startScan(lift, NfcStatus.OFF))
        assertSame(Scan.Idle, startScan(lift, NfcStatus.UNAVAILABLE))
    }

    @Test fun firstDetectionWins() {
        val hit = waiting.detect(attempt, listOf("android.nfc.tech.NfcA", "IsoDep", "NfcA")) as Scan.Detected
        assertEquals(listOf("NfcA", "IsoDep"), hit.technologies)
        assertEquals(lift, hit.service)
        assertSame(hit, hit.detect(attempt, listOf("NfcB")))
        assertSame(hit, hit.finish(attempt, Scan.Timeout(lift)))
    }

    @Test fun timeoutIgnoresLateCardAndRetryIsIndependent() {
        val timeout = waiting.finish(attempt, Scan.Timeout(lift))
        assertTrue(timeout is Scan.Timeout)
        assertSame(timeout, timeout.detect(attempt, listOf("NfcA")))
        val retry = startScan(lift, NfcStatus.ON) as Scan.Waiting
        assertSame(retry, retry.detect(attempt, listOf("NfcA")))
        assertTrue(retry.detect(retry.attempt, listOf("NfcB")) is Scan.Detected)
    }

    @Test fun leavingCancelsPendingCallbacks() {
        val stopped = waiting.interrupt()
        assertSame(Scan.Idle, stopped)
        assertSame(stopped, stopped.detect(attempt, listOf("NfcA")))
        assertSame(stopped, stopped.finish(attempt, Scan.Timeout(lift)))
    }

    @Test fun newServiceNeverReceivesPreviousResult() {
        val parking = startScan(Service.PARKING, NfcStatus.ON) as Scan.Waiting
        assertSame(parking, parking.detect(attempt, listOf("NfcA")))
        val hit = parking.detect(parking.attempt, listOf("NfcB")) as Scan.Detected
        assertEquals(Service.PARKING, hit.service)
    }
}
