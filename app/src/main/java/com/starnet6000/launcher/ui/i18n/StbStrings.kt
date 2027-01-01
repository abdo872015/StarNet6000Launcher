package com.starnet6000.launcher.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.SatelliteOption
import com.starnet6000.launcher.model.SidebarAction
import com.starnet6000.launcher.model.StbCategory
import com.starnet6000.launcher.model.StbHubRole

data class StbStrings(
    val greetingPrefix: String,
    val usbConnectedTop: String,
    val usbLabelTop: String,
    val internetLabelTop: String,
    val connectedWord: String,
    val liveChannelFullscreenHint: String,
    val liveTunerLabel: String,
    val radioTitle: String,
    val radioSub: String,
    val radioNowPlaying: (String) -> String,
    val radioStopped: String,
    val radioBuffering: String,
    val stopRadio: String,
    val matchesTitle: String,
    val guideAllChannelsTitle: String,
    val nowShowingHeader: String,
    val laterHeader: String,
    val chooseSatelliteBtn: String,
    val changeGuideStyleBtn: String,
    val themeSection: String,
    val reduceMotionLabel: String,
    val prayerSection: String,
    val maghribCountdownLabel: String,
    val ramadanAlertHint: String,
    val ticketTimeLabel: String,
    val theaterTonightBadge: String,
    val wheelCenterLabel: String,
    val moveAppEarlier: String,
    val moveAppLater: String,
    // 10 Sidebar items matching TV screenshots
    val sideEpg: String,
    val sideChannels: String,
    val sideSatellites: String,
    val sideServers: String,
    val sideFiles: String,
    val sideDvb: String,
    val sideRadio: String,
    val sideApps: String,
    val sideAndroid: String,
    val sideSettings: String,
    // 12 Theme Names matching TV screenshot 5
    val themeTicket: String,
    val themeTheater: String,
    val themePaperCut: String,
    val themeStadium: String,
    val themeKiosk: String,
    val themeStreetSigns: String,
    val themeCinemaReel: String,
    val themeRamadan: String,
    val themeArch: String,
    val themeSimple: String,
    val themeWheel: String,
    val themeRetroTv: String,
    // 4 Guide Styles matching TV screenshot 6
    val guidePosters: String,
    val guideMovieColor: String,
    val guideCurtain: String,
    val guideTimeline: String,
    // 10 Settings Navigation Items matching TV screenshots 4-14
    val navNameLocation: String,
    val navScreenStyle: String,
    val navGuideStyle: String,
    val navColors: String,
    val navSatellites: String,
    val navTeamsLeagues: String,
    val navVisibleElements: String,
    val navFavorites: String,
    val navFontLang: String,
    val navAndroidSettings: String,
    val navStockReceiver: String,
    // Settings page strings
    val nameLabel: String,
    val saveBtn: String,
    val clearNameBtn: String,
    val spaceKey: String,
    val backspaceKey: String,
    val locationLabel: String,
    val colorPresetsTitle: String,
    val satellitesPageSub: (Int, Int) -> String,
    val syncEpgNow: String,
    val syncingLabel: String,
    val epgFilterAll: String,
    val epgFilterMovies: String,
    val epgFilterSeries: String,
    val epgFilterShows: String,
    val customEpgUrlHint: String,
    val tmdbKeyHint: String,
    val teamsLeaguesHint: String,
    val syncMatchesNow: String,
    val enabledBadge: String,
    val disabledBadge: String,
    val favoritesPinnedHeader: String,
    val remainingAppsHeader: String,
    val fontSampleText: String,
    // Visible Elements 10 Labels
    val visPrayer: String,
    val visWeather: String,
    val visDate: String,
    val visClock: String,
    val visClock12: String,
    val visNetUsb: String,
    val visDhikr: String,
    val visAutoScroll: String,
    val visPrayerAlert: String,
    val visPrayerSound: String,
    // Hardware & Misc
    val usbMounted: String,
    val lanConnected: String,
    val wifiConnected: String,
    val offline: String,
    val dvbTitle: String,
    val iptvTitle: String,
    val vodTitle: String,
    val usbTitle: String,
    val freeStorageLabel: (Float, Float) -> String,
    val catAll: String,
    val catStbIptv: String,
    val catVod: String,
    val catTools: String,
    val searchPlaceholder: String,
    val voiceSearch: String,
    val noSearchResults: String,
    val openApp: String,
    val bindAsDvb: String,
    val bindAsIptv: String,
    val bindAsVod: String,
    val bindAsUsb: String,
    val pinToDock: String,
    val removeFromDock: String,
    val hideApp: String,
    val appInfo: String,
    val uninstallApp: String,
    val close: String,
    val hwInfoTitle: String,
    val hwInfoSub: String,
    val hwCpu: String,
    val hwOs: String,
    val hwRam: String,
    val hwStorage: String,
    val hwTuner: String,
    val hwNetwork: String,
    val boostRamButton: String,
    val boostRamResult: (Long) -> String,
    val settingsTitle: String,
    val autoBootDvbToggle: String,
    val languageSection: String,
    val fontSection: String,
    val arabicOption: String,
    val englishOption: String,
    val autoBootBanner: (Int, String) -> String,
    val cancelAutoBoot: String,
    val loadingApps: String,
    val notBoundToast: String,
    val customWallpaperError: String,
    val voiceNotAvailable: String
) {
    fun satelliteName(sat: SatelliteOption, lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) sat.nameAr else sat.nameEn

    fun leagueName(league: FootballLeague, lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) league.nameAr else league.nameEn

    fun epgTypeLabel(type: EpgMediaType): String = when (type) {
        EpgMediaType.ALL -> epgFilterAll
        EpgMediaType.MOVIE -> epgFilterMovies
        EpgMediaType.SERIES -> epgFilterSeries
        EpgMediaType.SHOW -> epgFilterShows
    }

    fun guideStyleLabel(style: EpgGuideStyle): String = when (style) {
        EpgGuideStyle.POSTERS -> guidePosters
        EpgGuideStyle.MOVIE_COLOR -> guideMovieColor
        EpgGuideStyle.CURTAIN -> guideCurtain
        EpgGuideStyle.TIMELINE_GRID -> guideTimeline
    }

    fun themeLabel(style: LauncherThemeStyle): String = when (style) {
        LauncherThemeStyle.TICKET -> themeTicket
        LauncherThemeStyle.THEATER -> themeTheater
        LauncherThemeStyle.PAPER_CUT -> themePaperCut
        LauncherThemeStyle.STADIUM -> themeStadium
        LauncherThemeStyle.KIOSK -> themeKiosk
        LauncherThemeStyle.STREET_SIGNS -> themeStreetSigns
        LauncherThemeStyle.CINEMA_REEL -> themeCinemaReel
        LauncherThemeStyle.RAMADAN -> themeRamadan
        LauncherThemeStyle.ARCH -> themeArch
        LauncherThemeStyle.SIMPLE -> themeSimple
        LauncherThemeStyle.WHEEL -> themeWheel
        LauncherThemeStyle.RETRO_TV -> themeRetroTv
    }

    fun sidebarLabel(action: SidebarAction): String = when (action) {
        SidebarAction.EPG -> sideEpg
        SidebarAction.CHANNELS -> sideChannels
        SidebarAction.SATELLITES -> sideSatellites
        SidebarAction.SERVERS -> sideServers
        SidebarAction.FILES -> sideFiles
        SidebarAction.DVB -> sideDvb
        SidebarAction.RADIO -> sideRadio
        SidebarAction.APPS -> sideApps
        SidebarAction.ANDROID_SETTINGS -> sideAndroid
        SidebarAction.SETTINGS -> sideSettings
    }

    fun cityLabel(city: PrayerCity, lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) city.nameAr else city.nameEn

    fun cityShort(city: PrayerCity, lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) city.shortAr else city.nameEn

    fun categoryLabel(category: StbCategory): String = when (category) {
        StbCategory.ALL -> catAll
        StbCategory.STB_IPTV -> catStbIptv
        StbCategory.VOD -> catVod
        StbCategory.TOOLS -> catTools
    }

    fun roleLabel(role: StbHubRole): String = when (role) {
        StbHubRole.DVB -> dvbTitle
        StbHubRole.IPTV -> iptvTitle
        StbHubRole.VOD -> vodTitle
        StbHubRole.USB -> usbTitle
    }
}

