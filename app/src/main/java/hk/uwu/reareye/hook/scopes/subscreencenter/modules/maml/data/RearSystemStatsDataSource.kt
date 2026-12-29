package hk.uwu.reareye.hook.scopes.subscreencenter.modules.maml.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper

/**
 * Read-only live system statistics for rear-display MAML themes.
 *
 * The source polls only while its MAML binder is active. It invalidates every five
 * seconds so the normal binder session refreshes the values without a theme-side timer.
 */
class RearSystemStatsDataSource(context: Context) : MamlDataSource {
    private val app = context.applicationContext ?: context
    private val main = Handler(Looper.getMainLooper())
    private val subscriptions = linkedSetOf<() -> Unit>()
    private var paused = false
    private var closed = false

    private val refresh = object : Runnable {
        override fun run() {
            if (closed || paused || subscriptions.isEmpty()) return
            subscriptions.toList().forEach { callback ->
                runCatching { callback() }
            }
            main.postDelayed(this, REFRESH_INTERVAL_MS)
        }
    }

    override fun query(
        request: MamlDataRequest,
        result: (MamlDataResult) -> Unit
    ): MamlDataHandle {
        if (closed || paused) return MamlDataHandle.NONE
        val battery = batteryPercent()
        val memory = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        memory?.getMemoryInfo(memoryInfo)

        val total = memoryInfo.totalMem.coerceAtLeast(0L)
        val available = memoryInfo.availMem.coerceIn(0L, total)
        val used = (total - available).coerceAtLeast(0L)
        val ramPercent = if (total > 0L) used.toDouble() * 100.0 / total else 0.0

        result(
            MamlDataResult.Success(
                MamlDataSnapshot(
                    mapOf(
                        "batteryPercent" to battery.toDouble(),
                        "ramUsedBytes" to used.toDouble(),
                        "ramTotalBytes" to total.toDouble(),
                        "ramPercent" to ramPercent,
                    ),
                    1
                )
            )
        )
        return MamlDataHandle.NONE
    }

    override fun subscribeInvalidations(invalidate: () -> Unit): MamlDataHandle {
        checkMain()
        if (closed) return MamlDataHandle.NONE
        subscriptions += invalidate
        scheduleRefresh()
        return MamlDataHandle {
            checkMain()
            subscriptions -= invalidate
            if (subscriptions.isEmpty()) main.removeCallbacks(refresh)
        }
    }

    override fun onPause() {
        checkMain()
        paused = true
        main.removeCallbacks(refresh)
    }

    override fun onResume() {
        checkMain()
        if (closed) return
        paused = false
        scheduleRefresh()
    }

    override fun close() {
        checkMain()
        if (closed) return
        closed = true
        main.removeCallbacks(refresh)
        subscriptions.clear()
    }

    private fun scheduleRefresh() {
        if (!closed && !paused && subscriptions.isNotEmpty()) {
            main.removeCallbacks(refresh)
            main.postDelayed(refresh, REFRESH_INTERVAL_MS)
        }
    }

    private fun batteryPercent(): Int {
        val manager = app.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val property = runCatching {
            manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        }.getOrDefault(-1)
        if (property in 0..100) return property

        val sticky = runCatching {
            app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = sticky?.getIntExtra("level", -1) ?: -1
        val scale = sticky?.getIntExtra("scale", -1) ?: -1
        return if (level >= 0 && scale > 0) {
            (level.toDouble() * 100.0 / scale).toInt().coerceIn(0, 100)
        } else 0
    }

    private fun checkMain() = check(Looper.myLooper() == Looper.getMainLooper())

    companion object {
        const val TAG = "RearSystemStatsBinder"
        private const val REFRESH_INTERVAL_MS = 5_000L

        val schema = MamlDataSchema(
            listOf(
                MamlDataField("batteryPercent", MamlDataType.NUMBER),
                MamlDataField("ramUsedBytes", MamlDataType.NUMBER),
                MamlDataField("ramTotalBytes", MamlDataType.NUMBER),
                MamlDataField("ramPercent", MamlDataType.NUMBER),
            )
        )

        fun definition() = MamlDataSourceDefinition(
            TAG,
            schema,
            emptyList(),
            MamlDataSourceFactory { RearSystemStatsDataSource(it) }
        )
    }
}
