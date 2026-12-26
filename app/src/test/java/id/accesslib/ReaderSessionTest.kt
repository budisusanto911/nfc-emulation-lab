package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class ReaderSessionTest {
    private class FakeReader : ReaderPort {
        var enabled = 0
        var disabled = 0
        var failStart = false
        var failStop = false
        lateinit var detect: (List<String>) -> Unit
        var timeout: (() -> Unit)? = null

        override fun enable(onDetected: (List<String>) -> Unit) {
            enabled++
            detect = onDetected
            if (failStart) throw SecurityException()
        }

        override fun disable() {
            disabled++
            if (failStop) throw UnsupportedOperationException()
        }

        override fun scheduleTimeout(delayMs: Long, onTimeout: () -> Unit) {
            assertEquals(20_000L, delayMs)
            timeout = onTimeout
        }

        override fun cancelTimeout() { timeout = null }
    }

    private val reader = FakeReader()
    private val events = mutableListOf<Scan>()
    private val session = ReaderSession(reader) { events.add(it) }

    private fun start() {
        session.resume()
        session.begin(Service.LIFT, NfcStatus.ON)
    }

    @Test fun onlyStartsOnceInForeground() {
        session.begin(Service.LIFT, NfcStatus.ON)
        session.resume()
        session.begin(Service.LIFT, NfcStatus.OFF)
        assertEquals(0, reader.enabled)
        start()
        session.begin(Service.PARKING, NfcStatus.ON)
        assertEquals(1, reader.enabled)
        session.pause()
        session.pause()
        assertEquals(1, reader.disabled)
        assertNull(reader.timeout)
    }

    @Test fun oldCallbacksCannotFinishNewSession() {
        start()
        val expired = reader.timeout!!
        val lateTag = reader.detect
        session.pause()
        session.resume()
        session.begin(Service.PARKING, NfcStatus.ON)
        expired()
        lateTag(listOf("NfcB"))
        assertTrue(events.last() is Scan.Waiting)
        reader.detect(listOf("NfcA"))
        val result = events.last() as Scan.Detected
        assertEquals(Service.PARKING, result.service)
        assertEquals(listOf("NfcA"), result.technologies)
        assertNull(reader.timeout)
        assertEquals(2, reader.disabled)
    }

    @Test fun losingAccessStopsReaderAndAllowsRetry() {
        start()
        session.nfcChanged(NfcStatus.INACCESSIBLE)
        assertSame(Scan.Idle, events.last())
        assertNull(reader.timeout)
        session.begin(Service.LIFT, NfcStatus.INACCESSIBLE)
        assertEquals(1, reader.enabled)
        session.begin(Service.LIFT, NfcStatus.ON)
        assertEquals(2, reader.enabled)
    }

    @Test fun turningNfcOffCancelsEvenIfDriverCannotStop() {
        start()
        reader.failStop = true
        session.nfcChanged(NfcStatus.OFF)
        reader.detect(listOf("NfcA"))
        assertSame(Scan.Idle, events.last())
        assertNull(reader.timeout)
        assertEquals(1, reader.disabled)
    }

    @Test fun driverDenialCanBeRetried() {
        reader.failStart = true
        start()
        assertTrue(events.last() is Scan.Failed)
        assertNull(reader.timeout)
        reader.failStart = false
        start()
        reader.detect(listOf("IsoDep"))
        assertTrue(events.last() is Scan.Detected)
    }

    @Test fun timeoutStopsReaderAndRejectsLateResult() {
        start()
        reader.timeout!!.invoke()
        reader.detect(listOf("NfcA"))
        assertTrue(events.last() is Scan.Timeout)
        assertNull(reader.timeout)
        assertEquals(1, reader.disabled)
    }

    @Test fun explicitCancellationIgnoresQueuedCallbacks() {
        start()
        session.cancel()
        reader.detect(listOf("NfcB"))
        assertSame(Scan.Idle, events.last())
        assertEquals(1, reader.disabled)
        assertNull(reader.timeout)
    }
}
