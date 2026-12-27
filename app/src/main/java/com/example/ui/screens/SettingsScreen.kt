package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.LocalShvColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SurfaceTone
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

    var showResetDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column {
                        Text(
                            text = "SETTINGS",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Theme, hardware info, privacy & local data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Theme Customization
            item {
                SectionHeader(title = "Theme Customization")
                Spacer(Modifier.height(6.dp))
                GlassCard(borderColor = primary.copy(alpha = 0.28f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Palette, null, tint = primary, modifier = Modifier.size(18.dp))
                        Text("Neon Accent Palette", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentPreset.entries.forEach { preset ->
                            val selected = prefs.accentPreset == preset
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) preset.primary.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) preset.primary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { viewModel.setAccentPreset(preset) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp)
                                    .testTag("theme_accent_${preset.key}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(preset.primary, preset.secondary))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Background Surface Tone", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SurfaceTone.entries.forEach { tone ->
                            val selected = prefs.surfaceTone == tone
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                                    .border(
                                        1.dp,
                                        if (selected) secondary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.setSurfaceTone(tone) }
                                    .padding(vertical = 10.dp)
                                    .testTag("theme_tone_${tone.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tone.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Aim Drill Haptics", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tactile pulse on manual target hits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.hapticsEnabled,
                            onCheckedChange = { viewModel.setHapticsEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = primary
                            )
                        )
                    }
                }
            }

            // Device Information
            item {
                SectionHeader(title = "Device Information")
                Spacer(Modifier.height(6.dp))
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.PhoneAndroid, null, tint = secondary, modifier = Modifier.size(18.dp))
                        Text("Detected Hardware Specs", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    SpecRow("Model", "${telemetry.manufacturer} ${telemetry.model}")
                    SpecRow("Android Version", "${telemetry.androidVersion} (API ${telemetry.sdkInt})")
                    SpecRow("SoC / Hardware", telemetry.socName)
                    SpecRow("CPU Cores / ABI", "${telemetry.cpuCores} cores • ${telemetry.abis}")
                    SpecRow("Total RAM", "${telemetry.ramTotalMb} MB")
                    SpecRow("Storage Total", String.format("%.1f GB", telemetry.storageTotalGb))
                    SpecRow("Display Modes", telemetry.supportedRefreshRates.joinToString(", ") { "${it.roundToInt()} Hz" })
                    SpecRow("Battery Health", "${telemetry.batteryHealthLabel} • ${telemetry.batteryVoltageMv} mV")
                    SpecRow("Touch Device", telemetry.touchDeviceName)
                }
            }

            // Privacy Policy
            item {
                SectionHeader(title = "Privacy Policy & Permissions")
                Spacer(Modifier.height(6.dp))
                GlassCard(borderColor = secondary.copy(alpha = 0.24f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.PrivacyTip, null, tint = primary, modifier = Modifier.size(18.dp))
                        Text("Zero Data Collection", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "• All custom sensitivity profiles, preferences, aim drill records, and ping logs stay strictly on your device using Room and DataStore.\n" +
                            "• No account, no analytics trackers, no ads, and no root access required.\n" +
                            "• Permissions used: INTERNET & ACCESS_NETWORK_STATE only, strictly for reading Wi-Fi/mobile type and running user-triggered ping tests to public DNS endpoints.\n" +
                            "• Never accesses, reads, or modifies Free Fire or any third-party app files.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // About SHV FF Smooth
            item {
                SectionHeader(title = "About SHV FF Smooth")
                Spacer(Modifier.height(6.dp))
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Info, null, tint = secondary, modifier = Modifier.size(18.dp))
                        Text("App Information", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    SpecRow("App Name", "SHV FF Smooth")
                    SpecRow("Version", "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                    SpecRow("Package ID", BuildConfig.APPLICATION_ID)
                    SpecRow("Architecture", "Kotlin • Jetpack Compose • M3")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "SHV FF Smooth is an independent companion utility built for fair, manual practice, transparent hardware monitoring, and safe Android tuning guidance. Not affiliated with or endorsed by Garena Free Fire.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Reset Local Data
            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.critical),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_settings_button")
                ) {
                    Icon(Icons.Outlined.Restore, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Reset Settings & Clear Local Data")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Reset SHV FF Smooth?") },
            text = {
                Text("This restores default themes, clears custom sensitivity profiles, resets aim drill bests, and deletes network test history.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllSettings()
                        showResetDialog = false
                        Toast.makeText(context, "Settings & local data reset", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.critical),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(0.58f)
        )
    }
}
