package id.accesslib

import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AppTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun walletOpensParkingScannerOnlyWithAdapter() {
        ui.onNodeWithText("Dompet akses").assertIsDisplayed()
        if (ui.onAllNodesWithText("Cek kartu").fetchSemanticsNodes().isEmpty()) {
            ui.onNode(hasText("NFC tidak tersedia", substring = true) or
                hasText("NFC tidak bisa diakses", substring = true)).assertExists()
            ui.onNodeWithText("Pindai kartu fisik").performClick()
        } else {
            ui.onAllNodesWithText("Cek kartu")[1].performScrollTo().performClick()
        }
        ui.onNodeWithText("PEMINDAI KARTU").assertIsDisplayed()
        if (ui.onAllNodesWithText("NFC aktif").fetchSemanticsNodes().isNotEmpty()) {
            ui.onNodeWithText("Pindai kartu Parkir").assertExists()
        }
        ui.onNodeWithText("Akses HP").performScrollTo().performClick()
        ui.onNodeWithText("Dompet akses").assertIsDisplayed()
    }

    @Test fun settingsFallBackWhenManufacturerHidesScreen() {
        val screens = mutableListOf<String>()
        assertTrue(trySettings(Settings.ACTION_NFC_SETTINGS) { screen ->
            screens += screen
            when (screen) {
                Settings.ACTION_NFC_SETTINGS -> throw ActivityNotFoundException()
                Settings.ACTION_WIRELESS_SETTINGS -> throw SecurityException()
            }
        })
        assertEquals(listOf(Settings.ACTION_NFC_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS), screens)
        assertFalse(trySettings(Settings.ACTION_BLUETOOTH_SETTINGS) { throw SecurityException() })
    }

    @Test fun browseAndFilterAppsWithoutSavingShortcut() {
        ui.onNodeWithText("Pilihan akses di HP ini").performScrollTo().performClick()
        ui.onNodeWithText("Tanpa NFC").assertExists()
        ui.onNodeWithText("Cari aplikasi di HP").performClick()
        ui.onNodeWithText("Buka tanpa menyimpan").assertIsDisplayed()
        ui.onNode(hasSetTextAction()).performTextInput("no.such.accesslib.test.application")
        ui.waitUntil(10_000) {
            ui.onAllNodesWithText("Tidak ditemukan.", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText("Batal").performClick()
        ui.onNodeWithText("Tutup").performClick()
        ui.onAllNodesWithText("Menunggu pengelola").assertCountEquals(2)
        ui.onNodeWithText("Buka aplikasi", substring = true).assertDoesNotExist()
    }

    @Test fun qrNeedsNoScanAndBleVisibilityMatchesDevice() {
        ui.onAllNodesWithText("Pilih jalur")[0].performScrollTo().performClick()
        val hasBle = ui.activity.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        ui.onAllNodes(hasText("Bluetooth LE") and hasClickAction()).assertCountEquals(if (hasBle) 1 else 0)
        ui.onNodeWithText("QR resmi").performScrollTo().performClick()
        ui.onNodeWithText("Pilih aplikasi di HP").assertDoesNotExist()
        ui.onNodeWithTag(Milestone.CONFIRMED.name).performScrollTo().performClick()
        ui.onNodeWithText("Pilih aplikasi di HP").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Selesai").performClick()
        ui.onNodeWithText("QR resmi").assertExists()
        ui.onNodeWithText("Menunggu pengelola").assertExists()
        ui.onNodeWithText("Hapus sesi").performScrollTo().performClick()
        ui.onNodeWithText("Hapus").performClick()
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
