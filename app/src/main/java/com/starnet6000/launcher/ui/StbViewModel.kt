package com.starnet6000.launcher.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.starnet6000.launcher.data.EpgAndSportsRepository
import com.starnet6000.launcher.data.PrayerTimeCalculator
import com.starnet6000.launcher.data.RadioPlaybackState
import com.starnet6000.launcher.data.StbAppRepository
import com.starnet6000.launcher.data.StbContentFeed
import com.starnet6000.launcher.data.StbHardwareMonitor
import com.starnet6000.launcher.data.StbPreferences
import com.starnet6000.launcher.data.StbRadioPlayer
import com.starnet6000.launcher.data.WeatherAndDhikrProvider
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.LauncherColorPreset
import com.starnet6000.launcher.model.LauncherFontChoice
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.MatchItem
import com.starnet6000.launcher.model.MovieGuideItem
import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.PrayerScheduleInfo
import com.starnet6000.launcher.model.RadioStation
import com.starnet6000.launcher.model.SatelliteOption
import com.starnet6000.launcher.model.StbCategory
import com.starnet6000.launcher.model.StbHardwareInfo
import com.starnet6000.launcher.model.StbHubRole
import com.starnet6000.launcher.model.StbLauncherSettings
import com.starnet6000.launcher.model.VisibleElementsConfig
import com.starnet6000.launcher.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class StbUiState(
    val isLoading: Boolean = true,
    val isSyncingEpg: Boolean = false,
    val isSyncingMatches: Boolean = false,
    val visibleApps: List<AppItem> = emptyList(),
    val dockApps: List<AppItem> = emptyList(),
    val remainingApps: List<AppItem> = emptyList(),
    val drawerFilteredApps: List<AppItem> = emptyList(),
    val hiddenApps: List<AppItem> = emptyList(),
    val dvbApp: AppItem? = null,
    val iptvApp: AppItem? = null,
    val vodApp: AppItem? = null,
    val usbApp: AppItem? = null,
    val drawerCategory: StbCategory = StbCategory.ALL,
    val searchQuery: String = "",
    val movies: List<MovieGuideItem> = StbContentFeed.curatedEpgGuide,
    val selectedMovieIndex: Int = 0,
    val matches: List<MatchItem> = StbContentFeed.curatedMatches,
    val selectedMatchIndex: Int = 0,
    val radioStations: List<RadioStation> = StbRadioPlayer.DEFAULT_STATIONS,
    val radioState: RadioPlaybackState = RadioPlaybackState(),
    val prayerInfo: PrayerScheduleInfo = PrayerScheduleInfo(),
    val weatherInfo: WeatherInfo = WeatherInfo(),
    val hourlyDhikr: String = WeatherAndDhikrProvider.currentHourlyDhikr(),
    val hardwareInfo: StbHardwareInfo = StbHardwareInfo(),
    val settings: StbLauncherSettings = StbLauncherSettings()
)

class StbViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = StbAppRepository(application)
    private val preferences = StbPreferences(application)
    private val hwMonitor = StbHardwareMonitor(application)
    private val radioPlayer = StbRadioPlayer()
    private val epgSportsRepo = EpgAndSportsRepository()

    private val installedAppsFlow = MutableStateFlow<List<AppItem>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val isSyncingEpgFlow = MutableStateFlow(false)
    private val isSyncingMatchesFlow = MutableStateFlow(false)
    private val rawEpgFlow = MutableStateFlow(StbContentFeed.curatedEpgGuide)
    private val rawMatchesFlow = MutableStateFlow(StbContentFeed.curatedMatches)
    private val weatherFlow = MutableStateFlow(WeatherInfo())
    private val drawerCategoryFlow = MutableStateFlow(StbCategory.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedMovieIdxFlow = MutableStateFlow(0)
    private val selectedMatchIdxFlow = MutableStateFlow(0)
    private val manualHwRefreshFlow = MutableStateFlow(0)

    private val secondTickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    private val coreFlow = combine(
        isLoadingFlow,
        installedAppsFlow,
        preferences.settingsFlow,
        hwMonitor.observeHardwareInfo(),
        manualHwRefreshFlow
    ) { isLoading, apps, settings, hw, _ ->
        CoreBundle(isLoading, apps, settings, hw)
    }

    private val feedsFlow = combine(
        rawEpgFlow,
        rawMatchesFlow,
        isSyncingEpgFlow,
        isSyncingMatchesFlow,
        weatherFlow
    ) { epg, matches, syncingEpg, syncingMatches, weather ->
        FeedsBundle(epg, matches, syncingEpg, syncingMatches, weather)
    }

    private val liveContentFlow = combine(
        selectedMovieIdxFlow,
        selectedMatchIdxFlow,
        radioPlayer.state,
        secondTickerFlow
    ) { movieIdx, matchIdx, radio, tick ->
        LiveBundle(movieIdx, matchIdx, radio, tick)
    }

    val uiState: StateFlow<StbUiState> = combine(
        coreFlow,
        feedsFlow,
        drawerCategoryFlow,
        searchQueryFlow,
        liveContentFlow
    ) { core, feeds, drawerCat, query, live ->
        val settings = core.settings
        val allApps = core.apps
        val visibleApps = allApps.filter { it.packageName !in settings.hiddenPackages }
        val hiddenApps = allApps.filter { it.packageName in settings.hiddenPackages }
        val byPkg = allApps.associateBy { it.packageName }

        val dvbApp = settings.boundDvbPackage?.let { byPkg[it] } ?: appRepo.autoDetectRoleApp(StbHubRole.DVB, allApps)
        val iptvApp = settings.boundIptvPackage?.let { byPkg[it] } ?: appRepo.autoDetectRoleApp(StbHubRole.IPTV, allApps)
        val vodApp = settings.boundVodPackage?.let { byPkg[it] } ?: appRepo.autoDetectRoleApp(StbHubRole.VOD, allApps)
        val usbApp = settings.boundUsbPackage?.let { byPkg[it] } ?: appRepo.autoDetectRoleApp(StbHubRole.USB, allApps)

        val visibleByPkg = visibleApps.associateBy { it.packageName }
        val dockApps = settings.favoritePackages.mapNotNull { visibleByPkg[it] }
        val dockSet = settings.favoritePackages.toSet()
        val remainingApps = visibleApps.filter { it.packageName !in dockSet }

        val q = query.trim().lowercase()
        val drawerFiltered = visibleApps.filter { app ->
            (drawerCat == StbCategory.ALL || app.category == drawerCat) &&
                (q.isEmpty() || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q))
        }

        val filteredEpg = feeds.epg.filter { item ->
            item.satelliteOption in settings.selectedSatellites &&
                (settings.epgMediaFilter == EpgMediaType.ALL || item.mediaType == settings.epgMediaFilter)
        }.ifEmpty {
            StbContentFeed.curatedEpgGuide.filter { it.satelliteOption in settings.selectedSatellites }
                .ifEmpty { StbContentFeed.curatedEpgGuide }
        }

        // Filter Today's Matches by selected leagues AND float user's Favorite Clubs FIRST!
        val favClubs = settings.favoriteClubIds
        val filteredMatches = feeds.matches
            .filter { it.leagueOption in settings.selectedLeagues }
            .ifEmpty {
                StbContentFeed.curatedMatches.filter { it.leagueOption in settings.selectedLeagues }
                    .ifEmpty { StbContentFeed.curatedMatches }
            }
            .sortedBy { mt ->
                val isFav = mt.homeClubId in favClubs || mt.awayClubId in favClubs
                if (isFav) 0 else 1
            }

        val prayer = PrayerTimeCalculator.compute(settings.prayerCity)
        val dhikr = WeatherAndDhikrProvider.currentHourlyDhikr()

        StbUiState(
            isLoading = core.isLoading,
            isSyncingEpg = feeds.syncingEpg,
            isSyncingMatches = feeds.syncingMatches,
            visibleApps = visibleApps,
            dockApps = dockApps,
            remainingApps = remainingApps,
            drawerFilteredApps = drawerFiltered,
            hiddenApps = hiddenApps,
            dvbApp = dvbApp,
            iptvApp = iptvApp,
            vodApp = vodApp,
            usbApp = usbApp,
            drawerCategory = drawerCat,
            searchQuery = query,
            movies = filteredEpg,
            selectedMovieIndex = live.movieIdx.coerceIn(0, filteredEpg.lastIndex.coerceAtLeast(0)),
            matches = filteredMatches,
            selectedMatchIndex = live.matchIdx.coerceIn(0, filteredMatches.lastIndex.coerceAtLeast(0)),
            radioState = live.radio,
            prayerInfo = prayer,
            weatherInfo = feeds.weather,
            hourlyDhikr = dhikr,
            hardwareInfo = core.hw,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StbUiState()
    )

    private data class CoreBundle(val isLoading: Boolean, val apps: List<AppItem>, val settings: StbLauncherSettings, val hw: StbHardwareInfo)
    private data class FeedsBundle(val epg: List<MovieGuideItem>, val matches: List<MatchItem>, val syncingEpg: Boolean, val syncingMatches: Boolean, val weather: WeatherInfo)
    private data class LiveBundle(val movieIdx: Int, val matchIdx: Int, val radio: RadioPlaybackState, val tickMillis: Long)

    init {
        refreshApps()
        viewModelScope.launch {
            preferences.settingsFlow.map { it.selectedLeagues }.distinctUntilChanged().collect { syncMatchesInternal(it) }
        }
        viewModelScope.launch {
            preferences.settingsFlow.map { Triple(it.selectedSatellites, it.customEpgXmlUrl, it.tmdbApiKey) }.distinctUntilChanged()
                .collect { (sats, url, key) -> syncEpgInternal(sats, url, key) }
        }
        viewModelScope.launch {
            preferences.settingsFlow.map { it.prayerCity }.distinctUntilChanged().collect { city ->
                weatherFlow.value = WeatherAndDhikrProvider.fetchLiveWeather(city)
            }
        }
    }

    override fun onCleared() {
        radioPlayer.release()
        super.onCleared()
    }

    fun refreshApps() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            val apps = appRepo.loadInstalledApps()
            installedAppsFlow.value = apps
            if (apps.isNotEmpty()) preferences.seedFavoritesIfEmpty(apps.take(10).map { it.packageName })
            isLoadingFlow.value = false
        }
    }

    fun syncEpgNow() {
        val s = uiState.value.settings
        viewModelScope.launch { syncEpgInternal(s.selectedSatellites, s.customEpgXmlUrl, s.tmdbApiKey) }
    }

    fun syncMatchesNow() {
        viewModelScope.launch { syncMatchesInternal(uiState.value.settings.selectedLeagues) }
    }

    private suspend fun syncEpgInternal(sats: Set<SatelliteOption>, customUrl: String, tmdbKey: String) {
        isSyncingEpgFlow.value = true
        val items = epgSportsRepo.fetchEpgAndPosters(sats, customUrl, tmdbKey)
        if (items.isNotEmpty()) rawEpgFlow.value = items
        isSyncingEpgFlow.value = false
    }

    private suspend fun syncMatchesInternal(leagues: Set<FootballLeague>) {
        isSyncingMatchesFlow.value = true
        val live = epgSportsRepo.fetchLiveMatches(leagues)
        if (live.isNotEmpty()) rawMatchesFlow.value = live
        isSyncingMatchesFlow.value = false
    }

    fun setThemeStyle(style: LauncherThemeStyle) { viewModelScope.launch { preferences.setThemeStyle(style) } }
    fun setGuideStyle(style: EpgGuideStyle) { viewModelScope.launch { preferences.setGuideStyle(style) } }
    fun toggleReduceMotion() { viewModelScope.launch { preferences.setReduceMotion(!uiState.value.settings.reduceMotion) } }
    fun setColorPreset(preset: LauncherColorPreset) { viewModelScope.launch { preferences.setColorPreset(preset) } }
    fun setFontChoice(font: LauncherFontChoice) { viewModelScope.launch { preferences.setFontChoice(font) } }
    fun setUserName(name: String) { viewModelScope.launch { preferences.setUserName(name) } }
    fun setPrayerCity(city: PrayerCity) { viewModelScope.launch { preferences.setPrayerCity(city) } }
    fun updateVisibleElements(transform: (VisibleElementsConfig) -> VisibleElementsConfig) {
        viewModelScope.launch { preferences.updateVisibleElements(transform) }
    }
    fun toggleSatellite(sat: SatelliteOption) { viewModelScope.launch { preferences.toggleSatellite(sat); selectedMovieIdxFlow.value = 0 } }
    fun toggleLeague(league: FootballLeague) { viewModelScope.launch { preferences.toggleLeague(league); selectedMatchIdxFlow.value = 0 } }
    fun toggleFavoriteClub(clubId: String) { viewModelScope.launch { preferences.toggleFavoriteClub(clubId); selectedMatchIdxFlow.value = 0 } }
    fun setEpgMediaFilter(filter: EpgMediaType) { viewModelScope.launch { preferences.setEpgMediaFilter(filter); selectedMovieIdxFlow.value = 0 } }
    fun setCustomEpgUrl(url: String) { viewModelScope.launch { preferences.setCustomEpgUrl(url) } }
    fun setTmdbApiKey(key: String) { viewModelScope.launch { preferences.setTmdbApiKey(key) } }
    fun refreshHardware() { manualHwRefreshFlow.value += 1 }
    fun selectMovie(index: Int) { selectedMovieIdxFlow.value = index }
    fun selectMatch(index: Int) { selectedMatchIdxFlow.value = index }
    fun playRadioStation(station: RadioStation) { radioPlayer.playStation(station) }
    fun stopRadio() { radioPlayer.stop() }
    fun bindHubApp(role: StbHubRole, pkg: String) { viewModelScope.launch { preferences.bindHubRole(role, pkg) } }
    fun toggleAutoBootToDvb() { viewModelScope.launch { preferences.setAutoBootToDvb(!uiState.value.settings.autoBootToDvb) } }
    fun selectDrawerCategory(category: StbCategory) { drawerCategoryFlow.value = category }
    fun updateSearchQuery(query: String) { searchQueryFlow.value = query }
    fun toggleFavorite(pkg: String) { viewModelScope.launch { preferences.toggleFavorite(pkg) } }
    fun moveFavorite(pkg: String, delta: Int) { viewModelScope.launch { preferences.moveFavorite(pkg, delta) } }
    fun hideApp(pkg: String) { viewModelScope.launch { preferences.hideApp(pkg) } }
    fun unhideApp(pkg: String) { viewModelScope.launch { preferences.unhideApp(pkg) } }
    fun unhideAllApps() { viewModelScope.launch { preferences.unhideAllApps() } }
    fun setLanguage(lang: AppLanguage) { viewModelScope.launch { preferences.setLanguage(lang) } }

    fun boostMemory(onResult: (Long) -> Unit) {
        viewModelScope.launch {
            val s = uiState.value
            val keep = listOfNotNull(s.dvbApp?.packageName, s.iptvApp?.packageName).toSet()
            val freed = hwMonitor.boostMemory(keep)
            refreshHardware()
            onResult(freed)
        }
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val ctx = getApplication<Application>()
                    val file = File(ctx.filesDir, "starnet_wp_${System.currentTimeMillis()}.img")
                    ctx.filesDir.listFiles { f -> f.name.startsWith("starnet_wp_") }?.forEach { it.delete() }
                    ctx.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
                    if (file.exists() && file.length() > 0L) file.absolutePath else null
                }.getOrNull()
            }
            if (path != null) preferences.setCustomWallpaperPath(path)
        }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                getApplication<Application>().filesDir.listFiles { f -> f.name.startsWith("starnet_wp_") }?.forEach { it.delete() }
            }
            preferences.setCustomWallpaperPath(null)
        }
    }
}
