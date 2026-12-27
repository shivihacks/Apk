package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.system.DeviceTelemetry
import com.example.ui.MainViewModel
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalShvColors
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

private data class ChecklistItem(
    val id: String,
    val title: String,
    val detail: String
)

private val SAFE_GAMING_CHECKLIST = listOf(
    ChecklistItem("recents", "Close heavy background apps", "Swipe away video, social, and browser apps before launching."),
    ChecklistItem("charging", "Unplug fast charger while playing", "Reduces battery heat and prevents thermal throttling."),
    ChecklistItem("dnd", "Enable Do Not Disturb", "Stops heads-up notifications that drop frames or block taps."),
    ChecklistItem("brightness", "Set steady manual brightness", "Auto-brightness shifts add overhead and glare."),
    ChecklistItem("storage", "Keep 15%+ storage free", "Helps Android cache textures cleanly without hitching."),
    ChecklistItem("graphics", "Match in-game graphics to SoC", "Smooth + High FPS beats Ultra on mid/entry hardware.")
)

@Composable
fun OptimizerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val netStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val currentFps by viewModel.currentFps.collectAsStateWithLifecycle()
    val fpsSamples by viewModel.fpsSamples.collectAsStateWithLifecycle()
    val isFpsRunning by viewModel.isFpsRunning.collectAsStateWithLifecycle()

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

    DisposableEffect(Unit) {
        onDispose {
            // Leave FPS running only while on Optimizer screen if user toggled it off
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "FF SMOOTH OPTIMIZER",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Honest Android shortcuts & safe performance tuning guidance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // UI Frame Rate Monitor (measures this app's own Choreographer pacing safely)
            item {
                GlassCard(
                    borderColor = primary.copy(alpha = 0.35f),
                    accentStripColor = primary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Speed, null, tint = primary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "LIVE FPS PACING MONITOR",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = "Measures display frame pacing inside this app (Panel: ${telemetry.displayRefreshHz.roundToInt()} Hz).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isFpsRunning,
                            onCheckedChange = { viewModel.toggleFpsMonitor(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = primary
                            ),
                            modifier = Modifier.testTag("fps_monitor_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isFpsRunning && currentFps > 0) "$currentFps FPS" else "-- FPS",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (isFpsRunning) primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = if (isFpsRunning) "Sampling Choreographer frames" else "Toggle ON to sample live",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FpsSparkline(
                            samples = fpsSamples,
                            maxHz = telemetry.displayRefreshHz.coerceAtLeast(60f),
                            lineColor = primary,
                            modifier = Modifier
                                .widthIn(min = 120.dp)
                                .weight(1f)
                                .height(48.dp)
                                .padding(start = 16.dp)
                        )
                    }
                }
            }

            // Network & Animation Readout Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f), borderColor = secondary.copy(alpha = 0.28f)) {
                        Text(
                            text = "NETWORK QUALITY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        NeonPillBadge(
                            text = if (netStatus.isConnected) netStatus.transportType else "Offline",
                            color = if (netStatus.isConnected && netStatus.isValidated) primary else ext.warning,
                            icon = Icons.Default.Wifi
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (netStatus.downstreamKbps > 0) {
                                "${netStatus.downstreamKbps / 1000} Mbps est."
                            } else "Link check ready",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    GlassCard(modifier = Modifier.weight(1f), borderColor = primary.copy(alpha = 0.28f)) {
                        Text(
                            text = "ANIMATION SCALES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        val winScale = telemetry.windowAnimationScale?.let { "${it}x" } ?: "N/A"
                        val transScale = telemetry.transitionAnimationScale?.let { "${it}x" } ?: "N/A"
                        Text(
                            text = "$winScale / $transScale",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MonoFontFamily,
                                color = if ((telemetry.windowAnimationScale ?: 1f) <= 0.5f) primary else secondary
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Win / Transition (read-only)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Guided System Actions
            item {
                SectionHeader(
                    title = "Safe Android Shortcuts",
                    subtitle = "Opens official system menus — never alters hidden settings silently"
                )
            }

            item {
                OptimizerActionCard(
                    title = "Background App Manager",
                    status = "${telemetry.ramAvailableMb} MB free RAM",
                    description = "Inspect and force-stop unused background apps directly inside Android Settings to free memory before playing.",
                    icon = Icons.Default.Apps,
                    accent = primary,
                    actionLabel = "Open Apps",
                    onClick = { DeviceTelemetry.openRunningAppsSettings(context) },
                    testTag = "open_apps_settings_card"
                )
            }

            item {
                OptimizerActionCard(
                    title = "Animation Scale Reduction",
                    status = "Current: ${telemetry.windowAnimationScale ?: 1.0f}x",
                    description = "In Developer Options, set Window, Transition, and Animator duration scales to 0.5x for crisper app switching.",
                    icon = Icons.Default.Animation,
                    accent = secondary,
                    actionLabel = "Dev Options",
                    onClick = { DeviceTelemetry.openDeveloperOptions(context) },
                    testTag = "open_dev_options_card"
                )
            }

            item {
                OptimizerActionCard(
                    title = "Storage Cleanup Guide",
                    status = String.format("%.1f GB available", telemetry.storageAvailableGb),
                    description = "Free space from large downloads, old screen recordings, and app caches to reduce asset streaming stutters.",
                    icon = Icons.Default.CleaningServices,
                    accent = if (telemetry.storageAvailableGb < 5f) ext.warning else primary,
                    actionLabel = "Storage",
                    onClick = { DeviceTelemetry.openStorageSettings(context) },
                    testTag = "open_storage_settings_card"
                )
            }

            item {
                OptimizerActionCard(
                    title = "Battery & Thermal Care",
                    status = if (telemetry.isPowerSaveMode) "Power Saver ON" else "Health: ${telemetry.batteryHealthLabel}",
                    description = "Turn off Power Saver during matches so Android does not throttle display refresh rate or CPU clock speed.",
                    icon = Icons.Default.BatteryAlert,
                    accent = if (telemetry.isPowerSaveMode) ext.warning else secondary,
                    actionLabel = "Battery",
                    onClick = { DeviceTelemetry.openBatterySettings(context) },
                    testTag = "open_battery_settings_card"
                )
            }

            item {
                OptimizerActionCard(
                    title = "Display Refresh Rate",
                    status = "Active: ${telemetry.displayRefreshHz.roundToInt()} Hz",
                    description = "If your phone supports 90Hz or 120Hz, ensure Peak/High refresh rate is enabled in Display settings.",
                    icon = Icons.Default.DisplaySettings,
                    accent = primary,
                    actionLabel = "Display",
                    onClick = { DeviceTelemetry.openDisplaySettings(context) },
                    testTag = "open_display_settings_card"
                )
            }

            // Pre-match checklist
            item {
                val doneCount = SAFE_GAMING_CHECKLIST.count { it.id in prefs.completedChecklistIds }
                SectionHeader(
                    title = "Pre-Match Smooth Checklist",
                    subtitle = "$doneCount of ${SAFE_GAMING_CHECKLIST.size} completed"
                )
            }

            items(SAFE_GAMING_CHECKLIST, key = { it.id }) { item ->
                val checked = item.id in prefs.completedChecklistIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (checked) primary.copy(alpha = 0.09f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                        )
                        .border(
                            1.dp,
                            if (checked) primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.toggleChecklist(item.id) }
                        .padding(14.dp)
                        .testTag("checklist_${item.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (checked) "Completed" else "Pending",
                        tint = if (checked) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (checked) primary else MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                ComplianceBanner(
                    text = "This optimizer never claims fake FPS boosts, clears system RAM forcefully, or modifies game packages."
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun OptimizerActionCard(
    title: String,
    status: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    actionLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    GlassCard(
        modifier = Modifier.testTag(testTag),
        borderColor = accent.copy(alpha = 0.25f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    NeonPillBadge(text = actionLabel, color = accent, icon = Icons.AutoMirrored.Filled.OpenInNew)
                }
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily, color = accent)
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FpsSparkline(
    samples: List<Int>,
    maxHz: Float,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
            .border(1.dp, gridColor, RoundedCornerShape(10.dp))
    ) {
        val midY = size.height / 2f
        drawLine(gridColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1.dp.toPx())
        if (samples.size < 2) return@Canvas
        val path = Path()
        val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
        val ceiling = (maxHz * 1.1f).coerceAtLeast(60f)
        samples.forEachIndexed { idx, value ->
            val x = idx * stepX
            val normalized = (value / ceiling).coerceIn(0f, 1f)
            val y = size.height - 6.dp.toPx() - normalized * (size.height - 12.dp.toPx())
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