val ArabicStbStrings = StbStrings(
    greetingPrefix = "مرحباً",
    usbConnectedTop = "موصولة",
    usbLabelTop = "فلاشة",
    internetLabelTop = "الإنترنت",
    connectedWord = "متصل",
    liveChannelFullscreenHint = "اضغط OK لفتح القناة ملء الشاشة",
    liveTunerLabel = "بث مباشر DVB-S2X / T2",
    radioTitle = "راديو الريسيفر (8 محطات)",
    radioSub = "استمع للراديو مباشرة من داخل اللانشر",
    radioNowPlaying = { name -> "يعمل الآن: $name" },
    radioStopped = "اختر محطة راديو لبدء البث",
    radioBuffering = "جارٍ الاتصال بالبث...",
    stopRadio = "إيقاف",
    matchesTitle = "مباريات اليوم والبطولات",
    guideAllChannelsTitle = "دليل كل القنوات",
    nowShowingHeader = "يُعرض الآن",
    laterHeader = "لاحقاً",
    chooseSatelliteBtn = "اختيار القمر",
    changeGuideStyleBtn = "شكل الدليل",
    themeSection = "شكل الشاشة (12 شكلاً)",
    reduceMotionLabel = "تخفيف الحركة — تفتح الشاشة مباشرة بلا حركات",
    prayerSection = "مواقيت الصلاة والطقس",
    maghribCountdownLabel = "باقي على أذان المغرب",
    ramadanAlertHint = "تنبيه صوتي ومرئي تلقائي حسب مدينتك",
    ticketTimeLabel = "الساعة",
    theaterTonightBadge = "عرض الليلة على المسرح",
    wheelCenterLabel = "دليل EPG",
    moveAppEarlier = "تحريك للأمام ⇄",
    moveAppLater = "تحريك للخلف ⇄",
    sideEpg = "الدليل",
    sideChannels = "القنوات",
    sideSatellites = "الأقمار",
    sideServers = "السيرفرات",
    sideFiles = "الملفات",
    sideDvb = "DVB",
    sideRadio = "راديو",
    sideApps = "التطبيقات",
    sideAndroid = "أندرويد",
    sideSettings = "الإعدادات",
    themeTicket = "التذكرة",
    themeTheater = "المسرح",
    themePaperCut = "الورق المقصوص",
    themeStadium = "الملعب",
    themeKiosk = "الكشك",
    themeStreetSigns = "لافتات الشارع",
    themeCinemaReel = "بكرة السينما",
    themeRamadan = "رمضان",
    themeArch = "القوس",
    themeSimple = "البسيط",
    themeWheel = "العجلة",
    themeRetroTv = "التلفزيون القديم",
    guidePosters = "البوسترات",
    guideMovieColor = "لون الفيلم",
    guideCurtain = "الستارة",
    guideTimeline = "الجدول",
    navNameLocation = "الاسم والمكان",
    navScreenStyle = "شكل الشاشة",
    navGuideStyle = "شكل الدليل",
    navColors = "الألوان",
    navSatellites = "أقمار الدليل والرياضة",
    navTeamsLeagues = "الفرق والدوريات",
    navVisibleElements = "العناصر الظاهرة",
    navFavorites = "المفضلة",
    navFontLang = "الخط واللغة",
    navAndroidSettings = "إعدادات أندرويد",
    navStockReceiver = "قائمة الريسيفر الأصلية",
    nameLabel = "الاسم",
    saveBtn = "حفظ",
    clearNameBtn = "مسح الاسم",
    spaceKey = "مسافة",
    backspaceKey = "مسح",
    locationLabel = "المكان (للطقس ومواقيت الصلاة)",
    colorPresetsTitle = "مجموعات ألوان جاهزة",
    satellitesPageSub = { sel, total -> "تظهر الأفلام وقنوات المباريات من الأقمار المحددة فقط ($sel من $total)" },
    syncEpgNow = "تحديث دليل EPG والبوسترات",
    syncingLabel = "جارٍ التحديث...",
    epgFilterAll = "الكل",
    epgFilterMovies = "أفلام",
    epgFilterSeries = "مسلسلات",
    epgFilterShows = "برامج",
    customEpgUrlHint = "رابط XMLTV EPG مخصص (.xml / .xml.gz)",
    tmdbKeyHint = "مفتاح TMDB API لبوسترات عربية إضافية (اختياري)",
    teamsLeaguesHint = "OK للاختيار. تظهر مباريات فرقك المفضلة أولاً في شكل «الملعب».",
    syncMatchesNow = "تحديث المباريات والشعارات",
    enabledBadge = "☑",
    disabledBadge = "☐",
    favoritesPinnedHeader = "المفضلة (اضغط لإزالة من الشريط)",
    remainingAppsHeader = "باقي التطبيقات (اضغط للإضافة للمفضلة)",
    fontSampleText = "أفلام الليلة على قنواتك",
    visPrayer = "الصلاة",
    visWeather = "الطقس",
    visDate = "التاريخ",
    visClock = "الساعة",
    visClock12 = "الساعة بنظام 12",
    visNetUsb = "الشبكة والفلاشة",
    visDhikr = "ذكر قصير أعلى الشاشة",
    visAutoScroll = "حركة الأفلام والمباريات تلقائياً",
    visPrayerAlert = "تنبيه وقت الصلاة",
    visPrayerSound = "صوت تنبيه الصلاة",
    usbMounted = "USB متصل",
    lanConnected = "LAN",
    wifiConnected = "Wi-Fi",
    offline = "غير متصل",
    dvbTitle = "القنوات الفضائية DVB",
    iptvTitle = "منصات IPTV والسيرفرات",
    vodTitle = "أفلام VOD",
    usbTitle = "ملفات USB",
    freeStorageLabel = { free, total -> String.format("حرة %.1f GB / %.0f GB", free, total) },
    catAll = "الكل",
    catStbIptv = "الدش و IPTV",
    catVod = "فيديو و VOD",
    catTools = "أدوات ونظام",
    searchPlaceholder = "ابحث عن تطبيق مثبّت...",
    voiceSearch = "بحث صوتي",
    noSearchResults = "لا توجد تطبيقات مطابقة.",
    openApp = "فتح التطبيق",
    bindAsDvb = "تعيين كتطبيق الدش (DVB-S2/T2)",
    bindAsIptv = "تعيين كتطبيق السيرفرات / IPTV",
    bindAsVod = "تعيين كتطبيق VOD الرئيسي",
    bindAsUsb = "تعيين كمدير ملفات USB",
    pinToDock = "تثبيت في المفضلة ★",
    removeFromDock = "إزالة من المفضلة ☆",
    hideApp = "إخفاء التطبيق",
    appInfo = "معلومات التطبيق",
    uninstallApp = "إلغاء التثبيت",
    close = "رجوع",
    hwInfoTitle = "StarNet Twin 6000 Combo AI",
    hwInfoSub = "تشخيص معالج Amlogic S905X5M والشبكة",
    hwCpu = "المعالج والرسوميات",
    hwOs = "نظام التشغيل",
    hwRam = "الذاكرة العشوائية RAM",
    hwStorage = "التخزين الداخلي",
    hwTuner = "تيونر الاستقبال",
    hwNetwork = "الشبكة وعنوان IP",
    boostRamButton = "تنظيف الرام وتحسين سرعة الرسيفر",
    boostRamResult = { mb -> if (mb > 0) "تم تحرير $mb MB من الرام" else "الذاكرة في أفضل حالة" },
    settingsTitle = "إعدادات اللانشر",
    autoBootDvbToggle = "التشغيل التلقائي على القنوات الفضائية (DVB)",
    languageSection = "اللغة",
    fontSection = "الخط",
    arabicOption = "العربية",
    englishOption = "English",
    autoBootBanner = { sec, appName -> "جارٍ فتح $appName خلال $sec ثوانٍ..." },
    cancelAutoBoot = "إلغاء (EXIT)",
    loadingApps = "جارٍ تحميل واجهة الرسيفر...",
    notBoundToast = "اختر التطبيق من «التطبيقات» واضغط مطولاً على OK لربطه",
    customWallpaperError = "تعذر فتح منتقي الصور على هذا الجهاز.",
    voiceNotAvailable = "البحث الصوتي غير متاح حالياً."
)

