package id.accesslib

const val SCAN_SECONDS = 20

interface ReaderPort {
    fun enable(onDetected: (List<String>) -> Unit)
    fun disable()
    fun scheduleTimeout(delayMs: Long, onTimeout: () -> Unit)
    fun cancelTimeout()
}

// Called on the main thread, including all callbacks from ReaderPort.
class ReaderSession(private val port: ReaderPort, private val publish: (Scan) -> Unit) {
    private var current: Scan = Scan.Idle
    private var resumed = false

    fun resume() { resumed = true }

    fun pause() {
        resumed = false
        transition(current.interrupt())
    }

    fun nfcChanged(status: NfcStatus) {
        if (status != NfcStatus.ON) cancel()
    }

    fun cancel() = transition(Scan.Idle)

    fun begin(service: Service, status: NfcStatus) {
        if (!resumed || current is Scan.Waiting) return
        val pending = startScan(service, status) as? Scan.Waiting ?: return
        val attempt = pending.attempt
        transition(pending)
        port.scheduleTimeout(SCAN_SECONDS * 1000L) {
            transition(current.finish(attempt, Scan.Timeout(service)))
        }
        val started = tryReader {
            port.enable { names -> transition(current.detect(attempt, names)) }
        }
        if (!started) transition(current.finish(attempt, Scan.Failed(service)))
    }

    private fun transition(next: Scan) {
        if (current === next) return
        val stop = current is Scan.Waiting
        // Invalidate the old attempt before the driver can dispatch a final callback.
        current = next
        if (stop) {
            port.cancelTimeout()
            tryReader { port.disable() }
        }
        publish(next)
    }

    private fun tryReader(action: () -> Unit): Boolean {
        try {
            action()
            return true
        } catch (_: IllegalStateException) {
            return false
        } catch (_: SecurityException) {
            return false
        } catch (_: UnsupportedOperationException) {
            return false
        }
    }
}
