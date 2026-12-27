package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricTile
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalShvColors
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateTab: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val netStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dashboard_hero)
    } else null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "SHV FF",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "SMOOTH",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "${telemetry.manufacturer} ${telemetry.model} • Android ${telemetry.androidVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.refreshTelemetryNow() },
                            modifier = Modifier.testTag("refresh_telemetry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh telemetry",
                                tint = secondary
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Hero Card with AsyncImage Background + Live Readiness Gauge
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_dashboard_hero,
                        contentDescription = "SHV FF Smooth hero banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE807090D),
                                        Color(0xB80A0F18),
                                        Color(0x6607090D)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NeonPillBadge(
                                text = if (netStatus.isConnected) netStatus.transportType else "Offline",
                                color = if (netStatus.isConnected) primary else ext.warning,
                                icon = Icons.Default.NetworkCheck
                            )
                            Text(
                                text = "Gaming Readiness",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = scanState.stageLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Button(
                                onClick = { viewModel.runSmoothCheck() },
                                enabled = !scanState.isScanning,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("run_smooth_check_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (scanState.isScanning) "Checking…" else stringResource(R.string.action_run_scan),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        ReadinessGauge(
                            score = telemetry.readinessScore,
                            label = telemetry.readinessLabel,
                            isScanning = scanState.isScanning,
                            scanProgress = scanState.progress,
                            size = 118.dp
                        )
                    }
                }
            }

            // Scan Recommendations Reveal
            item {
                AnimatedVisibility(
                    visible = scanState.recommendations.isNotEmpty(),
                    enter = fadeIn() + slideInVertically()
                ) {
                    GlassCard(
                        borderColor = primary.copy(alpha = 0.35f),
                        accentStripColor = primary
                    ) {
                        Text(
                            text = "LIVE CHECK RECOMMENDATIONS",
                            style = MaterialTheme.typography.labelLarge,
                            color = primary
                        )
                        Spacer(Modifier.height(8.dp))
                        scanState.recommendations.forEach { tip ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("▸", color = secondary, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Live Hardware Telemetry Grid
            item {
                SectionHeader(
                    title = "Live Device Telemetry",
                    subtitle = "Standard Android read-only hardware readings"
                )
            }

            item {
                val ramUsedGb = ((telemetry.ramTotalMb - telemetry.ramAvailableMb) / 1024f)
                val ramTotalGb = (telemetry.ramTotalMb / 1024f)
                val ramColor = when {
                    telemetry.ramUsedPct > 0.85f -> ext.critical
                    telemetry.ramUsedPct > 0.72f -> ext.warning
                    else -> primary
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = "RAM Available",
                        value = "${telemetry.ramAvailableMb} MB",
                        subtitle = String.format("%.1f / %.1f GB used", ramUsedGb, ramTotalGb),
                        icon = Icons.Default.Memory,
                        accent = ramColor,
                        progress = telemetry.ramUsedPct,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Storage Free",
                        value = String.format("%.1f GB", telemetry.storageAvailableGb),
                        subtitle = String.format("of %.0f GB total", telemetry.storageTotalGb),
                        icon = Icons.Default.Storage,
                        accent = if (telemetry.storageAvailableGb < 4f) ext.warning else secondary,
                        progress = telemetry.storageUsedPct,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                val tempColor = when {
                    telemetry.batteryTempC >= 42f -> ext.critical
                    telemetry.batteryTempC >= 38f -> ext.warning
                    else -> primary
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = "Battery",
                        value = "${telemetry.batteryPercent}%",
                        subtitle = if (telemetry.isCharging) "Charging (${telemetry.chargingSource})" else telemetry.batteryHealthLabel,
                        icon = Icons.Outlined.BatteryChargingFull,
                        accent = if (telemetry.batteryPercent <= 20) ext.critical else primary,
                        progress = telemetry.batteryPercent / 100f,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Temperature",
                        value = String.format("%.1f°C", telemetry.batteryTempC),
                        subtitle = "Thermal: ${telemetry.thermalStatusLabel}",
                        icon = Icons.Default.Thermostat,
                        accent = tempColor,
                        progress = (telemetry.batteryTempC / 50f).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                val freqLabel = telemetry.cpuMaxFreqMhz?.let { "Max ${it} MHz" } ?: telemetry.socName
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = "CPU Cores",
                        value = "${telemetry.cpuCores} Cores",
                        subtitle = freqLabel,
                        icon = Icons.Outlined.DeveloperBoard,
                        accent = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Display Rate",
                        value = "${telemetry.displayRefreshHz.roundToInt()} Hz",
                        subtitle = "Modes: ${telemetry.supportedRefreshRates.joinToString("/") { "${it.roundToInt()}" }}",
                        icon = Icons.Default.Speed,
                        accent = primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Device Identity Strip
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(secondary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhoneAndroid,
                                contentDescription = "Device model",
                                tint = secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${telemetry.manufacturer} ${telemetry.model}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "SoC: ${telemetry.socName} • ABI: ${telemetry.abis}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        NeonPillBadge(
                            text = if (telemetry.isPowerSaveMode) "Saver On" else "Balanced",
                            color = if (telemetry.isPowerSaveMode) ext.warning else primary
                        )
                    }
                }
            }

            // Quick Gaming Modules
            item {
                SectionHeader(title = "Quick Tools")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Optimizer",
                        subtitle = "Prep guide",
                        icon = Icons.Default.Tune,
                        accent = primary,
                        onClick = { onNavigateTab("optimizer") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_optimizer_card")
                    )
                    QuickActionTile(
                        title = "Aim Lab",
                        subtitle = "Sensitivity",
                        icon = Icons.Default.TrackChanges,
                        accent = secondary,
                        onClick = { onNavigateTab("aim") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_aim_card")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Touch Test",
                        subtitle = "Multi-touch",
                        icon = Icons.Default.TouchApp,
                        accent = secondary,
                        onClick = { onNavigateTab("touch") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_touch_card")
                    )
                    QuickActionTile(
                        title = "Net Ping",
                        subtitle = "Jitter test",
                        icon = Icons.Default.NetworkCheck,
                        accent = primary,
                        onClick = { onNavigateTab("network") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_network_card")
                    )
                }
            }

            item {
                ComplianceBanner(text = stringResource(R.string.disclaimer_independent))
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.3f),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
