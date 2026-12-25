package id.accesslib

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.NfcManager
import android.os.Handler
import android.os.Looper

class AndroidReader(private val activity: Activity) : ReaderPort {
    private val timer = Handler(Looper.getMainLooper())
    private var active: NfcAdapter? = null
    private val adapter get() = activity.getSystemService(NfcManager::class.java)?.defaultAdapter
    val enabled get() = adapter?.isEnabled

    override fun enable(onDetected: (List<String>) -> Unit) {
        val reader = checkNotNull(adapter)
        val flags = NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or
            NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK
        active = reader
        reader.enableReaderMode(activity, { tag ->
            val names = tag.techList.toList()
            activity.runOnUiThread { onDetected(names) }
        }, flags, null)
    }

    override fun disable() {
        val reader = active
        active = null
        reader?.disableReaderMode(activity)
    }

    override fun scheduleTimeout(delayMs: Long, onTimeout: () -> Unit) {
        timer.postDelayed({ onTimeout() }, delayMs)
    }

    override fun cancelTimeout() = timer.removeCallbacksAndMessages(null)
}
