package dev.huecoder.md3agent.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.huecoder.md3agent.R
import dev.huecoder.md3agent.system.health.SystemSnapshot
import java.util.Locale

@Composable
fun SystemDashboard(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(SystemSnapshot.read(context)) }
    val unknown = stringResource(R.string.system_unknown)
    fun gib(bytes: Long?): String = bytes?.let { String.format(Locale.getDefault(), "%.1f GiB", it / 1073741824.0) } ?: unknown
    val enabled = stringResource(R.string.system_enabled)
    val disabled = stringResource(R.string.system_disabled)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.system_snapshot_title), style = MaterialTheme.typography.headlineSmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Metric(stringResource(R.string.system_battery), snapshot.level?.let { "$it%" } ?: unknown, Modifier.weight(1f))
                Metric(stringResource(R.string.system_temperature), snapshot.temperatureC?.let { String.format(Locale.getDefault(), "%.1f °C", it) } ?: unknown, Modifier.weight(1f))
            }
            Metric(stringResource(R.string.system_memory), gib(snapshot.ramAvailable) + " / " + gib(snapshot.ramTotal), Modifier.fillMaxWidth())
            Metric(stringResource(R.string.system_storage), gib(snapshot.storageAvailable) + " / " + gib(snapshot.storageTotal), Modifier.fillMaxWidth())
            Metric(stringResource(R.string.system_power_save), snapshot.saver?.let { if (it) enabled else disabled } ?: unknown, Modifier.fillMaxWidth())
            Text(stringResource(R.string.system_local_note), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { snapshot = SystemSnapshot.read(context) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.system_refresh)) }
            OutlinedButton(onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) } }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.system_battery_settings))
            }
            OutlinedButton(onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) } }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.system_storage_settings))
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
