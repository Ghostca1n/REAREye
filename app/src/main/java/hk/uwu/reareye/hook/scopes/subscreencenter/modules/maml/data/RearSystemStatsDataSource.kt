package hk.uwu.reareye.hook.scopes.subscreencenter.modules.maml.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

/**
 * Read-only live system statistics for rear-display MAML themes.
 *
 * The source owns no listeners or long-lived resources. MAML controls refresh through
 * the normal binder lifecycle/tick path, so a hidden card does not keep polling.
 */
class RearSystemStatsDataSource(context: Context) : MamlDataSource {
    private val app = context.applicationContext ?: context

    override fun query(
        request: MamlDataRequest,
        result: (MamlDataResult) -> Unit
    ): MamlDataHandle {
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

    companion object {
        const val TAG = "RearSystemStatsBinder"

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
