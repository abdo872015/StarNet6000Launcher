package com.starnet6000.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.LauncherColorPreset
import com.starnet6000.launcher.model.LauncherFontChoice
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.SatelliteOption
import com.starnet6000.launcher.model.StbHubRole
import com.starnet6000.launcher.model.StbLauncherSettings
import com.starnet6000.launcher.model.VisibleElementsConfig
import com.starnet6000.launcher.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.stbDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "starnet_6000_stb_prefs"
)

class StbPreferences(private val context: Context) {

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val GUIDE_STYLE = stringPreferencesKey("guide_style")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val COLOR_PRESET = stringPreferencesKey("color_preset")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val SELECTED_SATELLITES = stringSetPreferencesKey("selected_satellites")
        val SELECTED_LEAGUES = stringSetPreferencesKey("selected_leagues")
        val FAVORITE_CLUBS = stringSetPreferencesKey("favorite_clubs")
        val EPG_MEDIA_FILTER = stringPreferencesKey("epg_media_filter")
        val CUSTOM_EPG_URL = stringPreferencesKey("custom_epg_url")
        val TMDB_API_KEY = stringPreferencesKey("tmdb_api_key")
        val PRAYER_CITY = stringPreferencesKey("prayer_city")
        val USER_NAME = stringPreferencesKey("user_name")
        // 10 Visible Elements Flags
        val SHOW_PRAYER = booleanPreferencesKey("vis_prayer")
        val SHOW_WEATHER = booleanPreferencesKey("vis_weather")
        val SHOW_DATE = booleanPreferencesKey("vis_date")
        val SHOW_CLOCK = booleanPreferencesKey("vis_clock")
        val USE_12H_CLOCK = booleanPreferencesKey("vis_clock_12h")
        val SHOW_NET_USB = booleanPreferencesKey("vis_net_usb")
        val SHOW_DHIKR = booleanPreferencesKey("vis_dhikr")
        val AUTO_SCROLL = booleanPreferencesKey("vis_auto_scroll")
        val PRAYER_ALERT = booleanPreferencesKey("vis_prayer_alert")
        val PRAYER_SOUND = booleanPreferencesKey("vis_prayer_sound")
        // Bindings & Apps
        val BOUND_DVB = stringPreferencesKey("bound_dvb_pkg")
        val BOUND_IPTV = stringPreferencesKey("bound_iptv_pkg")
        val BOUND_VOD = stringPreferencesKey("bound_vod_pkg")
        val BOUND_USB = stringPreferencesKey("bound_usb_pkg")
        val AUTO_BOOT_DVB = booleanPreferencesKey("auto_boot_dvb")
        val FAVORITES_ORDERED = stringPreferencesKey("favorites_ordered")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val settingsFlow: Flow<StbLauncherSettings> = context.stbDataStore.data.map { prefs ->
        val defaultLang = if (Locale.getDefault().language == "en") AppLanguage.ENGLISH else AppLanguage.ARABIC
        val language = when (prefs[Keys.LANGUAGE_CODE]) {
            AppLanguage.ENGLISH.code -> AppLanguage.ENGLISH
            AppLanguage.ARABIC.code -> AppLanguage.ARABIC
            else -> defaultLang
        }

        val favorites = prefs[Keys.FAVORITES_ORDERED]
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

        val sats = prefs[Keys.SELECTED_SATELLITES]
            ?.mapNotNull { SatelliteOption.fromId(it) }?.toSet()?.takeIf { it.isNotEmpty() }
            ?: SatelliteOption.DEFAULT_SET

        val leagues = prefs[Keys.SELECTED_LEAGUES]
            ?.mapNotNull { FootballLeague.fromId(it) }?.toSet()?.takeIf { it.isNotEmpty() }
            ?: FootballLeague.DEFAULT_SET

        val vis = VisibleElementsConfig(
            showPrayer = prefs[Keys.SHOW_PRAYER] ?: true,
            showWeather = prefs[Keys.SHOW_WEATHER] ?: true,
            showDate = prefs[Keys.SHOW_DATE] ?: true,
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            use12HourClock = prefs[Keys.USE_12H_CLOCK] ?: false,
            showNetworkAndUsb = prefs[Keys.SHOW_NET_USB] ?: true,
            showDhikr = prefs[Keys.SHOW_DHIKR] ?: true,
            autoScrollCards = prefs[Keys.AUTO_SCROLL] ?: true,
            prayerAlertOverlay = prefs[Keys.PRAYER_ALERT] ?: true,
            prayerAlertSound = prefs[Keys.PRAYER_SOUND] ?: true
        )

        StbLauncherSettings(
            themeStyle = LauncherThemeStyle.fromId(prefs[Keys.THEME_STYLE]),
            guideStyle = EpgGuideStyle.fromId(prefs[Keys.GUIDE_STYLE]),
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            colorPreset = LauncherColorPreset.fromId(prefs[Keys.COLOR_PRESET]),
            fontChoice = LauncherFontChoice.fromId(prefs[Keys.FONT_CHOICE]),
            selectedSatellites = sats,
            selectedLeagues = leagues,
            favoriteClubIds = prefs[Keys.FAVORITE_CLUBS] ?: setOf("ahly", "fateh", "hilal"),
            epgMediaFilter = EpgMediaType.fromId(prefs[Keys.EPG_MEDIA_FILTER]),
            customEpgXmlUrl = prefs[Keys.CUSTOM_EPG_URL] ?: "",
            tmdbApiKey = prefs[Keys.TMDB_API_KEY] ?: "",
            prayerCity = PrayerCity.fromId(prefs[Keys.PRAYER_CITY]),
            userName = prefs[Keys.USER_NAME] ?: "كارلا الشقية",
            visibleElements = vis,
            boundDvbPackage = prefs[Keys.BOUND_DVB]?.takeIf { it.isNotBlank() },
            boundIptvPackage = prefs[Keys.BOUND_IPTV]?.takeIf { it.isNotBlank() },
            boundVodPackage = prefs[Keys.BOUND_VOD]?.takeIf { it.isNotBlank() },
            boundUsbPackage = prefs[Keys.BOUND_USB]?.takeIf { it.isNotBlank() },
            autoBootToDvb = prefs[Keys.AUTO_BOOT_DVB] ?: false,
            favoritePackages = favorites,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            wallpaperPreset = WallpaperPreset.fromId(prefs[Keys.WALLPAPER_PRESET]),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeIf { it.isNotBlank() },
            language = language
        )
    }

