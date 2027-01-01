package com.starnet6000.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.StbCategory
import com.starnet6000.launcher.model.StbHubRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StbAppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val selfPackage = context.packageName
        val discovered = LinkedHashMap<String, Pair<Boolean, Intent>>()

        // 1. Leanback TV apps (Android TV / Amlogic DTV / IPTV)
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        for (info in queryActivities(leanbackIntent)) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPackage) continue
            val launch = packageManager.getLeanbackLaunchIntentForPackage(pkg)
                ?: packageManager.getLaunchIntentForPackage(pkg)
                ?: continue
            discovered[pkg] = true to launch
        }

        // 2. Standard AOSP / Sideloaded apps (very common on StarNet Android 14 boxes)
        val standardIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        for (info in queryActivities(standardIntent)) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPackage || discovered.containsKey(pkg)) continue
            val launch = packageManager.getLaunchIntentForPackage(pkg) ?: continue
            discovered[pkg] = false to launch
        }

        val items = mutableListOf<AppItem>()
        for ((pkg, pair) in discovered) {
            val (isLeanback, launchIntent) = pair
            try {
                val appInfo = getApplicationInfoCompat(pkg)
                val label = packageManager.getApplicationLabel(appInfo)?.toString()?.trim()
                    .takeUnless { it.isNullOrEmpty() } ?: pkg

                val bannerDrawable = runCatching { packageManager.getApplicationBanner(appInfo) }.getOrNull()
                val iconDrawable = runCatching { packageManager.getApplicationIcon(appInfo) }.getOrNull()

                val bannerBmp = bannerDrawable?.toScaledBitmap(width = 320, height = 180)
                val iconBmp = iconDrawable?.toScaledBitmap(width = 144, height = 144)

                val accent = extractAccentColor(bannerBmp ?: iconBmp, pkg)
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val category = detectStbCategory(pkg, label)

                items.add(
                    AppItem(
                        packageName = pkg,
                        label = label,
                        category = category,
                        isLeanback = isLeanback,
                        isSystemApp = isSystem,
                        banner = bannerBmp?.asImageBitmap(),
                        icon = iconBmp?.asImageBitmap(),
                        accentColor = accent,
                        launchIntent = launchIntent.apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                )
            } catch (_: Exception) {
                // Package disappeared mid-scan
            }
        }

        items.sortedWith(
            compareBy<AppItem> {
                when (it.category) {
                    StbCategory.STB_IPTV -> 0
                    StbCategory.VOD -> 1
                    StbCategory.TOOLS -> 2
                    StbCategory.ALL -> 3
                }
            }.thenBy { it.label.lowercase() }
        )
    }

    /**
     * Auto-detects the most likely installed app on a StarNet Twin 6000 Combo (Amlogic S905X5M)
     * for each receiver hub role when the user hasn't manually bound one yet.
     */
    fun autoDetectRoleApp(role: StbHubRole, apps: List<AppItem>): AppItem? {
        val keywords = when (role) {
            StbHubRole.DVB -> listOf(
                "dtv", "dvb", "droidlogic.tv", "amlogic.dtv", "dtvkit",
                "livetv", "satellite", "tuner", "th.dtv", "starnet.tv",
                "com.google.android.tv", "forever.dtv", "dvbs"
            )
            StbHubRole.IPTV -> listOf(
                "apollo", "nova", "flash", "marvel", "iptv", "tivimate",
                "smarters", "xtream", "stalker", "lynx", "forever", "gshare",
                "hydra", "cobra", "aroma", "alfa", "balancer"
            )
            StbHubRole.VOD -> listOf(
                "youtube", "smarttube", "shahid", "netflix", "watchit",
                "kodi", "plex", "stremio", "vlc", "primevideo", "disney", "osn"
            )
            StbHubRole.USB -> listOf(
                "filebrowser", "filemanager", "mediacenter", "explorer",
                "documentsui", "pvr", "usb", "files", "xplore", "solidexplorer"
            )
        }

        for (kw in keywords) {
            val match = apps.firstOrNull { app ->
                app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
            }
            if (match != null) return match
        }
        return null
    }

    private fun detectStbCategory(pkg: String, label: String): StbCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()

        val stbIptvKeywords = listOf(
            "dtv", "dvb", "droidlogic.tv", "amlogic.dtv", "livetv", "satellite", "tuner",
            "apollo", "nova", "flash", "marvel", "iptv", "tivimate", "smarters",
            "xtream", "stalker", "forever", "gshare", "starnet", "lynx", "cobra"
        )
        if (stbIptvKeywords.any { p.contains(it) || l.contains(it) }) {
            return StbCategory.STB_IPTV
        }

        val vodKeywords = listOf(
            "youtube", "smarttube", "shahid", "netflix", "watchit", "kodi", "plex",
            "vlc", "stremio", "jellyfin", "emby", "disney", "primevideo", "osn",
            "video", "cinema", "movie", "player", "spotify", "twitch", "bein"
        )
        if (vodKeywords.any { p.contains(it) || l.contains(it) }) {
            return StbCategory.VOD
        }

        return StbCategory.TOOLS
    }

    @Suppress("DEPRECATION")
    private fun queryActivities(intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }

    @Suppress("DEPRECATION")
    private fun getApplicationInfoCompat(pkg: String): ApplicationInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            packageManager.getApplicationInfo(pkg, 0)
        }

    private fun Drawable.toScaledBitmap(width: Int, height: Int): Bitmap? {
        return try {
            if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
                Bitmap.createScaledBitmap(bitmap, width, height, true)
            } else {
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                setBounds(0, 0, canvas.width, canvas.height)
                draw(canvas)
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractAccentColor(bitmap: Bitmap?, pkg: String): Color {
        if (bitmap != null) {
            try {
                var rSum = 0L
                var gSum = 0L
                var bSum = 0L
                var count = 0L
                val stepX = (bitmap.width / 8).coerceAtLeast(1)
                val stepY = (bitmap.height / 8).coerceAtLeast(1)
                for (x in 0 until bitmap.width step stepX) {
                    for (y in 0 until bitmap.height step stepY) {
                        val px = bitmap.getPixel(x, y)
                        if (((px ushr 24) and 0xFF) < 128) continue
                        val r = (px ushr 16) and 0xFF
                        val g = (px ushr 8) and 0xFF
                        val b = px and 0xFF
                        if (maxOf(r, g, b) - minOf(r, g, b) > 24 && maxOf(r, g, b) > 50) {
                            rSum += r
                            gSum += g
                            bSum += b
                            count++
                        }
                    }
                }
                if (count > 0) {
                    return Color(
                        red = (rSum / count).toInt().coerceIn(40, 240),
                        green = (gSum / count).toInt().coerceIn(40, 240),
                        blue = (bSum / count).toInt().coerceIn(40, 240)
                    )
                }
            } catch (_: Exception) {
                // Fallback below
            }
        }

        val palette = listOf(
            Color(0xFFF59E0B),
            Color(0xFF0EA5E9),
            Color(0xFF10B981),
            Color(0xFF6366F1),
            Color(0xFFF43F5E)
        )
        return palette[(pkg.hashCode() and 0x7FFFFFFF) % palette.size]
    }
}
