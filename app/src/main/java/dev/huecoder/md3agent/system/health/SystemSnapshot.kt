package dev.huecoder.md3agent.system.health

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.StatFs

data class SystemSnapshot(
    val level: Int?,
    val temperatureC: Double?,
    val charging: Boolean?,
    val currentMicroA: Int?,
    val ramAvailable: Long?,
    val ramTotal: Long?,
    val storageAvailable: Long?,
    val storageTotal: Long?,
    val saver: Boolean?,
    val thermalStatus: Int?,
) {
    companion object {
        fun read(context: Context): SystemSnapshot {
            val battery = context.getSystemService(BatteryManager::class.java)
            val power = context.getSystemService(PowerManager::class.java)
            val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val rawLevel = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val temp = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            val mem = context.getSystemService(ActivityManager::class.java)?.let { manager ->
                ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
            }
            val storage = runCatching { StatFs(context.filesDir.absolutePath) }.getOrNull()
            return SystemSnapshot(
                level = if (rawLevel >= 0 && scale > 0) (rawLevel.toDouble() * 100 / scale).toInt().coerceIn(0, 100) else null,
                temperatureC = temp?.takeUnless { it == Int.MIN_VALUE }?.div(10.0),
                charging = battery?.isCharging,
                currentMicroA = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)?.takeUnless { it == Int.MIN_VALUE },
                ramAvailable = mem?.availMem,
                ramTotal = mem?.totalMem,
                storageAvailable = storage?.availableBytes,
                storageTotal = storage?.totalBytes,
                saver = power?.isPowerSaveMode,
                thermalStatus = power?.currentThermalStatus,
            )
        }
    }
}
