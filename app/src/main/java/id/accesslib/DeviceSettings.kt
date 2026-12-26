package id.accesslib

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

// Try each screen directly. Package visibility restrictions can hide valid settings activities.
internal fun openDeviceSettings(context: Context, action: String) {
    val opened = trySettings(action) { context.startActivity(Intent(it)) }
    if (!opened) Toast.makeText(context, "Buka pengaturan koneksi HP secara manual.", Toast.LENGTH_LONG).show()
}

internal fun trySettings(action: String, launch: (String) -> Unit): Boolean {
    for (screen in listOf(action, Settings.ACTION_WIRELESS_SETTINGS, Settings.ACTION_SETTINGS)) {
        try {
            launch(screen)
            return true
        } catch (_: ActivityNotFoundException) {
            // The manufacturer may only provide a general settings screen.
        } catch (_: SecurityException) {
            // A device policy may hide this screen.
        }
    }
    return false
}