val EnglishStbStrings = ArabicStbStrings.copy(
    greetingPrefix = "Welcome",
    usbConnectedTop = "Connected",
    usbLabelTop = "USB",
    internetLabelTop = "Internet",
    connectedWord = "Online",
    liveChannelFullscreenHint = "Press OK for Fullscreen DVB",
    liveTunerLabel = "Live DVB-S2X / T2",
    radioTitle = "Built-in Radio (8 Stations)",
    radioSub = "Listen directly inside the launcher",
    radioNowPlaying = { name -> "Playing: $name" },
    radioStopped = "Select a station to start listening",
    radioBuffering = "Buffering...",
    stopRadio = "Stop",
    matchesTitle = "Today's Matches & Leagues",
    guideAllChannelsTitle = "All Channels EPG Guide",
    nowShowingHeader = "Now Showing",
    laterHeader = "Up Next",
    chooseSatelliteBtn = "Satellites",
    changeGuideStyleBtn = "Guide Style",
    themeSection = "Screen Style (12 Themes)",
    reduceMotionLabel = "Reduce Motion — open screens instantly",
    prayerSection = "Prayer Times & Weather",
    maghribCountdownLabel = "Time until Maghrib",
    ramadanAlertHint = "Automatic local prayer schedule",
    ticketTimeLabel = "Time",
    theaterTonightBadge = "Tonight on Stage",
    wheelCenterLabel = "EPG Guide",
    sideEpg = "Guide",
    sideChannels = "Channels",
    sideSatellites = "Satellites",
    sideServers = "Servers",
    sideFiles = "Files",
    sideDvb = "DVB",
    sideRadio = "Radio",
    sideApps = "Apps",
    sideAndroid = "Android",
    sideSettings = "Settings",
    themeTicket = "Ticket",
    themeTheater = "Theater",
    themePaperCut = "Paper Cut",
    themeStadium = "Stadium",
    themeKiosk = "Kiosk",
    themeStreetSigns = "Street Signs",
    themeCinemaReel = "Cinema Reel",
    themeRamadan = "Ramadan",
    themeArch = "Arch",
    themeSimple = "Minimal",
    themeWheel = "Wheel",
    themeRetroTv = "Retro TV",
    guidePosters = "Posters",
    guideMovieColor = "Movie Color",
    guideCurtain = "Curtain",
    guideTimeline = "Timeline",
    navNameLocation = "Name & Location",
    navScreenStyle = "Screen Style",
    navGuideStyle = "Guide Style",
    navColors = "Colors",
    navSatellites = "Guide & Sports Satellites",
    navTeamsLeagues = "Teams & Leagues",
    navVisibleElements = "Visible Elements",
    navFavorites = "Favorites",
    navFontLang = "Font & Language",
    navAndroidSettings = "Android Settings",
    navStockReceiver = "Original Receiver Menu",
    nameLabel = "Display Name",
    saveBtn = "Save",
    clearNameBtn = "Clear Name",
    spaceKey = "Space",
    backspaceKey = "Delete",
    locationLabel = "Location (Weather & Prayer)",
    colorPresetsTitle = "Ready Color Palettes",
    satellitesPageSub = { sel, total -> "Showing EPG & match channels from selected satellites ($sel of $total)" },
    syncEpgNow = "Sync EPG & Posters",
    syncingLabel = "Syncing...",
    epgFilterAll = "All",
    epgFilterMovies = "Movies",
    epgFilterSeries = "Series",
    epgFilterShows = "Shows",
    teamsLeaguesHint = "Press OK to toggle. Your favorite clubs appear FIRST in Stadium view.",
    syncMatchesNow = "Refresh Matches & Logos",
    favoritesPinnedHeader = "Favorites (tap to remove)",
    remainingAppsHeader = "Other Apps (tap to pin)",
    fontSampleText = "Tonight's Movies on Your Channels",
    visPrayer = "Prayer Time",
    visWeather = "Weather",
    visDate = "Date",
    visClock = "Clock",
    visClock12 = "12-Hour Clock",
    visNetUsb = "Internet & USB",
    visDhikr = "Hourly Dhikr Banner",
    visAutoScroll = "Auto-scroll Movies & Matches",
    visPrayerAlert = "Prayer Time Alert",
    visPrayerSound = "Prayer Alert Sound",
    settingsTitle = "Launcher Settings",
    languageSection = "Language",
    fontSection = "Font",
    close = "Back",
    loadingApps = "Loading receiver UI..."
)

fun stbStringsFor(language: AppLanguage): StbStrings = when (language) {
    AppLanguage.ARABIC -> ArabicStbStrings
    AppLanguage.ENGLISH -> EnglishStbStrings
}

val LocalStbStrings = staticCompositionLocalOf { ArabicStbStrings }
