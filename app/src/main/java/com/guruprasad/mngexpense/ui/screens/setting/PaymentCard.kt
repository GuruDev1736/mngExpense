package com.guruprasad.mngexpense.ui.screens.setting

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.pay.PayPrefs
import com.guruprasad.mngexpense.data.pay.PaymentApp
import com.guruprasad.mngexpense.data.pay.PaymentApps
import com.guruprasad.mngexpense.ui.tour.Spot
import com.guruprasad.mngexpense.ui.tour.tourSpot

/** Settings → Pay after adding: on/off; tap to choose the UPI app that opens after an expense is added. */
@Composable
internal fun PaymentCard() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(PayPrefs.enabled(context)) }
    var chosen by remember { mutableStateOf<PaymentApp?>(null) }
    var picking by remember { mutableStateOf(false) }
    // Again on every return: the app may have been uninstalled
    LifecycleResumeEffect(Unit) {
        chosen = PayPrefs.packageName(context)?.let { PaymentApps.find(context, it) }
        onPauseOrDispose { }
    }
    fun setEnabled(on: Boolean) {
        enabled = on
        PayPrefs.setEnabled(context, on)
        Analytics.log(AppEvent.PAY_AFTER_ADDING_CHANGED, Detail("enabled", on))
    }

    val title = stringResource(R.string.pay_title)
    val app = chosen
    Card(
        Modifier.fillMaxWidth().tourSpot(Spot.PAY_CARD),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            Modifier.fillMaxWidth().clickable { picking = true }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    when {
                        !enabled -> stringResource(R.string.pay_off_desc)
                        app != null -> stringResource(R.string.pay_on_desc, app.label)
                        else -> stringResource(R.string.pay_app_missing)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled && app == null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = enabled,
                // Turning it on needs an app to open: choose one first
                onCheckedChange = { on -> if (on && app == null) picking = true else setEnabled(on) },
                modifier = Modifier.semantics { contentDescription = title }
            )
        }
    }

    if (picking) {
        val apps = remember { PaymentApps.installed(context) }
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.pay_choose)) },
            text = {
                if (apps.isEmpty()) Text(stringResource(R.string.pay_no_apps))
                else Column(Modifier.verticalScroll(rememberScrollState())) {
                    apps.forEach { item ->
                        val icon = remember(item.packageName) { PaymentApps.icon(context, item.packageName) }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = item.packageName == app?.packageName, role = Role.RadioButton) {
                                    picking = false
                                    chosen = item
                                    PayPrefs.setPackageName(context, item.packageName)
                                    setEnabled(true)
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = item.packageName == app?.packageName, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            if (icon != null) {
                                Image(icon, contentDescription = null, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                            }
                            Text(item.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { picking = false }) {
                    Text(stringResource(if (apps.isEmpty()) R.string.action_ok else R.string.action_cancel))
                }
            }
        )
    }
}
