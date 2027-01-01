package com.starnet6000.launcher.model

import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class LauncherThemeStyle(val id: String) {
    TICKET("ticket"),
    THEATER("theater"),
    PAPER_CUT("papercut"),
    STADIUM("stadium"),
    KIOSK("kiosk"),
    STREET_SIGNS("street_signs"),
    CINEMA_REEL("cinema_reel"),
    RAMADAN("ramadan"),
    ARCH("arch"),
    SIMPLE("simple"),
    WHEEL("wheel"),
    RETRO_TV("retro_tv");

    companion object {
        fun fromId(id: String?): LauncherThemeStyle =
            entries.firstOrNull { it.id == id } ?: STADIUM
    }
}

enum class EpgGuideStyle(val id: String) {
    POSTERS("posters"),
    MOVIE_COLOR("movie_color"),
    CURTAIN("curtain"),
    TIMELINE_GRID("timeline_grid");

    companion object {
        fun fromId(id: String?): EpgGuideStyle =
            entries.firstOrNull { it.id == id } ?: POSTERS
    }
}

enum class LauncherColorPreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val bgColor: Color,
    val cardColor: Color,
    val borderColor: Color,
    val focusColor: Color
) {
    PETROL("petrol", "بترولي", "Petrol", Color(0xFF0264C8), Color(0xFF0379D8), Color(0xFF38BDF8), Color(0xFFFDE047)),
    NAVY("navy", "كحلي", "Navy", Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF60A5FA), Color(0xFFFFFFFF)),
    GREEN("green", "أخضر", "Green", Color(0xFF065F46), Color(0xFF047857), Color(0xFF34D399), Color(0xFFFDE047)),
    LIGHT("light", "فاتح", "Sky Light", Color(0xFF0284C7), Color(0xFF0EA5E9), Color(0xFFBAE6FD), Color(0xFFFFFFFF)),
    CUSTOM("custom", "ألواني", "Custom", Color(0xFF4C1D95), Color(0xFF6D28D9), Color(0xFFF472B6), Color(0xFFFDE047));

    companion object {
        fun fromId(id: String?): LauncherColorPreset =
            entries.firstOrNull { it.id == id } ?: PETROL
    }
}

enum class LauncherFontChoice(val id: String, val displayName: String) {
    IBM_PLEX("ibm_plex", "IBM Plex"),
    CAIRO("cairo", "Cairo"),
    TAJAWAL("tajawal", "Tajawal"),
    ALMARAI("almarai", "Almarai"),
    CHANGA("changa", "Changa"),
    EL_MESSIRI("el_messiri", "El Messiri");

    companion object {
        fun fromId(id: String?): LauncherFontChoice =
            entries.firstOrNull { it.id == id } ?: TAJAWAL
    }
}

/** Exact 11 Satellites from user's receiver screenshot */
enum class SatelliteOption(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val orbitalPos: String,
    val sampleChannels: String,
    val defaultEpgUrl: String
) {
    HOTBIRD("hotbird", "هوت بيرد", "Hotbird", "13°E", "HBO2 HD • Canal+ • Sky Cinema IT • Rai", "https://epgshare01.online/epgshare01/epg_ripper_PL1.xml.gz"),
    EUTELSAT("eutelsat", "يوتلسات", "Eutelsat", "16°E", "Arena Sport • Nova Cinema • Pink", "https://epgshare01.online/epgshare01/epg_ripper_GR1.xml.gz"),
    TURKSAT("turksat", "تركسات", "Turksat", "42°E", "TRT 1 • ATV HD • Star TV • Show TV", "https://epgshare01.online/epgshare01/epg_ripper_TR1.xml.gz"),
    AMOS("amos", "اموس", "Amos", "4°W", "YES Movies Action/Drama • Sport 5 HD", "https://epgshare01.online/epgshare01/epg_ripper_IL1.xml.gz"),
    BULGARIASAT("bulgariasat", "بلغاريا سات", "BulgariaSat", "1.9°E", "Diema Sport • Arena • Max Sport", "https://epgshare01.online/epgshare01/epg_ripper_BG1.xml.gz"),
    HISPASAT("hispasat", "هسباسات", "Hispasat", "30°W", "Sport TV PT • TVCine • Eleven PT", "https://epgshare01.online/epgshare01/epg_ripper_PT1.xml.gz"),
    ASTRA("astra", "استرا", "Astra", "19.2°E", "Sky Cinema DE • Canal+ FR • Movistar+", "https://epgshare01.online/epgshare01/epg_ripper_DE1.xml.gz"),
    BADR("badr", "بدر", "Badr", "26°E", "MBC 2 • SSC • Thmanyah HD • Rotana", "https://epgshare01.online/epgshare01/epg_ripper_SA1.xml.gz"),
    HELLASSAT("hellassat", "هيلاسات", "HellasSat", "39°E", "Bulsatcom • Telekom • Diema", "https://epgshare01.online/epgshare01/epg_ripper_RO1.xml.gz"),
    NILESAT("nilesat", "نايل سات", "Nilesat", "7°W", "Osntv Movies • MBC 2 • ON Time • DMC", "https://epgshare01.online/epgshare01/epg_ripper_EG1.xml.gz"),
    THOR("thor", "تور", "Thor", "0.8°W", "Digi Sport • HBO HU • Focus Sat", "https://epgshare01.online/epgshare01/epg_ripper_HU1.xml.gz");

    companion object {
        val DEFAULT_SET = setOf(NILESAT, BADR)
        fun fromId(id: String): SatelliteOption? = entries.firstOrNull { it.id == id }
    }
}

