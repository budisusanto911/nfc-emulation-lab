package id.accesslib

import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Only confirmed route and launcher preferences survive process death.
class WalletPreferences(private val prefs: SharedPreferences) {
    fun restore(): SessionReport = Service.values().fold(SessionReport()) { report, service ->
        val route = prefs.getString(service.name, null)
        val target = prefs.getString("${service.name}.app", null)
        report.withPlan(service, restorePlan(route, target))
    }

    fun save(service: Service, plan: AccessPlan) {
        val saved = plan.takeIf { it.confirmed && it.route != AccessRoute.UNKNOWN }
        prefs.edit().putString(service.name, saved?.route?.name)
            .putString("${service.name}.app", saved?.takeIf { it.digital }?.companionPackage)
            .apply()
    }

    fun clear() = prefs.edit().clear().apply()
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun WalletCard(service: Service, model: ReportModel, device: Capabilities, scan: () -> Unit) {
    val plan = model.session.plan(service)
    val finding = model.session[service]
    val context = LocalContext.current
    val lift = service == Service.LIFT
    val colors = if (lift) listOf(Color(0xFF09443A), Color(0xFF18725B))
        else listOf(Color(0xFF182A50), Color(0xFF345597))
    Surface(shape = RoundedCornerShape(24.dp), contentColor = Color.White) {
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(colors)).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (lift) "01   /   GEDUNG" else "02   /   KENDARAAN",
                style = MaterialTheme.typography.labelMedium)
            Text(service.label, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(plan.status, fontWeight = FontWeight.SemiBold)
            if (plan.digital) {
                Text(plan.route.label, color = Color.White)
                if (plan.route == AccessRoute.BLE && !device.supportsBle) {
                    Text("Bluetooth LE tidak terdeteksi di HP ini.")
                }
            }
            if (finding.technologies.isNotEmpty()) {
                Text(finding.technologies.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                Text(finding.advice, style = MaterialTheme.typography.bodySmall)
            }
            val target = plan.companionPackage
            if (target != null && plan.digital && plan.confirmed) {
                Text(target, style = MaterialTheme.typography.bodySmall)
                Button({ openApp(context, target) }, Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = colors.first())) {
                    Text("Buka aplikasi · ${service.label}")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccessControls(service, plan, device) { model.setPlan(service, it) }
                if (device.nfc == NfcStatus.ON || device.nfc == NfcStatus.OFF) {
                    TextButton(scan, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                        Text("Cek kartu")
                    }
                }
            }
        }
    }
}
