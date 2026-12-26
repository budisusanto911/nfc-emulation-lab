package id.accesslib

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel

private val Ink = Color(0xFF112E30)
private val Mint = Color(0xFF91F4C6)

class ReportModel(app: Application) : AndroidViewModel(app) {
    private val wallet = WalletPreferences(app.getSharedPreferences("wallet", Context.MODE_PRIVATE))
    var session by mutableStateOf(wallet.restore())
        private set

    fun record(scan: Scan) { session = session.record(scan) }
    fun setPlan(service: Service, plan: AccessPlan) {
        wallet.save(service, plan)
        session = session.withPlan(service, plan)
    }
    fun clear() { wallet.clear(); session = SessionReport() }
}

class MainActivity : ComponentActivity() {
    private val model by viewModels<ReportModel>()
    private var report by mutableStateOf<Capabilities?>(null)
    private var scan by mutableStateOf<Scan>(Scan.Idle)
    private val reader = AndroidReader(this)
    private val session = ReaderSession(reader) { next ->
        scan = next
        model.record(next)
    }
    private val changes = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }
    private var observingNfc = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(17, 46, 48)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Ink, onSurface = Ink)) {
                report?.let { Inspector(it, model, ::refresh, scan, ::begin, ::cancel) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        session.resume()
        observingNfc = tryNfc(false) {
            registerReceiver(changes, IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED))
            true
        }
        refresh()
    }

    override fun onPause() {
        if (observingNfc) unregisterReceiver(changes)
        session.pause()
        super.onPause()
    }

    private fun refresh() {
        val device = Capabilities(
            nfcStatus(packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)) { reader.enabled },
            packageManager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION),
            packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        )
        report = device
        session.nfcChanged(device.nfc)
    }

    private fun cancel() = session.cancel()

    private fun begin(service: Service) {
        refresh()
        session.begin(service, report?.nfc ?: return)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
private fun Inspector(report: Capabilities, model: ReportModel, refresh: () -> Unit, scan: Scan,
                      begin: (Service) -> Unit, cancel: () -> Unit) {
    val context = LocalContext.current
    val openSettings = { openDeviceSettings(context, Settings.ACTION_NFC_SETTINGS) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    fun showAccess() {
        cancel()
        scanning = false
    }
    BackHandler(enabled = scanning) { showAccess() }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF2F6F5))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(key(scanning) { rememberScrollState() }).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_access), null,
                Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)))
            Text("AccessLib", Modifier.padding(start = 10.dp), color = Ink,
                fontWeight = FontWeight.Bold, fontSize = 21.sp)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(!scanning, { showAccess() }, { Text("Akses HP") })
            FilterChip(scanning, { scanning = true }, { Text("Pindai kartu fisik") })
        }
        if (scanning) Surface(shape = RoundedCornerShape(24.dp), color = Ink, contentColor = Color.White) {
            Column(Modifier.fillMaxWidth().padding(24.dp)) {
                Text("PEMINDAI KARTU", color = Mint, fontSize = 12.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(20.dp))
                Text(report.nfc.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(report.nfc.hint, Modifier.padding(top = 6.dp), color = Color(0xFFD4E5DE))
                if (report.nfc == NfcStatus.ON) {
                    Scanner(scan, begin, cancel, ::showAccess)
                }
                if (report.nfc == NfcStatus.OFF || report.nfc == NfcStatus.INACCESSIBLE) {
                    Button(openSettings, Modifier.padding(top = 20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
                        Text("Buka pengaturan NFC")
                    }
                }
                if (report.nfc == NfcStatus.INACCESSIBLE) {
                    TextButton(refresh) { Text("Cek ulang NFC", color = Mint) }
                }
                if (report.nfc == NfcStatus.UNAVAILABLE || report.nfc == NfcStatus.INACCESSIBLE) {
                    TextButton(::showAccess) { Text("Lihat akses HP", color = Mint) }
                }
            }
        }
        if (!scanning) {
            Text("Dompet akses", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("${report.nfc.title} · ${report.summary}")
            if (report.nfc == NfcStatus.OFF || report.nfc == NfcStatus.INACCESSIBLE) {
                OutlinedButton(openSettings) { Text("Buka pengaturan NFC") }
            }
            DeviceOptions(report)
            Service.values().forEach { service ->
                WalletCard(service, model, report) {
                    scanning = true
                    if (report.nfc == NfcStatus.ON) begin(service)
                }
            }
            OperatorQuestion(report)
        } else if (scan !is Scan.Waiting) Comparison(model)
        if (scan !is Scan.Waiting) ClearSession { cancel(); model.clear() }
        if (report.nfc == NfcStatus.ON && scan !is Scan.Waiting) {
            OutlinedButton(openSettings, Modifier.fillMaxWidth()) { Text("Buka pengaturan NFC") }
        }
        Text("Detail perangkat", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Detail("Merek", Build.BRAND)
                Divider()
                Detail("Model", Build.MODEL)
                Divider()
                Detail("Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")")
                Divider()
                Detail("Emulasi kartu (HCE)", if (report.supportsHce) "Didukung" else "Tidak didukung")
                Divider()
                Detail("Bluetooth LE", if (report.supportsBle) "Didukung" else "Tidak terdeteksi")
            }
        }
        Text("HCE Android mendukung ISO-DEP, tetapi tidak bisa meniru MIFARE Classic. Tetap bawa kartu fisik sampai akses HP berhasil diuji.",
            color = Color(0xFF45605E), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), color = Color(0xFF45605E))
        Text(value, Modifier.weight(1f), fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun Scanner(scan: Scan, begin: (Service) -> Unit, cancel: () -> Unit, showAccess: () -> Unit) {
    val colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)
    Spacer(Modifier.height(18.dp))
    if (scan == Scan.Idle) {
        Text("Pilih kartu untuk dipindai", fontWeight = FontWeight.SemiBold)
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Service.values().forEach { service ->
                Button({ begin(service) }, Modifier.weight(1f), colors = colors) { Text(service.label) }
            }
        }
        Text("Pemindaian hanya mengenali jenis kartu. Untuk memakai HP di mesin pembaca, pilih Akses HP.",
            style = MaterialTheme.typography.bodySmall)
        return
    }
    if (scan is Scan.Waiting) {
        var remaining by remember(scan.attempt) { mutableIntStateOf(SCAN_SECONDS) }
        LaunchedEffect(scan.attempt) {
            while (remaining > 0) {
                kotlinx.coroutines.delay(1000L)
                remaining--
            }
        }
        LinearProgressIndicator(remaining.toFloat() / SCAN_SECONDS, Modifier.fillMaxWidth(), color = Mint)

        Text("Pindai kartu ${scan.attempt.service.label}", Modifier.padding(vertical = 10.dp),
            fontWeight = FontWeight.Bold)
        Text("Tempelkan satu kartu ke belakang HP. Geser perlahan jika perlu. Sisa waktu $remaining detik.")
        Text("Emulasi kartu berhenti sementara saat pemindaian aktif.")
        Button(cancel, Modifier.padding(top = 12.dp), colors = colors) { Text("Batal") }
        return
    }
    val service = when (scan) {
        is Scan.Detected -> {
            Text("Kartu ${scan.service.label} terdeteksi", color = Mint, fontWeight = FontWeight.Bold)
            Text(scan.technologies.joinToString(" · ").ifEmpty { "Jenis teknologi tidak diketahui" },
                Modifier.padding(vertical = 8.dp), style = MaterialTheme.typography.titleLarge)
            Text(scan.advice)
            Button(showAccess, colors = colors) { Text("Lihat akses HP") }
            scan.service
        }
        is Scan.Timeout -> {
            Text("Kartu ${scan.service.label} belum terdeteksi", fontWeight = FontWeight.Bold)
            Text("Coba lepaskan casing dan ubah posisi kartu.")
            scan.service
        }
        is Scan.Failed -> {
            Text("Pemindai gagal dimulai. Periksa NFC dan coba lagi.")
            scan.service
        }
        else -> return
    }
    Button({ begin(service) }, Modifier.padding(top = 12.dp), colors = colors) {
        Text(if (scan is Scan.Detected) "Pindai ulang" else "Coba lagi")
    }
    TextButton(cancel) { Text("Pilih kartu lain", color = Mint) }
}

@Composable
private fun Comparison(model: ReportModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Laporan sesi ini", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Hasil terakhir per layanan. Data hilang saat sesi berakhir.",
            color = Color(0xFF45605E), style = MaterialTheme.typography.bodySmall)
        BoxWithConstraints {
            val stack = maxWidth < 310.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f
            if (stack) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Service.values().forEach { service ->
                        ServiceReport(service, model, Modifier.fillMaxWidth())
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Service.values().forEach { service ->
                        ServiceReport(service, model, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceReport(service: Service, model: ReportModel, modifier: Modifier) {
    val finding = model.session[service]
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(service.label, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(finding.status, color = if (finding.technologies.isEmpty())
                Color(0xFF526360) else Color(0xFF00694C), fontWeight = FontWeight.SemiBold)
            if (finding.technologies.isNotEmpty()) {
                Text(finding.technologies.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
            }
            Text(finding.advice, color = Color(0xFF45605E), style = MaterialTheme.typography.bodySmall)
        }
    }
}
