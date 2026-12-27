package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.NetworkTestResult
import com.example.system.DeviceTelemetry
import com.example.system.NetworkMonitor
import com.example.system.PingSamplePoint
import com.example.ui.MainViewModel
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalShvColors
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NetworkScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val netStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val testState by viewModel.networkTest.collectAsStateWithLifecycle()
    val history by viewModel.networkHistory.collectAsStateWithLifecycle()

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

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
                        text = "NETWORK MONITOR",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Real TCP latency, jitter, packet loss & stability history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Active Connection Card
            item {
                GlassCard(
                    borderColor = if (netStatus.isConnected) primary.copy(alpha = 0.35f) else ext.warning.copy(alpha = 0.4f),
                    accentStripColor = if (netStatus.isConnected) primary else ext.warning,
                    onClick = { DeviceTelemetry.openWifiSettings(context) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background((if (netStatus.isConnected) primary else ext.warning).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        !netStatus.isConnected -> Icons.Default.SignalWifiOff
                                        netStatus.transportType == "Ethernet" -> Icons.Outlined.SettingsEthernet
                                        else -> Icons.Default.Wifi
                                    },
                                    contentDescription = "Connection status",
                                    tint = if (netStatus.isConnected) primary else ext.warning
                                )
                            }
                            Column {
                                Text(
                                    text = if (netStatus.isConnected) netStatus.transportType else "No Internet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (netStatus.isConnected) {
                                        val metered = if (netStatus.isMetered) "Metered" else "Unmetered"
                                        val bw = if (netStatus.downstreamKbps > 0) " • ${netStatus.downstreamKbps / 1000} Mbps est." else ""
                                        "$metered$bw"
                                    } else "Tap to open Wi-Fi settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        NeonPillBadge(
                            text = when {
                                !netStatus.isConnected -> "Offline"
                                netStatus.isValidated -> "Active"
                                else -> "Limited"
                            },
                            color = if (netStatus.isConnected && netStatus.isValidated) primary else ext.warning
                        )
                    }
                }
            }

            // Endpoint Selector
            item {
                SectionHeader(title = "Ping Endpoint", subtitle = "Public anycast DNS TCP port 443")
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NetworkMonitor.PUBLIC_ENDPOINTS, key = { it.id }) { ep ->
                        val selected = testState.selectedEndpoint.id == ep.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectNetworkEndpoint(ep) },
                            label = {
                                Text("${ep.label} (${ep.host})", maxLines = 1)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = secondary.copy(alpha = 0.2f),
                                selectedLabelColor = secondary
                            ),
                            modifier = Modifier.testTag("endpoint_${ep.id}")
                        )
                    }
                }
            }

            // Run Test Card + Live Chart
            item {
                GlassCard(
                    borderColor = secondary.copy(alpha = 0.3f),
                    accentStripColor = secondary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = testState.lastSummary?.stabilityGrade ?: "READY TO TEST",
                                style = MaterialTheme.typography.titleLarge,
                                color = when (testState.lastSummary?.stabilityGrade) {
                                    "Pro Smooth" -> primary
                                    "Stable" -> secondary
                                    "Moderate" -> ext.warning
                                    "High Lag", "Unstable" -> ext.critical
                                    else -> MaterialTheme.colorScheme.onBackground
                                }
                            )
                            Text(
                                text = "10 TCP handshake probes to ${testState.selectedEndpoint.host}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { viewModel.runNetworkTest() },
                            enabled = !testState.isTesting,
                            colors = ButtonDefaults.buttonColors(containerColor = primary),
                            modifier = Modifier.testTag("run_ping_test_button")
                        ) {
                            if (testState.isTesting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (testState.isTesting) "Testing…" else "Test Ping")
                        }
                    }

                    testState.errorMessage?.let { err ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.critical
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    PingBarChart(
                        samples = testState.samples,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    Spacer(Modifier.height(12.dp))
                    val summary = testState.lastSummary
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NetStatBox("AVG PING", summary?.let { "${it.avgPingMs}ms" } ?: "--", primary, Modifier.weight(1f))
                        NetStatBox("JITTER", summary?.let { "${it.jitterMs}ms" } ?: "--", secondary, Modifier.weight(1f))
                        NetStatBox("LOSS", summary?.let { "${it.packetLossPercent}%" } ?: "--", if ((summary?.packetLossPercent ?: 0) > 0) ext.critical else primary, Modifier.weight(1f))
                    }
                    if (summary != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Min ${summary.minPingMs}ms  •  Max ${summary.maxPingMs}ms  •  Probes: ${summary.samplesSent}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // History Header
            item {
                SectionHeader(
                    title = "Connection History",
                    subtitle = "Saved locally (${history.size} logs)",
                    trailing = {
                        if (history.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.clearNetworkHistory() },
                                modifier = Modifier.testTag("clear_network_history_button")
                            ) {
                                Text("Clear", color = ext.critical)
                            }
                        }
                    }
                )
            }

            if (history.isEmpty()) {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = null,
                                tint = secondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text("No network tests recorded yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Run a ping test above to log stability trends over time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(history, key = { it.id }) { row ->
                    NetworkHistoryCard(
                        item = row,
                        onDelete = { viewModel.deleteNetworkHistoryItem(row.id) }
                    )
                }
            }

            item {
                ComplianceBanner(text = stringResource(R.string.disclaimer_network))
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PingBarChart(
    samples: List<PingSamplePoint>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current
    val grid = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF06080C))
            .border(1.dp, grid, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        val slots = 10
        val barSpacing = 8.dp.toPx()
        val barWidth = (size.width - barSpacing * (slots - 1)) / slots
        val maxMs = (samples.mapNotNull { it.latencyMs }.maxOrNull() ?: 100).coerceAtLeast(100)

        // Subtle baseline
        drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1f)
        drawLine(grid.copy(alpha = 0.25f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)

        for (i in 0 until slots) {
            val x = i * (barWidth + barSpacing)
            val sample = samples.getOrNull(i)
            if (sample == null) {
                drawRoundRect(
                    color = grid.copy(alpha = 0.25f),
                    topLeft = Offset(x, size.height - 8.dp.toPx()),
                    size = Size(barWidth, 8.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            } else if (!sample.success || sample.latencyMs == null) {
                drawRoundRect(
                    color = ext.critical,
                    topLeft = Offset(x, size.height * 0.15f),
                    size = Size(barWidth, size.height * 0.85f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            } else {
                val frac = (sample.latencyMs / maxMs.toFloat()).coerceIn(0.08f, 1f)
                val barH = size.height * frac
                val barColor = when {
                    sample.latencyMs <= 50 -> primary
                    sample.latencyMs <= 90 -> secondary
                    sample.latencyMs <= 140 -> ext.warning
                    else -> ext.critical
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - barH),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun NetStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MonoFontFamily,
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun NetworkHistoryCard(
    item: NetworkTestResult,
    onDelete: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current
    val gradeColor = when (item.stabilityGrade) {
        "Pro Smooth" -> primary
        "Stable" -> secondary
        "Moderate" -> ext.warning
        else -> ext.critical
    }
    val timeText = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(item.testedAt))

    GlassCard(borderColor = gradeColor.copy(alpha = 0.22f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonPillBadge(item.stabilityGrade, gradeColor)
                    Text(
                        text = item.transportType,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${item.endpointLabel} • $timeText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Avg ${item.avgPingMs}ms  |  Jitter ${item.jitterMs}ms  |  Loss ${item.packetLossPercent}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete history entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
