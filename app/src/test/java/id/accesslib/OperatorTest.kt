package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class OperatorTest {
    @Test fun routesAreIndependentOfScans() {
        val initial = SessionReport().record(Scan.Detected(Service.LIFT, listOf("MifareClassic")))
        val report = initial.withRoute(Service.LIFT, AccessRoute.APP)
            .withRoute(Service.PARKING, AccessRoute.UNSUPPORTED)
            .record(Scan.Timeout(Service.PARKING))
        assertEquals(AccessRoute.APP, report.route(Service.LIFT))
        assertEquals(AccessRoute.UNSUPPORTED, report.route(Service.PARKING))
        assertEquals(initial[Service.LIFT], report[Service.LIFT])
    }

    @Test fun walletCanBeClearedAndDoesNotCarryOver() {
        val report = SessionReport().withRoute(Service.PARKING, AccessRoute.WALLET)
        assertEquals(AccessRoute.UNKNOWN, report.route(Service.LIFT))
        assertEquals(AccessRoute.UNKNOWN, report.withRoute(Service.PARKING, AccessRoute.UNKNOWN).route(Service.PARKING))
        assertEquals(AccessRoute.UNKNOWN, SessionReport().route(Service.PARKING))
    }
}