/** Exact 13 Leagues & Tournaments from user's TV photos */
enum class FootballLeague(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val espnSlug: String,
    val defaultBroadcastChannel: String,
    val defaultSatAr: String,
    val accentColor: Color
) {
    EGYPTIAN_PREMIER("egy", "الدوري المصري", "Egyptian League", "مصر", "egy.1", "ON Time Sports 1", "نايل سات", Color(0xFFDC2626)),
    EGYPT_CUP("egy_cup", "كأس مصر", "Egypt Cup", "مصر", "egy.cup", "ON Time Sports 1", "نايل سات", Color(0xFFB91C1C)),
    EGYPT_LEAGUE_CUP("egy_lcup", "كأس الرابطة المصرية", "Egypt League Cup", "مصر", "egy.1", "ON Time Sports 2", "نايل سات", Color(0xFFCA8A04)),
    UEFA_CHAMPIONS("ucl", "دوري أبطال أوروبا", "UEFA Champions League", "أوروبا", "uefa.champions", "beIN Sports 1 HD", "سهيل سات", Color(0xFF1D4ED8)),
    PREMIER_LEAGUE("epl", "الدوري الإنجليزي", "Premier League", "إنجلترا", "eng.1", "beIN Sports 1 HD", "سهيل سات", Color(0xFF7E22CE)),
    LA_LIGA("laliga", "الدوري الإسباني", "La Liga", "إسبانيا", "esp.1", "beIN Sports 3 HD", "سهيل سات", Color(0xFFEA580C)),
    SERIE_A("seriea", "الدوري الإيطالي", "Serie A", "إيطاليا", "ita.1", "AD Sports 1 HD", "نايل سات", Color(0xFF0284C7)),
    BUNDESLIGA("bundes", "الدوري الألماني", "Bundesliga", "ألمانيا", "ger.1", "beIN Sports 5 HD", "سهيل سات", Color(0xFFB91C1C)),
    LIGUE_1("ligue1", "الدوري الفرنسي", "Ligue 1", "فرنسا", "fra.1", "beIN Sports 4 HD", "سهيل سات", Color(0xFF2563EB)),
    SAUDI_PRO("ksa", "الدوري السعودي", "Saudi Pro League", "السعودية", "ksa.1", "Thmanyah 3 HD", "بدر", Color(0xFF16A34A)),
    CAF_CHAMPIONS("caf", "دوري أبطال أفريقيا", "CAF Champions League", "أفريقيا", "caf.champions", "beIN Sports 6 HD", "سهيل سات", Color(0xFFCA8A04)),
    AFC_CHAMPIONS("afc", "دوري أبطال آسيا للنخبة", "AFC Champions Elite", "آسيا", "afc.champions", "beIN Sports AFC", "بدر", Color(0xFF0D9488)),
    EUROPA_LEAGUE("uel", "الدوري الأوروبي", "UEFA Europa League", "أوروبا", "uefa.europa", "beIN Sports 2 HD", "سهيل سات", Color(0xFFEA580C));

    companion object {
        val DEFAULT_SET = setOf(
            EGYPTIAN_PREMIER, EGYPT_CUP, EGYPT_LEAGUE_CUP, UEFA_CHAMPIONS,
            PREMIER_LEAGUE, LA_LIGA, SERIE_A, BUNDESLIGA, LIGUE_1, SAUDI_PRO, CAF_CHAMPIONS, EUROPA_LEAGUE
        )
        fun fromId(id: String): FootballLeague? = entries.firstOrNull { it.id == id }
    }
}

