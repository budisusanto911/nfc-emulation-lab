package id.accesslib

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DeviceOptions(device: Capabilities) {
    val context = LocalContext.current
    var show by remember { mutableStateOf(false) }
    var browsing by remember { mutableStateOf(false) }
    FilledTonalButton({ show = true }, Modifier.fillMaxWidth()) { Text("Pilihan akses di HP ini") }
    if (browsing) {
        AppPicker({ browsing = false }, browse = true) { target ->
            browsing = false
            openApp(context, target)
        }
    } else if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text("Akses di ${Build.BRAND} ${Build.MODEL}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(device.nfc.title, style = MaterialTheme.typography.titleMedium)
                    if (device.nfc != NfcStatus.UNAVAILABLE) {
                        Text(walletHint(Build.BRAND, Build.MANUFACTURER))
                        Text("Menu berbeda tiap model dan wilayah. Konfirmasikan izin penggunaan dengan pengelola.")
                        OutlinedButton({ openDeviceSettings(context, Settings.ACTION_NFC_SETTINGS) }) {
                            Text("Periksa menu NFC")
                        }
                    }
                    Text("Tanpa NFC", style = MaterialTheme.typography.titleMedium)
                    Text("Tanyakan apakah pembaca lift dan parkir mendukung ${device.alternatives}. Aktivasi dan penggunaan dilakukan di aplikasi resmi.")
                    if (device.supportsBle) {
                        OutlinedButton({ openDeviceSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }) {
                            Text("Pengaturan Bluetooth")
                        }
                    }
                    Text("Jika hanya kartu fisik yang diterima, tanyakan tag resmi untuk casing HP.")
                    Text("Membuka aplikasi tidak mengaktifkan akses. Untuk menyimpan pintasan, pilih jalur di Lift atau Parkir.")
                }
            },
            confirmButton = { TextButton({ browsing = true }) { Text("Cari aplikasi di HP") } },
            dismissButton = { TextButton({ show = false }) { Text("Tutup") } }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AccessControls(service: Service, plan: AccessPlan, device: Capabilities, change: (AccessPlan) -> Unit) {
    var edit by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    FilledTonalButton({ edit = true }, contentPadding = PaddingValues(8.dp)) {
        Text(if (plan.route == AccessRoute.UNKNOWN) "Pilih jalur" else "Kelola jalur")
    }
    if (picking) {
        AppPicker({ picking = false }) { target ->
            change(plan.link(target))
            picking = false
        }
    } else if (edit) {
        AlertDialog(
            onDismissRequest = { edit = false },
            title = { Text("Akses digital · ${service.label}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Jalur yang dikonfirmasi dan pintasan tersimpan di HP. Mengganti jalur menghapus pintasan dan catatan uji layanan ini.")
                    AccessRoute.values().filter { route ->
                        route != AccessRoute.BLE || device.supportsBle || plan.route == route
                    }.forEach { route ->
                        FilterChip(plan.route == route, { change(plan.choose(route)) }, { Text(route.label) })
                    }
                    Text(plan.route.instruction)
                    if (plan.route != AccessRoute.UNKNOWN) {
                        Text("Tandai hanya yang sudah terjadi. Membatalkan satu langkah menghapus langkah setelahnya.",
                            Modifier.padding(vertical = 10.dp), style = MaterialTheme.typography.bodySmall)
                        Milestone.values().forEach { step ->
                            if (plan.digital || step == Milestone.CONFIRMED) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Checkbox(step.ordinal < plan.completed, { change(plan.toggle(step)) },
                                        modifier = Modifier.testTag(step.name), enabled = step.ordinal <= plan.completed)
                                    Text(step.title)
                                }
                            }
                        }
                    }
                    if (plan.confirmed && plan.digital) {
                        Text("Pintasan opsional. Cocokkan nama paket dengan pengelola. Mengganti aplikasi mengulang catatan uji.")
                        plan.companionPackage?.let { target ->
                            Text(target)
                            TextButton({ change(plan.link(null)) }) { Text("Lepas pintasan") }
                        }
                        OutlinedButton({ picking = true }) { Text("Pilih aplikasi di HP") }
                    }
                }
            },
            confirmButton = { TextButton({ edit = false }) { Text("Selesai") } }
        )
    }
}

private data class Candidate(val label: String, val packageName: String)

@Composable
private fun AppPicker(close: () -> Unit, browse: Boolean = false, choose: (String) -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val apps by produceState<List<Candidate>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val activities = try {
                pm.queryIntentActivities(launcher, 0)
            } catch (_: SecurityException) {
                emptyList()
            }
            activities
                .filter { it.activityInfo.exported && it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .map { Candidate(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
                .sortedBy { it.label.lowercase() }
        }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(if (browse) "Buka tanpa menyimpan" else "Pilih pintasan") },
        text = {
            val available = apps
            val filter = query.trim()
            val matches = available?.filter {
                it.label.contains(filter, ignoreCase = true) || it.packageName.contains(filter, ignoreCase = true)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cocokkan nama paket dengan penerbit. Daftar dari HP bisa tidak lengkap.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Nama atau paket aplikasi") })
                when {
                    matches == null -> CircularProgressIndicator()
                    matches.isEmpty() -> Text("Tidak ditemukan. Periksa menu bawaan atau buka aplikasi langsung dari HP.")
                    else -> LazyColumn(Modifier.heightIn(max = 350.dp)) {
                        items(matches, key = { it.packageName }) { app ->
                            TextButton({ choose(app.packageName) }, Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(app.label)
                                    Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(close) { Text("Batal") } }
    )
}

internal fun openApp(context: Context, target: String) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(target)
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(target)
        context.startActivity(intent)
        return
    } catch (_: ActivityNotFoundException) {
        // App was removed after selection.
    } catch (_: SecurityException) {
        // A work profile or device policy may block launching it.
    }
    Toast.makeText(context, "Tidak bisa membuka aplikasi. Pilih ulang pintasan.", Toast.LENGTH_LONG).show()
}

@Composable
fun ClearSession(reset: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    OutlinedButton({ confirm = true }, Modifier.fillMaxWidth()) { Text("Hapus sesi") }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Hapus sesi ini?") },
        text = { Text("Hasil pindai, catatan uji, jalur tersimpan dan pintasan kedua layanan akan dihapus. Akses dari penerbit tetap berlaku.") },
        confirmButton = { TextButton({ confirm = false; reset() }) { Text("Hapus") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Batal") } }
    )
}
