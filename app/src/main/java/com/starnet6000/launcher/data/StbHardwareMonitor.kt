package com.starnet6000.launcher.data

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import com.starnet6000.launcher.model.NetworkType
import com.starnet6000.launcher.model.StbHardwareInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.Inet4Address

class StbHardwareMonitor(private val context: Context) {

    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val storageManager =
        context.getSystemService(Context.STORAGE_SERVICE) as StorageManager

    fun readSnapshot(): StbHardwareInfo {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorageGb = (stat.totalBytes / (1024.0 * 1024.0 * 1024.0)).toFloat()
        val freeStorageGb = (stat.availableBytes / (1024.0 * 1024.0 * 1024.0)).toFloat()

        val usbMounted = runCatching {
            storageManager.storageVolumes.any { vol ->
                vol.isRemovable && vol.state == Environment.MEDIA_MOUNTED
            }
        }.getOrDefault(false)

        val (netType, ipAddr) = readNetworkAndIp()

        val socRaw = buildString {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL.isNotBlank()) {
                append(Build.SOC_MODEL)
            } else {
                append(Build.HARDWARE)
            }
        }
        val socDisplay = if (socRaw.contains("amlogic", ignoreCase = true) ||
            socRaw.contains("s905", ignoreCase = true) ||
            socRaw.contains("x5m", ignoreCase = true) ||
            Build.BOARD.contains("s905", ignoreCase = true)
        ) {
            "Amlogic S905X5M ($socRaw)"
        } else if (socRaw.isNotBlank() && socRaw != "unknown") {
            "Amlogic S905X5M • $socRaw"
        } else {
            "Amlogic S905X5M"
        }

        val modelDisplay = Build.MODEL?.takeIf { it.isNotBlank() }?.let { detected ->
            if (detected.contains("6000", ignoreCase = true) ||
                detected.contains("starnet", ignoreCase = true)
            ) {
                detected
            } else {
                "StarNet Twin 6000 Combo ($detected)"
            }
        } ?: "StarNet Twin 6000 Combo AI"

        return StbHardwareInfo(
            deviceModel = modelDisplay,
            socLabel = socDisplay,
            androidVersion = Build.VERSION.RELEASE ?: "14",
            ramUsedMb = usedRamMb,
            ramTotalMb = totalRamMb,
            storageFreeGb = freeStorageGb,
            storageTotalGb = totalStorageGb,
            usbMounted = usbMounted,
            networkType = netType,
            ipAddress = ipAddr
        )
    }

    fun observeHardwareInfo(): Flow<StbHardwareInfo> = callbackFlow {
        trySend(readSnapshot())

        val netCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(readSnapshot())
            }

            override fun onLost(network: Network) {
                trySend(readSnapshot())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(readSnapshot())
            }
        }
        runCatching { connectivityManager.registerDefaultNetworkCallback(netCallback) }

        val tickerJob = launch {
            while (true) {
                delay(10_000L)
                trySend(readSnapshot())
            }
        }

        awaitClose {
            tickerJob.cancel()
            runCatching { connectivityManager.unregisterNetworkCallback(netCallback) }
        }
    }

    suspend fun boostMemory(keepPackages: Set<String>): Long = withContext(Dispatchers.IO) {
        val before = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }.availMem
        val selfPkg = context.packageName
        runCatching {
            val running = activityManager.runningAppProcesses.orEmpty()
            for (proc in running) {
                val pkgs = proc.pkgList ?: continue
                for (pkg in pkgs) {
                    if (pkg != selfPkg && pkg !in keepPackages && !pkg.startsWith("com.android.systemui")) {
                        runCatching { activityManager.killBackgroundProcesses(pkg) }
                    }
                }
            }
        }
        delay(250L)
        val after = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }.availMem
        ((after - before) / (1024L * 1024L)).coerceAtLeast(0L)
    }

    private fun readNetworkAndIp(): Pair<NetworkType, String> {
        val activeNetwork = connectivityManager.activeNetwork
            ?: return NetworkType.OFFLINE to ""
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
            ?: return NetworkType.OFFLINE to ""

        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return NetworkType.OFFLINE to ""
        }

        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            else -> NetworkType.OTHER
        }

        val linkProps = connectivityManager.getLinkProperties(activeNetwork)
        val ipv4 = linkProps?.linkAddresses
            ?.map { it.address }
            ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
            ?.hostAddress
            .orEmpty()

        return type to ipv4
    }
}
