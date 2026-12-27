package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import android.view.InputDevice
import java.io.File
import kotlin.math.roundToInt

data class DeviceTelemetrySnapshot(
    val manufacturer: String = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
    val model: String = Build.MODEL,
    val brand: String = Build.BRAND.replaceFirstChar { it.uppercase() },
    val deviceCode: String = Build.DEVICE,
    val androidVersion: String = Build.VERSION.RELEASE,
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val hardware: String = Build.HARDWARE,
    val socName: String = "",
    val abis: String = Build.SUPPORTED_ABIS.joinToString(", "),
    val ramTotalMb: Long = 0L,
    val ramAvailableMb: Long = 0L,
    val ramUsedPct: Float = 0f,
    val isLowMemory: Boolean = false,
    val storageTotalGb: Float = 0f,
    val storageAvailableGb: Float = 0f,
    val storageUsedPct: Float = 0f,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val batteryHealthLabel: String = "Unknown",
    val isCharging: Boolean = false,
    val chargingSource: String = "Battery",
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val cpuMaxFreqMhz: Int? = null,
    val cpuMinFreqMhz: Int? = null,
    val cpuCurrentFreqMhz: Int? = null,
    val displayRefreshHz: Float = 60f,
    val supportedRefreshRates: List<Float> = listOf(60f),
    val windowAnimationScale: Float? = null,
    val transitionAnimationScale: Float? = null,
    val animatorDurationScale: Float? = null,
    val isIgnoringBatteryOpt: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val thermalStatusLabel: String = "Nominal",
    val touchDeviceName: String = "Standard Touchscreen",
    val touchSourcesLabel: String = "Touchscreen",
    val maxTouchHint: String = "Up to 10-point multi-touch",
    val readinessScore: Int = 80,
    val readinessLabel: String = "Ready",
    val capturedAtMs: Long = System.currentTimeMillis()
)

class DeviceTelemetry(private val context: Context) {

    fun capture(): DeviceTelemetrySnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val ramTotalMb = memInfo.totalMem / (1024L * 1024L)
        val ramAvailMb = memInfo.availMem / (1024L * 1024L)
        val ramUsedPct = if (ramTotalMb > 0L) {
            ((ramTotalMb - ramAvailMb).toFloat() / ramTotalMb.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val (storageTotalGb, storageAvailGb, storageUsedPct) = readStorage()
        val battery = readBattery()
        val (maxFreq, minFreq, curFreq) = readCpuFreqs()
        val (displayHz, supportedRates) = readDisplayRates()
        val (winAnim, transAnim, animDur) = readAnimationScales()

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val ignoringOpt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else true
        val powerSave = pm?.isPowerSaveMode ?: false
        val thermalLabel = readThermalStatus(pm)

        val socName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && it != "unknown" } ?: Build.HARDWARE
        } else Build.HARDWARE

        val touchInfo = readTouchInputDevice()

        val score = computeReadinessScore(
            ramUsedPct = ramUsedPct,
            storageAvailGb = storageAvailGb,
            batteryPercent = battery.percent,
            batteryTempC = battery.tempC,
            powerSave = powerSave,
            winAnim = winAnim
        )

        val readinessLabel = when {
            score >= 85 -> "Optimal"
            score >= 70 -> "Smooth"
            score >= 52 -> "Fair"
            else -> "Needs Prep"
        }

