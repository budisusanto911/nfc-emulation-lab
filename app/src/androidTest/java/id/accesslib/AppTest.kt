package id.accesslib

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class AppTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun walletOpensParkingScanner() {
        ui.onNodeWithText("Dompet akses").assertIsDisplayed()
        ui.onAllNodesWithText("Cek kartu")[1].performScrollTo().performClick()
        ui.onNodeWithText("PEMINDAI KARTU").assertIsDisplayed()
        if (ui.onAllNodesWithText("NFC aktif").fetchSemanticsNodes().isNotEmpty()) {
            ui.onNodeWithText("Pindai kartu Parkir").assertExists()
        }
        ui.onNodeWithText("Akses HP").performScrollTo().performClick()
        ui.onNodeWithText("Dompet akses").assertIsDisplayed()
    }

    @Test fun preferencesRetainOnlyConfirmedChoices() {
        val prefs = ui.activity.getSharedPreferences("wallet-test", android.content.Context.MODE_PRIVATE)
        val wallet = WalletPreferences(prefs)
        wallet.clear()
        try {
            val plan = AccessPlan(AccessRoute.WALLET)
            wallet.save(Service.LIFT, plan)
            wallet.save(Service.PARKING, plan.toggle(Milestone.CONFIRMED)
                .link("example.wallet").toggle(Milestone.ACTIVATED))
            val restored = WalletPreferences(prefs).restore()
            org.junit.Assert.assertEquals(AccessPlan(), restored.plan(Service.LIFT))
            org.junit.Assert.assertEquals(AccessPlan(AccessRoute.WALLET, 1, "example.wallet"),
                restored.plan(Service.PARKING))
            wallet.save(Service.PARKING, AccessPlan())
            org.junit.Assert.assertTrue(prefs.all.isEmpty())
        } finally {
            wallet.clear()
        }
    }

    @Test fun accessTabStopsScanning() {
        ui.onNodeWithText("Akses HP").assertIsDisplayed()
        ui.onNodeWithText("Pindai kartu fisik").performClick()
        if (ui.onAllNodesWithText("NFC aktif").fetchSemanticsNodes().isNotEmpty()) {
            ui.onAllNodesWithText("Lift")[0].performScrollTo().performClick()
            ui.onNodeWithText("Batal").assertExists()
        }
        ui.onNodeWithText("Akses HP").performScrollTo().performClick()
        ui.onNodeWithText("Batal").assertDoesNotExist()
        ui.onNodeWithText("Pindai kartu fisik").performClick()
        ui.onNodeWithText("Batal").assertDoesNotExist()
    }

    @Test fun shortcutRequiresConfirmationAndCanBeCancelled() {
        ui.onAllNodesWithText("Pilih jalur")[1].performScrollTo().performClick()
        ui.onNodeWithText("Aplikasi resmi").performScrollTo().performClick()
        ui.onNodeWithText("Pilih aplikasi di HP").assertDoesNotExist()
        ui.onNodeWithTag(Milestone.CONFIRMED.name).performScrollTo().performClick()
        ui.onNodeWithText("Pilih aplikasi di HP").performScrollTo().performClick()
        ui.onNodeWithText("Pilih pintasan").assertIsDisplayed()
        ui.onNodeWithText("Batal").performClick()
        ui.onNodeWithText("Selesai").performClick()
        ui.onNodeWithText("Buka aplikasi", substring = true).assertDoesNotExist()
        ui.onNodeWithText("Hapus sesi").performScrollTo().performClick()
        ui.onNodeWithText("Hapus").performClick()
    }

    @Test fun draftCanBeDismissedWithoutCopying() {
        ui.onNodeWithText("Lihat pesan untuk pengelola").performScrollTo().performClick()
        ui.onNodeWithText("Draf pesan").assertIsDisplayed()
        ui.onNodeWithText("Tutup").performClick()
        ui.onNodeWithText("Draf pesan").assertDoesNotExist()
    }

    @Test fun provisionalRouteSurvivesRecreationAndCanBeCleared() {
        ui.onAllNodesWithText("Pilih jalur")[0].performScrollTo().performClick()
        ui.onNodeWithText("Dompet digital").performScrollTo().performClick()
        ui.onNodeWithText("Selesai").performClick()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Pilihan sementara").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Menunggu pengelola").assertExists()
        ui.onNodeWithText("Hapus sesi").performScrollTo().performClick()
        ui.onNodeWithText("Hapus").performClick()
        ui.onAllNodesWithText("Menunggu pengelola").assertCountEquals(2)
    }
}
