package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class SessionReportTest {
    private val lift = Service.LIFT
    private val park = Service.PARKING

    private fun verifyPair(hit: Service, missed: Service) {
        val report = SessionReport()
            .record(Scan.Detected(hit, listOf("NfcA", "MifareClassic")))
            .record(Scan.Timeout(missed))
        assertEquals("Terdeteksi", report[hit].status)
        assertEquals(listOf("NfcA", "MifareClassic"), report[hit].technologies)
        assertEquals("Belum terdeteksi", report[missed].status)
        assertTrue(report[missed].technologies.isEmpty())
        for (service in Service.values()) {
            assertEquals("Belum dikonfirmasi", report.route(service).label)
        }
    }

    @Test fun classicWarningIsSpecificToTheScannedService() {
        val report = SessionReport()
            .record(Scan.Detected(lift, listOf("NfcA", "MifareClassic")))
            .record(Scan.Detected(park, listOf("NfcA")))
        assertTrue(report[lift].advice.contains("MIFARE Classic"))
        assertFalse(report[park].advice.contains("MIFARE Classic"))
    }

    @Test fun liftOnly() = verifyPair(lift, park)
    @Test fun parkingOnly() = verifyPair(park, lift)

    @Test fun technologiesCannotProveCompatibilityOrAccess() {
        val report = SessionReport()
            .record(Scan.Detected(lift, listOf("NfcA")))
            .record(Scan.Detected(park, listOf("NfcA", "IsoDep")))
        assertTrue(report[lift].advice.contains("belum pasti"))
        assertTrue(report[park].advice.contains("kredensial resmi"))
        for (service in Service.values()) assertEquals(AccessPlan(), report.plan(service))
    }

    @Test fun retryReplacesOnlyCompletedResult() {
        val first = SessionReport().record(Scan.Detected(park, listOf("NfcA")))
        assertSame(first, first.record(Scan.Waiting(Attempt(park))).record(Scan.Idle))
        val next = first.record(Scan.Detected(lift, listOf("IsoDep"))).record(Scan.Timeout(park))
        assertTrue(next[park].technologies.isEmpty())
        assertEquals(listOf("IsoDep"), next[lift].technologies)
        assertEquals("Belum dipindai", SessionReport()[park].status)
    }
}