        return DeviceTelemetrySnapshot(
            socName = socName,
            ramTotalMb = ramTotalMb,
            ramAvailableMb = ramAvailMb,
            ramUsedPct = ramUsedPct,
            isLowMemory = memInfo.lowMemory,
            storageTotalGb = storageTotalGb,
            storageAvailableGb = storageAvailGb,
            storageUsedPct = storageUsedPct,
            batteryPercent = battery.percent,
            batteryTempC = battery.tempC,
            batteryVoltageMv = battery.voltageMv,
            batteryHealthLabel = battery.healthLabel,
            isCharging = battery.isCharging,
            chargingSource = battery.sourceLabel,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuMaxFreqMhz = maxFreq,
            cpuMinFreqMhz = minFreq,
            cpuCurrentFreqMhz = curFreq,
            displayRefreshHz = displayHz,
            supportedRefreshRates = supportedRates,
            windowAnimationScale = winAnim,
            transitionAnimationScale = transAnim,
            animatorDurationScale = animDur,
            isIgnoringBatteryOpt = ignoringOpt,
            isPowerSaveMode = powerSave,
            thermalStatusLabel = thermalLabel,
            touchDeviceName = touchInfo.first,
            touchSourcesLabel = touchInfo.second,
            maxTouchHint = "Hardware multi-touch (test live below)",
            readinessScore = score,
            readinessLabel = readinessLabel,
            capturedAtMs = System.currentTimeMillis()
        )
    }

    private fun readStorage(): Triple<Float, Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.blockCountLong * stat.blockSizeLong
            val availBytes = stat.availableBlocksLong * stat.blockSizeLong
            val totalGb = totalBytes / (1024f * 1024f * 1024f)
            val availGb = availBytes / (1024f * 1024f * 1024f)
            val usedPct = if (totalBytes > 0) ((totalBytes - availBytes).toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
            Triple(totalGb, availGb, usedPct)
        } catch (_: Exception) {
            Triple(0f, 0f, 0f)
        }
    }

    private data class BatteryReading(
        val percent: Int,
        val tempC: Float,
        val voltageMv: Int,
        val healthLabel: String,
        val isCharging: Boolean,
        val sourceLabel: String
    )

    private fun readBattery(): BatteryReading {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            if (intent == null) {
                BatteryReading(0, 0f, 0, "Unknown", false, "Battery")
            } else {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val pct = if (level >= 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 0
                val tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
                val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)

                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                val source = when (plugged) {
                    BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
                    BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                    BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                    else -> "Battery"
                }
                val healthLabel = when (health) {
                    BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                    BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
                    BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
                    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
                    BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                    else -> "Standard"
                }
                BatteryReading(pct, tempRaw / 10f, voltage, healthLabel, charging, source)
            }
        } catch (_: Exception) {
            BatteryReading(0, 0f, 0, "Unknown", false, "Battery")
        }
    }

    private fun readCpuFreqs(): Triple<Int?, Int?, Int?> {
        fun readKhz(path: String): Int? = try {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                file.readText().trim().toIntOrNull()?.div(1000)
            } else null
        } catch (_: Exception) {
            null
        }
        val max = readKhz("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
        val min = readKhz("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq")
        val cur = readKhz("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
        return Triple(max, min, cur)
    }

    private fun readDisplayRates(): Pair<Float, List<Float>> {
        return try {
            val dm = context.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            val current = display?.refreshRate ?: 60f
            val rates = display?.supportedModes
                ?.map { (it.refreshRate).roundToInt().toFloat() }
                ?.distinct()
                ?.sorted()
                ?.ifEmpty { listOf(current) }
                ?: listOf(current)
            current to rates
        } catch (_: Exception) {
            60f to listOf(60f)
        }
    }

    private fun readAnimationScales(): Triple<Float?, Float?, Float?> {
        val resolver = context.contentResolver
        val win = try {
            Settings.Global.getFloat(resolver, Settings.Global.WINDOW_ANIMATION_SCALE)
        } catch (_: Exception) { null }
        val trans = try {
            Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE)
        } catch (_: Exception) { null }
        val anim = try {
            Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE)
        } catch (_: Exception) { null }
        return Triple(win, trans, anim)
    }

    private fun readThermalStatus(pm: PowerManager?): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || pm == null) return "Standard"
        return when (pm.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Cool"
            PowerManager.THERMAL_STATUS_LIGHT -> "Warm"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
            PowerManager.THERMAL_STATUS_SEVERE -> "Hot"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
            else -> "Nominal"
        }
    }

    private fun readTouchInputDevice(): Pair<String, String> {
        return try {
            val ids = InputDevice.getDeviceIds()
            for (id in ids) {
                val dev = InputDevice.getDevice(id) ?: continue
                if ((dev.sources and InputDevice.SOURCE_TOUCHSCREEN) == InputDevice.SOURCE_TOUCHSCREEN) {
                    val hasStylus = (dev.sources and InputDevice.SOURCE_STYLUS) == InputDevice.SOURCE_STYLUS
                    val label = if (hasStylus) "Touchscreen + Stylus" else "Capacitive Touchscreen"
                    return (dev.name.takeIf { it.isNotBlank() } ?: "Touch Panel") to label
                }
            }
            "Standard Touch Panel" to "Touchscreen"
        } catch (_: Exception) {
            "Standard Touch Panel" to "Touchscreen"
        }
    }

    private fun computeReadinessScore(
        ramUsedPct: Float,
        storageAvailGb: Float,
        batteryPercent: Int,
        batteryTempC: Float,
        powerSave: Boolean,
        winAnim: Float?
    ): Int {
        var score = 100
        when {
            ramUsedPct > 0.88f -> score -= 24
            ramUsedPct > 0.78f -> score -= 14
            ramUsedPct > 0.65f -> score -= 6
        }
        when {
            storageAvailGb in 0.1f..2f -> score -= 18
            storageAvailGb in 2f..5f -> score -= 9
        }
        when {
            batteryPercent in 1..15 -> score -= 16
            batteryPercent in 16..25 -> score -= 8
        }
        when {
            batteryTempC >= 43f -> score -= 20
            batteryTempC >= 39f -> score -= 10
            batteryTempC >= 36f -> score -= 4
        }
        if (powerSave) score -= 12
        if (winAnim != null && winAnim <= 0.5f) score += 4
        return score.coerceIn(10, 100)
    }

    companion object {
        fun openDeveloperOptions(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) ||
                launchSafe(context, Intent(Settings.ACTION_SETTINGS))

        fun openStorageSettings(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) ||
                launchSafe(context, Intent(Settings.ACTION_SETTINGS))

        fun openBatterySettings(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) ||
                launchSafe(context, Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) ||
                launchSafe(context, Intent(Settings.ACTION_SETTINGS))

        fun openRunningAppsSettings(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)) ||
                launchSafe(context, Intent(Settings.ACTION_APPLICATION_SETTINGS))

        fun openAppDetails(context: Context): Boolean =
            launchSafe(
                context,
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            )

        fun openDisplaySettings(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_DISPLAY_SETTINGS)) ||
                launchSafe(context, Intent(Settings.ACTION_SETTINGS))

        fun openWifiSettings(context: Context): Boolean =
            launchSafe(context, Intent(Settings.ACTION_WIFI_SETTINGS)) ||
                launchSafe(context, Intent(Settings.ACTION_WIRELESS_SETTINGS))

        private fun launchSafe(context: Context, intent: Intent): Boolean {
            return try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
