package id.accesslib

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp


@Composable
fun OperatorQuestion(device: Capabilities) {
    val clipboard = LocalClipboardManager.current
    var show by remember { mutableStateOf(false) }
    val message = "Halo, apakah lift dan parkir masing-masing mendukung akses HP Android melalui " +
        (if (device.nfc == NfcStatus.UNAVAILABLE) "" else "dompet NFC, ") +
        "${device.alternatives} di aplikasi resmi? Mohon info merek dan model pembaca, nama aplikasi, " +
        "cara aktivasi, uji akses dan pencabutan jika HP hilang. Jika hanya kartu fisik, " +
        "apakah tersedia tag kecil resmi untuk casing HP? Terima kasih."
    Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) {
        Text("Lihat pesan untuk pengelola")
    }
    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text("Draf pesan") },
            text = { Text(message, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(message))
                    show = false
                }) { Text("Salin pesan") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Tutup") } }
        )
    }
}
