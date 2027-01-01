package com.starnet6000.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.LauncherColorPreset
import com.starnet6000.launcher.model.LauncherFontChoice
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.RadioStation
import com.starnet6000.launcher.model.SatelliteOption
import com.starnet6000.launcher.model.SidebarAction
import com.starnet6000.launcher.model.StbCategory
import com.starnet6000.launcher.model.StbHubRole
import com.starnet6000.launcher.model.VisibleElementsConfig
import com.starnet6000.launcher.ui.components.AiRightSidebar
import com.starnet6000.launcher.ui.components.AllAppsDrawerOverlay
import com.starnet6000.launcher.ui.components.ArtisticThemeHost
import com.starnet6000.launcher.ui.components.BlueSettingsOverlay
import com.starnet6000.launcher.ui.components.EpgGuideOverlay
import com.starnet6000.launcher.ui.components.HardwareInfoOverlay
import com.starnet6000.launcher.ui.components.MatchesListOverlay
import com.starnet6000.launcher.ui.components.RadioPlayerOverlay
import com.starnet6000.launcher.ui.components.SettingsNavSection
import com.starnet6000.launcher.ui.components.StbAppContextOverlay
import com.starnet6000.launcher.ui.components.StbChipButton
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors
import kotlinx.coroutines.delay
import java.io.File

enum class StbOverlayMode {
    NONE,
    ALL_APPS,
    EPG_GUIDE,
    MATCHES,
    RADIO,
    SETTINGS,
    HARDWARE_INFO,
    CONTEXT_MENU
}

enum class RemoteShortcutAction {
    NONE,
    RED_DVB,
    GREEN_IPTV,
    YELLOW_APPS,
    BLUE_SETTINGS,
    INFO_HW,
    RADIO_OPEN,
    GUIDE_OPEN
}