    suspend fun setThemeStyle(style: LauncherThemeStyle) { context.stbDataStore.edit { it[Keys.THEME_STYLE] = style.id } }
    suspend fun setGuideStyle(style: EpgGuideStyle) { context.stbDataStore.edit { it[Keys.GUIDE_STYLE] = style.id } }
    suspend fun setReduceMotion(reduce: Boolean) { context.stbDataStore.edit { it[Keys.REDUCE_MOTION] = reduce } }
    suspend fun setColorPreset(preset: LauncherColorPreset) { context.stbDataStore.edit { it[Keys.COLOR_PRESET] = preset.id } }
    suspend fun setFontChoice(font: LauncherFontChoice) { context.stbDataStore.edit { it[Keys.FONT_CHOICE] = font.id } }
    suspend fun setUserName(name: String) { context.stbDataStore.edit { it[Keys.USER_NAME] = name.trim() } }
    suspend fun setPrayerCity(city: PrayerCity) { context.stbDataStore.edit { it[Keys.PRAYER_CITY] = city.id } }

    suspend fun updateVisibleElements(transform: (VisibleElementsConfig) -> VisibleElementsConfig) {
        context.stbDataStore.edit { prefs ->
            val current = VisibleElementsConfig(
                showPrayer = prefs[Keys.SHOW_PRAYER] ?: true,
                showWeather = prefs[Keys.SHOW_WEATHER] ?: true,
                showDate = prefs[Keys.SHOW_DATE] ?: true,
                showClock = prefs[Keys.SHOW_CLOCK] ?: true,
                use12HourClock = prefs[Keys.USE_12H_CLOCK] ?: false,
                showNetworkAndUsb = prefs[Keys.SHOW_NET_USB] ?: true,
                showDhikr = prefs[Keys.SHOW_DHIKR] ?: true,
                autoScrollCards = prefs[Keys.AUTO_SCROLL] ?: true,
                prayerAlertOverlay = prefs[Keys.PRAYER_ALERT] ?: true,
                prayerAlertSound = prefs[Keys.PRAYER_SOUND] ?: true
            )
            val next = transform(current)
            prefs[Keys.SHOW_PRAYER] = next.showPrayer
            prefs[Keys.SHOW_WEATHER] = next.showWeather
            prefs[Keys.SHOW_DATE] = next.showDate
            prefs[Keys.SHOW_CLOCK] = next.showClock
            prefs[Keys.USE_12H_CLOCK] = next.use12HourClock
            prefs[Keys.SHOW_NET_USB] = next.showNetworkAndUsb
            prefs[Keys.SHOW_DHIKR] = next.showDhikr
            prefs[Keys.AUTO_SCROLL] = next.autoScrollCards
            prefs[Keys.PRAYER_ALERT] = next.prayerAlertOverlay
            prefs[Keys.PRAYER_SOUND] = next.prayerAlertSound
        }
    }

