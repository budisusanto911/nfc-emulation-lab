package id.accesslib

import org.junit.Assert.*
import org.junit.Test

class AccessPlanTest {
    private val provisional = AccessPlan().choose(AccessRoute.WALLET)
    private val confirmed = provisional.toggle(Milestone.CONFIRMED)
    private val linked = confirmed.link("example.wallet")
    private val done = linked.toggle(Milestone.ACTIVATED).toggle(Milestone.TESTED).toggle(Milestone.RECOVERY)

    @Test fun testSelectionIsNeverConfirmation() {
        assertFalse(provisional.confirmed)
        assertEquals(provisional, provisional.link("example.wallet"))
        assertEquals(provisional, provisional.toggle(Milestone.TESTED))
        assertEquals(AccessPlan(), AccessPlan().toggle(Milestone.CONFIRMED))
    }

    @Test fun unsupportedCannotActivate() {
        val plan = AccessPlan(AccessRoute.UNSUPPORTED).toggle(Milestone.CONFIRMED)
        assertEquals(plan, plan.toggle(Milestone.ACTIVATED))
        assertEquals(plan, plan.link("example.wallet"))
    }

    @Test fun changingRouteResetsAllEvidence() {
        assertEquals(4, done.completed)
        assertEquals(AccessPlan(AccessRoute.APP), done.choose(AccessRoute.APP))
        assertEquals(AccessPlan(), done.choose(AccessRoute.UNKNOWN))
        assertEquals(provisional, done.toggle(Milestone.CONFIRMED))
    }

    @Test fun replacingAppRequiresNewTests() {
        assertEquals(confirmed, done.link(null))
        assertEquals(1, done.link("example.other").completed)
        assertEquals(linked, done.toggle(Milestone.ACTIVATED))
    }

    @Test fun scansAndOtherServicesCannotChangeProgress() {
        val report = SessionReport().withPlan(Service.LIFT, done)
            .record(Scan.Timeout(Service.LIFT))
            .record(Scan.Detected(Service.PARKING, listOf("MifareClassic")))
        assertEquals(done, report.plan(Service.LIFT))
        assertEquals(AccessPlan(), report.plan(Service.PARKING))
    }

    @Test fun restoreDoesNotClaimActivationOrSuccessfulTap() {
        assertEquals(linked, restorePlan("WALLET", "example.wallet"))
        assertEquals(confirmed, restorePlan("WALLET", " "))
    }

    @Test fun invalidOrPhysicalRoutesNeverLaunchApps() {
        assertEquals(AccessPlan(), restorePlan("obsolete", "example.wallet"))
        assertEquals(AccessPlan(), restorePlan(null, "example.wallet"))
        assertEquals(AccessPlan(AccessRoute.UNSUPPORTED, 1), restorePlan("UNSUPPORTED", "example.wallet"))
    }

    @Test fun qrAndBleCanLaunchOnlyAfterConfirmationAndRestoreOnlyThatStep() {
        for (route in listOf(AccessRoute.QR, AccessRoute.BLE)) {
            val plan = AccessPlan(route)
            assertEquals(plan, plan.link("example.app"))
            val saved = plan.toggle(Milestone.CONFIRMED).link("example.app")
            assertEquals("example.app", saved.companionPackage)
            assertEquals(saved, restorePlan(route.name, saved.companionPackage))
            assertEquals(1, saved.completed)
            assertEquals(AccessPlan(), saved.choose(AccessRoute.UNKNOWN))
        }
    }
}