data class FavoriteClub(
    val id: String,
    val league: FootballLeague,
    val nameAr: String,
    val nameEn: String,
    val logoUrl: String,
    val primaryColor: Color
)

enum class EpgMediaType(val id: String) {
    ALL("all"),
    MOVIE("movie"),
    SERIES("series"),
    SHOW("show");

    companion object {
        fun fromId(id: String?): EpgMediaType =
            entries.firstOrNull { it.id == id } ?: ALL
    }
}

enum class PrayerCity(
    val id: String,
    val nameAr: String,
    val shortAr: String,
    val nameEn: String,
    val lat: Double,
    val lng: Double,
    val utcOffsetHours: Double
) {
    FAYED("fayed", "فايد، مصر", "فايد", "Fayed, Egypt", 30.3250, 32.3010, 2.0),
    CAIRO("cairo", "القاهرة، مصر", "القاهرة", "Cairo, Egypt", 30.0444, 31.2357, 2.0),
    ALEXANDRIA("alex", "الإسكندرية، مصر", "الإسكندرية", "Alexandria", 31.2001, 29.9187, 2.0),
    RIYADH("riyadh", "الرياض، السعودية", "الرياض", "Riyadh", 24.7136, 46.6753, 3.0),
    JEDDAH("jeddah", "جدة، السعودية", "جدة", "Jeddah", 21.4858, 39.1925, 3.0),
    DUBAI("dubai", "دبي، الإمارات", "دبي", "Dubai", 25.2048, 55.2708, 4.0),
    DAMASCUS("damascus", "دمشق، سوريا", "دمشق", "Damascus", 33.5138, 36.2765, 3.0),
    AMMAN("amman", "عمّان، الأردن", "عمّان", "Amman", 31.9454, 35.9284, 3.0),
    BAGHDAD("baghdad", "بغداد، العراق", "بغداد", "Baghdad", 33.3152, 44.3661, 3.0),
    CASABLANCA("casablanca", "الدار البيضاء، المغرب", "الدار البيضاء", "Casablanca", 33.5731, -7.5898, 1.0);

    companion object {
        fun fromId(id: String?): PrayerCity =
            entries.firstOrNull { it.id == id } ?: FAYED
    }
}

data class PrayerScheduleInfo(
    val nextPrayerNameAr: String = "العصر",
    val nextPrayerNameEn: String = "Asr",
    val nextPrayerTime: String = "14:42",
    val countdownToNext: String = "0:23:00",
    val maghribTime: String = "17:04",
    val countdownToMaghrib: String = "1:21:45"
)

data class WeatherInfo(
    val temperatureC: Int = 18,
    val isLive: Boolean = false
)

data class VisibleElementsConfig(
    val showPrayer: Boolean = true,
    val showWeather: Boolean = true,
    val showDate: Boolean = true,
    val showClock: Boolean = true,
    val use12HourClock: Boolean = false,
    val showNetworkAndUsb: Boolean = true,
    val showDhikr: Boolean = true,
    val autoScrollCards: Boolean = true,
    val prayerAlertOverlay: Boolean = true,
    val prayerAlertSound: Boolean = true
)

data class MovieGuideItem(
    val id: String,
    val title: String,
    val mediaType: EpgMediaType,
    val metaAr: String,
    val metaEn: String,
    val plotAr: String,
    val time: String,
    val endTime: String,
    val statusAr: String,
    val isLiveNow: Boolean,
    val channel: String,
    val satelliteOption: SatelliteOption,
    val satellite: String,
    val tag: String,
    val posterUrl: String?,
    val colorStart: Color,
    val colorEnd: Color
)

data class MatchItem(
    val id: String,
    val leagueOption: FootballLeague,
    val homeClubId: String,
    val awayClubId: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogoUrl: String?,
    val awayLogoUrl: String?,
    val scoreOrTime: String,
    val flipLeft: String,
    val flipRight: String,
    val statusLabel: String,
    val league: String,
    val channel: String,
    val satelliteAr: String,
    val homeColor: Color,
    val awayColor: Color
)

