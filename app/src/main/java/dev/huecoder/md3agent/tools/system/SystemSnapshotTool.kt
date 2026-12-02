package dev.huecoder.md3agent.tools.system

import android.content.Context
import android.os.Build
import dev.huecoder.md3agent.data.settings.ToolPermission
import dev.huecoder.md3agent.data.settings.ToolSettings
import dev.huecoder.md3agent.llm.ToolSpec
import dev.huecoder.md3agent.system.health.SystemSnapshot
import dev.huecoder.md3agent.tools.Tool
import dev.huecoder.md3agent.tools.ToolOutcome
import dev.huecoder.md3agent.tools.objectSchema
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SystemSnapshotTool(private val context: Context) : Tool {
    override val defaultPermission = ToolPermission.ASK
    override val spec = ToolSpec(
        name = NAME,
        description = "Read a live Android battery, temperature, RAM, internal storage and power saver snapshot for system diagnostics. Read-only. Does not provide per-app power usage or historical drain; do not infer exact causes from a single snapshot.",
        parameters = objectSchema(emptyList()) {},
    )

    override suspend fun execute(arguments: JsonObject, settings: ToolSettings): ToolOutcome {
        val s = SystemSnapshot.read(context)
        return ToolOutcome(buildJsonObject {
            put("device_model", Build.MODEL)
            put("android_api", Build.VERSION.SDK_INT)
            put("battery_percent", s.level?.let { JsonPrimitive(it) } ?: JsonNull)
            put("battery_temperature_c", s.temperatureC?.let { JsonPrimitive(it) } ?: JsonNull)
            put("charging", s.charging?.let { JsonPrimitive(it) } ?: JsonNull)
            put("battery_current_microamp", s.currentMicroA?.let { JsonPrimitive(it) } ?: JsonNull)
            put("ram_available_bytes", s.ramAvailable?.let { JsonPrimitive(it) } ?: JsonNull)
            put("ram_total_bytes", s.ramTotal?.let { JsonPrimitive(it) } ?: JsonNull)
            put("storage_available_bytes", s.storageAvailable?.let { JsonPrimitive(it) } ?: JsonNull)
            put("storage_total_bytes", s.storageTotal?.let { JsonPrimitive(it) } ?: JsonNull)
            put("battery_saver", s.saver?.let { JsonPrimitive(it) } ?: JsonNull)
            put("thermal_status", s.thermalStatus?.let { JsonPrimitive(it) } ?: JsonNull)
            put("limitations", "Instantaneous snapshot; no per-app energy use, historical drain or direct optimization.")
        }.toString())
    }

    companion object { const val NAME = "get_system_snapshot" }
}
