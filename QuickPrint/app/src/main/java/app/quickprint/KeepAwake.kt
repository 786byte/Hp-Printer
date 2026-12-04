package app.quickprint

import android.content.Context
import android.net.wifi.WifiManager
import android.os.PowerManager

/**
 * Keeps Wi-Fi at full power and the CPU running while a job prints or a page scans.
 * Without this, Android puts Wi-Fi to sleep when the screen goes off and the printer seems to "disconnect".
 * Reference-counted, so the queue and a single print can overlap safely.
 */
object KeepAwake {
    private var count = 0
    private var wifi: WifiManager.WifiLock? = null
    private var wake: PowerManager.WakeLock? = null

    @Synchronized
    fun acquire(ctx: Context) {
        if (count++ > 0) return
        try {
            val wm = ctx.applicationContext.getSystemService(WifiManager::class.java)
            @Suppress("DEPRECATION")
            val mode = if (android.os.Build.VERSION.SDK_INT >= 29) WifiManager.WIFI_MODE_FULL_LOW_LATENCY else WifiManager.WIFI_MODE_FULL_HIGH_PERF
            wifi = wm?.createWifiLock(mode, "QuickPrint:print")?.apply { setReferenceCounted(false); acquire() }
            val pm = ctx.applicationContext.getSystemService(PowerManager::class.java)
            wake = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "QuickPrint:print")?.apply {
                setReferenceCounted(false)
                acquire(45 * 60 * 1000L)   // safety cap: never hold it longer than 45 minutes
            }
        } catch (e: Exception) {
        }
    }

    @Synchronized
    fun release() {
        if (count == 0 || --count > 0) return
        try { wifi?.let { if (it.isHeld) it.release() } } catch (e: Exception) { }
        try { wake?.let { if (it.isHeld) it.release() } } catch (e: Exception) { }
        wifi = null
        wake = null
    }

    /** Runs [block] with Wi-Fi and the CPU kept awake. */
    inline fun <R> during(ctx: Context, block: () -> R): R {
        acquire(ctx)
        try { return block() } finally { release() }
    }
}