data class RadioStation(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val categoryAr: String,
    val streamUrl: String
)

/** Exact 10 sidebar items from user's real TV screenshots */
enum class SidebarAction {
    EPG,
    CHANNELS,
    SATELLITES,
    SERVERS,
    FILES,
    DVB,
    RADIO,
    APPS,
    ANDROID_SETTINGS,
    SETTINGS
}

enum class StbCategory {
    ALL,
    STB_IPTV,
    VOD,
    TOOLS
}

enum class StbHubRole {
    DVB,
    IPTV,
    VOD,
    USB
}

enum class AppLanguage(val code: String) {
    ARABIC("ar"),
    ENGLISH("en")
}

enum class WallpaperPreset(
    val id: String,
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color
) {
    STARNET_ROYAL("starnet_royal", Color(0xFF060A16), Color(0xFF0D152B), Color(0xFF05070E), Color(0xFFF59E0B), Color(0xFF0EA5E9)),
    CINEMA("cinema", Color(0xFF09070D), Color(0xFF190E1D), Color(0xFF05050A), Color(0xFFF43F5E), Color(0xFFF59E0B)),
    EMERALD("emerald", Color(0xFF04120F), Color(0xFF09221E), Color(0xFF04090B), Color(0xFF10B981), Color(0xFF06B6D4)),
    AMOLED("amoled", Color(0xFF020305), Color(0xFF05070C), Color(0xFF000000), Color(0xFF64748B), Color(0xFF334155));

    companion object {
        fun fromId(id: String?): WallpaperPreset =
            entries.firstOrNull { it.id == id } ?: STARNET_ROYAL
    }
}

enum class NetworkType {
    ETHERNET,
    WIFI,
    OTHER,
    OFFLINE
}

data class StbHardwareInfo(
    val deviceModel: String = "StarNet Twin 6000 Combo AI",
    val socLabel: String = "Amlogic S905X5M",
    val androidVersion: String = "14",
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 4096L,
    val storageFreeGb: Float = 0f,
    val storageTotalGb: Float = 64f,
    val usbMounted: Boolean = false,
    val networkType: NetworkType = NetworkType.OFFLINE,
    val ipAddress: String = ""
)

data class AppItem(
    val packageName: String,
    val label: String,
    val category: StbCategory,
    val isLeanback: Boolean,
    val isSystemApp: Boolean,
    val banner: ImageBitmap?,
    val icon: ImageBitmap?,
    val accentColor: Color,
    val launchIntent: Intent
)

data class StbLauncherSettings(
    val themeStyle: LauncherThemeStyle = LauncherThemeStyle.STADIUM,
    val guideStyle: EpgGuideStyle = EpgGuideStyle.POSTERS,
    val reduceMotion: Boolean = false,
    val colorPreset: LauncherColorPreset = LauncherColorPreset.PETROL,
    val fontChoice: LauncherFontChoice = LauncherFontChoice.TAJAWAL,
    val selectedSatellites: Set<SatelliteOption> = SatelliteOption.DEFAULT_SET,
    val selectedLeagues: Set<FootballLeague> = FootballLeague.DEFAULT_SET,
    val favoriteClubIds: Set<String> = setOf("ahly", "fateh", "hilal"),
    val epgMediaFilter: EpgMediaType = EpgMediaType.ALL,
    val customEpgXmlUrl: String = "",
    val tmdbApiKey: String = "",
    val prayerCity: PrayerCity = PrayerCity.FAYED,
    val userName: String = "كارلا الشقية",
    val visibleElements: VisibleElementsConfig = VisibleElementsConfig(),
    val boundDvbPackage: String? = null,
    val boundIptvPackage: String? = null,
    val boundVodPackage: String? = null,
    val boundUsbPackage: String? = null,
    val autoBootToDvb: Boolean = false,
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.STARNET_ROYAL,
    val customWallpaperPath: String? = null,
    val language: AppLanguage = AppLanguage.ARABIC
) {
    val is24HourClock: Boolean get() = !visibleElements.use12HourClock
    val prayerAlertEnabled: Boolean get() = visibleElements.prayerAlertOverlay
}