    suspend fun toggleSatellite(satellite: SatelliteOption) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.SELECTED_SATELLITES]?.mapNotNull { SatelliteOption.fromId(it) }?.toMutableSet()
                ?: SatelliteOption.DEFAULT_SET.toMutableSet()
            if (current.contains(satellite) && current.size > 1) current.remove(satellite) else current.add(satellite)
            prefs[Keys.SELECTED_SATELLITES] = current.map { it.id }.toSet()
        }
    }

    suspend fun toggleLeague(league: FootballLeague) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.SELECTED_LEAGUES]?.mapNotNull { FootballLeague.fromId(it) }?.toMutableSet()
                ?: FootballLeague.DEFAULT_SET.toMutableSet()
            if (current.contains(league) && current.size > 1) current.remove(league) else current.add(league)
            prefs[Keys.SELECTED_LEAGUES] = current.map { it.id }.toSet()
        }
    }

    suspend fun toggleFavoriteClub(clubId: String) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CLUBS]?.toMutableSet() ?: mutableSetOf("ahly", "fateh", "hilal")
            if (current.contains(clubId)) current.remove(clubId) else current.add(clubId)
            prefs[Keys.FAVORITE_CLUBS] = current
        }
    }

    suspend fun setEpgMediaFilter(filter: EpgMediaType) { context.stbDataStore.edit { it[Keys.EPG_MEDIA_FILTER] = filter.id } }
    suspend fun setCustomEpgUrl(url: String) { context.stbDataStore.edit { it[Keys.CUSTOM_EPG_URL] = url.trim() } }
    suspend fun setTmdbApiKey(key: String) { context.stbDataStore.edit { it[Keys.TMDB_API_KEY] = key.trim() } }

    suspend fun bindHubRole(role: StbHubRole, packageName: String) {
        context.stbDataStore.edit { prefs ->
            when (role) {
                StbHubRole.DVB -> prefs[Keys.BOUND_DVB] = packageName
                StbHubRole.IPTV -> prefs[Keys.BOUND_IPTV] = packageName
                StbHubRole.VOD -> prefs[Keys.BOUND_VOD] = packageName
                StbHubRole.USB -> prefs[Keys.BOUND_USB] = packageName
            }
        }
    }

    suspend fun setAutoBootToDvb(enabled: Boolean) { context.stbDataStore.edit { it[Keys.AUTO_BOOT_DVB] = enabled } }

    suspend fun toggleFavorite(packageName: String) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_ORDERED]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toMutableList() ?: mutableListOf()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefs[Keys.FAVORITES_ORDERED] = current.joinToString(",")
        }
    }

    suspend fun moveFavorite(packageName: String, delta: Int) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_ORDERED]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toMutableList() ?: return@edit
            val idx = current.indexOf(packageName)
            val target = idx + delta
            if (idx >= 0 && target in current.indices) {
                val item = current.removeAt(idx)
                current.add(target, item)
                prefs[Keys.FAVORITES_ORDERED] = current.joinToString(",")
            }
        }
    }

    suspend fun seedFavoritesIfEmpty(initialPackages: List<String>) {
        context.stbDataStore.edit { prefs ->
            if (!prefs.contains(Keys.FAVORITES_ORDERED) && initialPackages.isNotEmpty()) {
                prefs[Keys.FAVORITES_ORDERED] = initialPackages.joinToString(",")
            }
        }
    }

    suspend fun hideApp(packageName: String) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            current.add(packageName)
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun unhideApp(packageName: String) {
        context.stbDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            current.remove(packageName)
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun unhideAllApps() { context.stbDataStore.edit { it[Keys.HIDDEN_PACKAGES] = emptySet() } }
    suspend fun setWallpaperPreset(preset: WallpaperPreset) { context.stbDataStore.edit { it[Keys.WALLPAPER_PRESET] = preset.id; it.remove(Keys.CUSTOM_WALLPAPER_PATH) } }
    suspend fun setCustomWallpaperPath(path: String?) { context.stbDataStore.edit { if (path.isNullOrBlank()) it.remove(Keys.CUSTOM_WALLPAPER_PATH) else it[Keys.CUSTOM_WALLPAPER_PATH] = path } }
    suspend fun setLanguage(language: AppLanguage) { context.stbDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code } }
}
