package id.accesslib

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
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
@OptIn(ExperimentalMaterial3Api::class)
fun AccessControls(service: Service, plan: AccessPlan, change: (AccessPlan) -> Unit) {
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
                    AccessRoute.values().forEach { route ->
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
private fun AppPicker(close: () -> Unit, choose: (String) -> Unit) {
    val context = LocalContext.current
    val apps by produceState<List<Candidate>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(launcher, 0)
                .filter { it.activityInfo.exported && it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .map { Candidate(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
                .sortedBy { it.label.lowercase() }
        }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Pilih pintasan") },
        text = {
            val available = apps
            when {
                available == null -> CircularProgressIndicator()
                available.isEmpty() -> Text("Tidak ada aplikasi yang dapat dibuka.")
                else -> LazyColumn(Modifier.heightIn(max = 350.dp)) {
                    items(available, key = { it.packageName }) { app ->
                        TextButton({ choose(app.packageName) }, Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(app.label)
                                Text(app.packageName, style = MaterialTheme.typography.bodySmall)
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
        if (intent != null) {
            context.startActivity(intent)
            return
        }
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