@Composable
fun StbLauncherScreen(
    uiState: StbUiState,
    startedFromBoot: Boolean,
    remoteShortcutEvent: Pair<Int, RemoteShortcutAction>,
    onSetUserName: (String) -> Unit,
    onSelectPrayerCity: (PrayerCity) -> Unit,
    onSelectTheme: (LauncherThemeStyle) -> Unit,
    onToggleReduceMotion: () -> Unit,
    onSelectGuideStyle: (EpgGuideStyle) -> Unit,
    onSelectColorPreset: (LauncherColorPreset) -> Unit,
    onSelectFontChoice: (LauncherFontChoice) -> Unit,
    onToggleSatellite: (SatelliteOption) -> Unit,
    onSelectEpgFilter: (EpgMediaType) -> Unit,
    onCustomEpgUrlChange: (String) -> Unit,
    onTmdbKeyChange: (String) -> Unit,
    onSyncEpgNow: () -> Unit,
    onToggleLeague: (FootballLeague) -> Unit,
    onToggleFavoriteClub: (String) -> Unit,
    onSyncMatchesNow: () -> Unit,
    onUpdateVisibleElements: ((VisibleElementsConfig) -> VisibleElementsConfig) -> Unit,
    onSelectMovie: (Int) -> Unit,
    onSelectMatch: (Int) -> Unit,
    onPlayRadio: (RadioStation) -> Unit,
    onStopRadio: () -> Unit,
    onSelectDrawerCategory: (StbCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onAppNotBound: () -> Unit,
    onBindRole: (StbHubRole, String) -> Unit,
    onToggleAutoBootDvb: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoveFavorite: (String, Int) -> Unit,
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onBoostRam: () -> Unit,
    onVoiceSearch: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    val strings = LocalStbStrings.current
    var overlay by remember { mutableStateOf(StbOverlayMode.NONE) }
    var settingsSection by remember { mutableStateOf(SettingsNavSection.SCREEN_STYLE) }
    var contextApp by remember { mutableStateOf<AppItem?>(null) }

    var autoBootSecondsLeft by remember { mutableIntStateOf(0) }
    var autoBootHandled by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading, startedFromBoot, uiState.settings.autoBootToDvb, uiState.dvbApp) {
        if (!uiState.isLoading && startedFromBoot && !autoBootHandled) {
            autoBootHandled = true
            val dvb = uiState.dvbApp
            if (uiState.settings.autoBootToDvb && dvb != null) {
                autoBootSecondsLeft = 3
                while (autoBootSecondsLeft > 0) {
                    delay(1_000L)
                    if (autoBootSecondsLeft <= 0) break
                    autoBootSecondsLeft -= 1
                }
                if (autoBootSecondsLeft == 0 && overlay == StbOverlayMode.NONE) {
                    onLaunchApp(dvb)
                }
            }
        }
    }

    fun launchOrFallback(app: AppItem?) {
        if (app != null) {
            onLaunchApp(app)
        } else {
            onAppNotBound()
            overlay = StbOverlayMode.ALL_APPS
        }
    }

    fun openSettings(section: SettingsNavSection) {
        settingsSection = section
        overlay = StbOverlayMode.SETTINGS
    }

    fun handleSidebar(action: SidebarAction) {
        when (action) {
            SidebarAction.EPG -> overlay = StbOverlayMode.EPG_GUIDE
            SidebarAction.CHANNELS -> launchOrFallback(uiState.dvbApp)
            SidebarAction.SATELLITES -> openSettings(SettingsNavSection.SATELLITES)
            SidebarAction.SERVERS -> launchOrFallback(uiState.iptvApp)
            SidebarAction.FILES -> launchOrFallback(uiState.usbApp)
            SidebarAction.DVB -> launchOrFallback(uiState.dvbApp)
            SidebarAction.RADIO -> overlay = StbOverlayMode.RADIO
            SidebarAction.APPS -> {
                onQueryChange("")
                overlay = StbOverlayMode.ALL_APPS
            }
            SidebarAction.ANDROID_SETTINGS -> onOpenAndroidSettings()
            SidebarAction.SETTINGS -> openSettings(SettingsNavSection.SCREEN_STYLE)
        }
    }

    LaunchedEffect(remoteShortcutEvent.first) {
        if (remoteShortcutEvent.first == 0) return@LaunchedEffect
        autoBootSecondsLeft = -1
        when (remoteShortcutEvent.second) {
            RemoteShortcutAction.RED_DVB -> {
                overlay = StbOverlayMode.NONE
                launchOrFallback(uiState.dvbApp)
            }
            RemoteShortcutAction.GREEN_IPTV -> {
                overlay = StbOverlayMode.NONE
                launchOrFallback(uiState.iptvApp)
            }
            RemoteShortcutAction.YELLOW_APPS -> {
                onQueryChange("")
                overlay = StbOverlayMode.ALL_APPS
            }
            RemoteShortcutAction.BLUE_SETTINGS -> openSettings(SettingsNavSection.SCREEN_STYLE)
            RemoteShortcutAction.INFO_HW -> overlay = StbOverlayMode.HARDWARE_INFO
            RemoteShortcutAction.RADIO_OPEN -> overlay = StbOverlayMode.RADIO
            RemoteShortcutAction.GUIDE_OPEN -> overlay = StbOverlayMode.EPG_GUIDE
            RemoteShortcutAction.NONE -> Unit
        }
    }

    BackHandler(enabled = true) {
        when {
            autoBootSecondsLeft > 0 -> autoBootSecondsLeft = -1
            overlay == StbOverlayMode.CONTEXT_MENU -> {
                contextApp = null
                overlay = StbOverlayMode.NONE
            }
            overlay != StbOverlayMode.NONE -> {
                overlay = StbOverlayMode.NONE
                onQueryChange("")
            }
            else -> Unit
        }
    }

    val favoriteSet = remember(uiState.settings.favoritePackages) {
        uiState.settings.favoritePackages.toSet()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val customPath = uiState.settings.customWallpaperPath
        val customFile = remember(customPath) { customPath?.let { File(it) }?.takeIf { it.exists() } }

        Row(modifier = Modifier.fillMaxSize()) {
            AiRightSidebar(
                themeStyle = uiState.settings.themeStyle,
                isRadioPlaying = uiState.radioState.isPlaying,
                onSidebarAction = ::handleSidebar
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(StbColors.DeepNight),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = StbColors.Gold)
                            Text(text = strings.loadingApps, color = StbColors.TextSecondary, fontSize = 16.sp)
                        }
                    }
                } else {
                    ArtisticThemeHost(
                        uiState = uiState,
                        onOpenFullscreenDvb = { launchOrFallback(uiState.dvbApp) },
                        onSelectMovie = onSelectMovie,
                        onSelectMatch = onSelectMatch,
                        onLaunchApp = onLaunchApp,
                        onOpenAppMenu = { app ->
                            contextApp = app
                            overlay = StbOverlayMode.CONTEXT_MENU
                        },
                        onSidebarAction = ::handleSidebar
                    )

                    if (customFile != null) {
                        AsyncImage(
                            model = customFile,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.25f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        val dvbLabel = uiState.dvbApp?.label
        if (autoBootSecondsLeft > 0 && dvbLabel != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xEE111827))
                    .border(1.5.dp, StbColors.Gold, RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.autoBootBanner(autoBootSecondsLeft, dvbLabel),
                        color = StbColors.GoldLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    StbChipButton(Icons.Rounded.Close, strings.cancelAutoBoot, { autoBootSecondsLeft = -1 })
                }
            }
        }

        when (overlay) {
            StbOverlayMode.RADIO -> {
                RadioPlayerOverlay(
                    stations = uiState.radioStations,
                    radioState = uiState.radioState,
                    language = uiState.settings.language,
                    onPlayStation = onPlayRadio,
                    onStop = onStopRadio,
                    onDismiss = { overlay = StbOverlayMode.NONE }
                )
            }

            StbOverlayMode.MATCHES -> {
                MatchesListOverlay(
                    matches = uiState.matches,
                    isSyncing = uiState.isSyncingMatches,
                    onSelectMatch = { idx ->
                        onSelectMatch(idx)
                        onSelectTheme(LauncherThemeStyle.STADIUM)
                        overlay = StbOverlayMode.NONE
                    },
                    onSyncMatches = onSyncMatchesNow,
                    onOpenLeaguesSettings = { openSettings(SettingsNavSection.TEAMS_LEAGUES) },
                    onDismiss = { overlay = StbOverlayMode.NONE }
                )
            }

            StbOverlayMode.EPG_GUIDE -> {
                EpgGuideOverlay(
                    movies = uiState.movies,
                    selectedIndex = uiState.selectedMovieIndex,
                    guideStyle = uiState.settings.guideStyle,
                    activeFilter = uiState.settings.epgMediaFilter,
                    language = uiState.settings.language,
                    isSyncing = uiState.isSyncingEpg,
                    onSelectGuideStyle = onSelectGuideStyle,
                    onSelectFilter = onSelectEpgFilter,
                    onSelectMovie = { idx ->
                        onSelectMovie(idx)
                        overlay = StbOverlayMode.NONE
                    },
                    onSyncEpg = onSyncEpgNow,
                    onOpenSatellitesSettings = { openSettings(SettingsNavSection.SATELLITES) },
                    onDismiss = { overlay = StbOverlayMode.NONE }
                )
            }

            StbOverlayMode.ALL_APPS -> {
                AllAppsDrawerOverlay(
                    selectedCategory = uiState.drawerCategory,
                    searchQuery = uiState.searchQuery,
                    apps = uiState.drawerFilteredApps,
                    favoritePackages = favoriteSet,
                    onSelectCategory = onSelectDrawerCategory,
                    onQueryChange = onQueryChange,
                    onVoiceSearch = onVoiceSearch,
                    onLaunchApp = { app ->
                        overlay = StbOverlayMode.NONE
                        onQueryChange("")
                        onLaunchApp(app)
                    },
                    onOpenAppMenu = { app ->
                        contextApp = app
                        overlay = StbOverlayMode.CONTEXT_MENU
                    },
                    onDismiss = {
                        overlay = StbOverlayMode.NONE
                        onQueryChange("")
                    }
                )
            }

            StbOverlayMode.CONTEXT_MENU -> {
                val target = contextApp
                if (target != null) {
                    StbAppContextOverlay(
                        app = target,
                        isFavorite = target.packageName in favoriteSet,
                        onOpen = {
                            overlay = StbOverlayMode.NONE
                            onLaunchApp(target)
                        },
                        onBindRole = { role ->
                            onBindRole(role, target.packageName)
                            overlay = StbOverlayMode.NONE
                        },
                        onToggleFavorite = {
                            onToggleFavorite(target.packageName)
                            overlay = StbOverlayMode.NONE
                        },
                        onMoveEarlier = {
                            onMoveFavorite(target.packageName, -1)
                            overlay = StbOverlayMode.NONE
                        },
                        onMoveLater = {
                            onMoveFavorite(target.packageName, 1)
                            overlay = StbOverlayMode.NONE
                        },
                        onHide = {
                            onHideApp(target.packageName)
                            overlay = StbOverlayMode.NONE
                        },
                        onAppInfo = {
                            overlay = StbOverlayMode.NONE
                            onOpenAppInfo(target.packageName)
                        },
                        onUninstall = {
                            overlay = StbOverlayMode.NONE
                            onUninstallApp(target.packageName)
                        },
                        onDismiss = {
                            overlay = StbOverlayMode.NONE
                            contextApp = null
                        }
                    )
                }
            }

            StbOverlayMode.HARDWARE_INFO -> {
                HardwareInfoOverlay(
                    info = uiState.hardwareInfo,
                    onBoostRam = onBoostRam,
                    onDismiss = { overlay = StbOverlayMode.NONE }
                )
            }

            StbOverlayMode.SETTINGS -> {
                BlueSettingsOverlay(
                    initialSection = settingsSection,
                    settings = uiState.settings,
                    dockApps = uiState.dockApps,
                    remainingApps = uiState.remainingApps,
                    isSyncingEpg = uiState.isSyncingEpg,
                    isSyncingMatches = uiState.isSyncingMatches,
                    onSetUserName = onSetUserName,
                    onSelectPrayerCity = onSelectPrayerCity,
                    onSelectTheme = onSelectTheme,
                    onToggleReduceMotion = onToggleReduceMotion,
                    onSelectGuideStyle = onSelectGuideStyle,
                    onSelectColorPreset = onSelectColorPreset,
                    onToggleSatellite = onToggleSatellite,
                    onSelectEpgFilter = onSelectEpgFilter,
                    onCustomEpgUrlChange = onCustomEpgUrlChange,
                    onTmdbKeyChange = onTmdbKeyChange,
                    onSyncEpgNow = onSyncEpgNow,
                    onToggleLeague = onToggleLeague,
                    onToggleFavoriteClub = onToggleFavoriteClub,
                    onSyncMatchesNow = onSyncMatchesNow,
                    onUpdateVisibleElements = onUpdateVisibleElements,
                    onToggleAutoBootDvb = onToggleAutoBootDvb,
                    onToggleFavoriteApp = onToggleFavorite,
                    onSelectLanguage = onSelectLanguage,
                    onSelectFontChoice = onSelectFontChoice,
                    onOpenHardwareInfo = { overlay = StbOverlayMode.HARDWARE_INFO },
                    onOpenAndroidSettings = {
                        overlay = StbOverlayMode.NONE
                        onOpenAndroidSettings()
                    },
                    onOpenStockReceiver = {
                        overlay = StbOverlayMode.NONE
                        launchOrFallback(uiState.dvbApp)
                    },
                    onDismiss = { overlay = StbOverlayMode.NONE }
                )
            }

            StbOverlayMode.NONE -> Unit
        }
    }
}
