package com.lightkrusher.tsukuyomi

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.roundToInt

data class DeviceInfo(
    val model: String,
    val deviceCode: String,
    val androidVersion: String,
    val sdkInt: Int,
    val socHardware: String,
    val totalRamGb: String,
    val refreshRateHz: Int,
    val batteryTemp: Float,
    val batteryLevel: Int,
    val batteryVoltageMv: Int
)

data class AppItem(
    val name: String,
    val packageName: String,
    val isSystem: Boolean,
    val isEnabled: Boolean
)

object ShizukuExecutor {

    // Cek apakah layanan Shizuku aktif di HP
    fun isShizukuAvailable(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
    }

    // Cek apakah izin Shizuku sudah diberikan ke LIGHT-Tsukuyomi
    fun isPermissionGranted(): Boolean {
        return try {
            if (!isShizukuAvailable()) return false
            if (Shizuku.isPreV11()) false
            else Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    // Minta izin pop-up Shizuku ke user
    fun requestPermission(requestCode: Int = 1001) {
        try {
            if (isShizukuAvailable() && !isPermissionGranted()) {
                Shizuku.requestPermission(requestCode)
            }
        } catch (_: Exception) {
        }
    }

    // Eksekusi perintah shell ADB secara aman (dengan batas waktu 5 detik agar anti-freeze)
    suspend fun runCommand(command: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (!isPermissionGranted()) {
            return@withContext Pair(false, "Shizuku belum terhubung / diizinkan!")
        }

        val result = withTimeoutOrNull(5000L) {
            try {
                val method = Shizuku::class.java.getDeclaredMethod(
                    "newProcess",
                    Array<String>::class.java,
                    Array<String>::class.java,
                    String::class.java
                )
                method.isAccessible = true
                val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process

                val reader = BufferedReader(InputStreamReader(process.inputStream))
                val errorReader = BufferedReader(InputStreamReader(process.errorStream))
                val output = StringBuilder()
                var line: String?

                while (reader.readLine().also { line = it } != null) {
                    output.append(line).append("\n")
                }
                while (errorReader.readLine().also { line = it } != null) {
                    output.append(line).append("\n")
                }

                val exitCode = process.waitFor()
                Pair(exitCode == 0, output.toString().trim())
            } catch (e: Exception) {
                Pair(false, "Error: ${e.message}")
            }
        }

        result ?: Pair(false, "Timeout: Perintah melebihi batas waktu 5 detik.")
    }

    // Mengambil informasi spesifikasi perangkat & suhu baterai secara real-time
    fun getDeviceInfo(context: Context): DeviceInfo {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)
        val totalRam = (memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)).roundToInt()

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        val refreshRate = windowManager.defaultDisplay.refreshRate.roundToInt()

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempRaw = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 350) ?: 350
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 80) ?: 80
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3800) ?: 3800

        val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it != Build.UNKNOWN } ?: Build.HARDWARE
        } else {
            Build.HARDWARE
        }

        return DeviceInfo(
            model = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            deviceCode = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            socHardware = soc.uppercase(),
            totalRamGb = "$totalRam GB",
            refreshRateHz = refreshRate,
            batteryTemp = tempRaw / 10f,
            batteryLevel = level,
            batteryVoltageMv = voltage
        )
    }

    // Mengambil daftar aplikasi & game yang terinstal di HP
    suspend fun getInstalledApps(context: Context): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        packages.mapNotNull { appInfo ->
            if (appInfo.packageName == context.packageName) return@mapNotNull null
            val label = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                appInfo.packageName
            }
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            AppItem(
                name = label,
                packageName = appInfo.packageName,
                isSystem = isSystem,
                isEnabled = appInfo.enabled
            )
        }.sortedBy { it.name.lowercase() }
    }
}
