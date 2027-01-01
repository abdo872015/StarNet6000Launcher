package com.starnet6000.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.starnet6000.launcher.data.StbContentFeed
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.LauncherColorPreset
import com.starnet6000.launcher.model.LauncherFontChoice
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.SatelliteOption
import com.starnet6000.launcher.model.StbLauncherSettings
import com.starnet6000.launcher.model.VisibleElementsConfig
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors

enum class SettingsNavSection {
    NAME_LOCATION,
    SCREEN_STYLE,
    GUIDE_STYLE,
    COLORS,
    SATELLITES,
    TEAMS_LEAGUES,
    VISIBLE_ELEMENTS,
    FAVORITES,
    FONT_LANG,
    ANDROID_SETTINGS,
    STOCK_RECEIVER
}

/**
 * Full Royal-Blue Master-Detail Settings Overlay matching user's 14 real TV screenshots:
 * Right navigation rail (11 items) + left detail pane tinted by active LauncherColorPreset.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BlueSettingsOverlay(
    initialSection: SettingsNavSection,
    settings: StbLauncherSettings,
    dockApps: List<AppItem>,
    remainingApps: List<AppItem>,
    isSyncingEpg: Boolean,
    isSyncingMatches: Boolean,
    onSetUserName: (String) -> Unit,
    onSelectPrayerCity: (PrayerCity) -> Unit,
    onSelectTheme: (LauncherThemeStyle) -> Unit,
    onToggleReduceMotion: () -> Unit,
    onSelectGuideStyle: (EpgGuideStyle) -> Unit,
    onSelectColorPreset: (LauncherColorPreset) -> Unit,
    onToggleSatellite: (SatelliteOption) -> Unit,
    onSelectEpgFilter: (EpgMediaType) -> Unit,
    onCustomEpgUrlChange: (String) -> Unit,
    onTmdbKeyChange: (String) -> Unit,
    onSyncEpgNow: () -> Unit,
    onToggleLeague: (FootballLeague) -> Unit,
    onToggleFavoriteClub: (String) -> Unit,
    onSyncMatchesNow: () -> Unit,
    onUpdateVisibleElements: ((VisibleElementsConfig) -> VisibleElementsConfig) -> Unit,
    onToggleAutoBootDvb: () -> Unit,
    onToggleFavoriteApp: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectFontChoice: (LauncherFontChoice) -> Unit,
    onOpenHardwareInfo: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onOpenStockReceiver: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val preset = settings.colorPreset
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    val navItems = remember(strings) {
        listOf(
            Triple(SettingsNavSection.NAME_LOCATION, strings.navNameLocation, Icons.Rounded.Person),
            Triple(SettingsNavSection.SCREEN_STYLE, strings.navScreenStyle, Icons.Rounded.Dashboard),
            Triple(SettingsNavSection.GUIDE_STYLE, strings.navGuideStyle, Icons.Rounded.ViewModule),
            Triple(SettingsNavSection.COLORS, strings.navColors, Icons.Rounded.ColorLens),
            Triple(SettingsNavSection.SATELLITES, strings.navSatellites, Icons.Rounded.SatelliteAlt),
            Triple(SettingsNavSection.TEAMS_LEAGUES, strings.navTeamsLeagues, Icons.Rounded.SportsSoccer),
            Triple(SettingsNavSection.VISIBLE_ELEMENTS, strings.navVisibleElements, Icons.Rounded.Visibility),
            Triple(SettingsNavSection.FAVORITES, strings.navFavorites, Icons.Rounded.Star),
            Triple(SettingsNavSection.FONT_LANG, strings.navFontLang, Icons.Rounded.TextFields),
            Triple(SettingsNavSection.ANDROID_SETTINGS, strings.navAndroidSettings, Icons.Rounded.Android),
            Triple(SettingsNavSection.STOCK_RECEIVER, strings.navStockReceiver, Icons.Rounded.Tv)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(preset.bgColor, preset.cardColor.copy(alpha = 0.92f), Color(0xFF041430))
                )
            )
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.settingsTitle,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StbChipButton(
                        icon = Icons.Rounded.Info,
                        iconTint = StbColors.GoldLight,
                        label = "StarNet 6000 X5M",
                        onClick = onOpenHardwareInfo
                    )
                    StbChipButton(
                        icon = Icons.Rounded.Close,
                        label = strings.close,
                        onClick = onDismiss
                    )
                }
            }

            // Master-Detail Row (In RTL, first child is the RIGHT rail!)
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Navigation Rail
                LazyColumn(
                    modifier = Modifier
                        .width(228.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x38000000))
                        .border(1.dp, preset.borderColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(navItems, key = { it.first.name }) { (section, label, icon) ->
                        val selected = activeSection == section
                        Surface(
                            onClick = {
                                when (section) {
                                    SettingsNavSection.ANDROID_SETTINGS -> onOpenAndroidSettings()
                                    SettingsNavSection.STOCK_RECEIVER -> onOpenStockReceiver()
                                    else -> activeSection = section
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (section == initialSection) Modifier.focusRequester(firstFocus) else Modifier),
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = if (selected) Color.White else Color(0x18FFFFFF),
                                contentColor = if (selected) Color(0xFF0A1628) else Color.White,
                                focusedContainerColor = preset.focusColor,
                                focusedContentColor = Color(0xFF0A1628)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Detail Content Pane
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x32000000))
                        .border(1.dp, preset.borderColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    when (activeSection) {
                        SettingsNavSection.NAME_LOCATION -> NameAndLocationPage(
                            settings = settings,
                            onSaveName = onSetUserName,
                            onSelectCity = onSelectPrayerCity
                        )
                        SettingsNavSection.SCREEN_STYLE -> ScreenStylePage(
                            settings = settings,
                            onSelectTheme = onSelectTheme,
                            onToggleReduceMotion = onToggleReduceMotion
                        )
                        SettingsNavSection.GUIDE_STYLE -> GuideStylePage(
                            activeStyle = settings.guideStyle,
                            onSelectGuideStyle = onSelectGuideStyle
                        )
                        SettingsNavSection.COLORS -> ColorPresetsPage(
                            activePreset = settings.colorPreset,
                            language = settings.language,
                            onSelectColorPreset = onSelectColorPreset
                        )
                        SettingsNavSection.SATELLITES -> SatellitesPage(
                            settings = settings,
                            isSyncingEpg = isSyncingEpg,
                            onToggleSatellite = onToggleSatellite,
                            onSelectEpgFilter = onSelectEpgFilter,
                            onCustomEpgUrlChange = onCustomEpgUrlChange,
                            onTmdbKeyChange = onTmdbKeyChange,
                            onSyncEpgNow = onSyncEpgNow
                        )
                        SettingsNavSection.TEAMS_LEAGUES -> TeamsAndLeaguesPage(
                            settings = settings,
                            isSyncingMatches = isSyncingMatches,
                            onToggleLeague = onToggleLeague,
                            onToggleFavoriteClub = onToggleFavoriteClub,
                            onSyncMatchesNow = onSyncMatchesNow
                        )
                        SettingsNavSection.VISIBLE_ELEMENTS -> VisibleElementsPage(
                            settings = settings,
                            onUpdateVisibleElements = onUpdateVisibleElements,
                            onToggleAutoBootDvb = onToggleAutoBootDvb
                        )
                        SettingsNavSection.FAVORITES -> FavoritesManagerPage(
                            dockApps = dockApps,
                            remainingApps = remainingApps,
                            onToggleFavoriteApp = onToggleFavoriteApp
                        )
                        SettingsNavSection.FONT_LANG -> FontAndLanguagePage(
                            settings = settings,
                            onSelectLanguage = onSelectLanguage,
                            onSelectFontChoice = onSelectFontChoice
                        )
                        else -> Unit
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 1. NAME & LOCATION (Built-in On-Screen Arabic Keyboard + City Picker)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun NameAndLocationPage(
    settings: StbLauncherSettings,
    onSaveName: (String) -> Unit,
    onSelectCity: (PrayerCity) -> Unit
) {
    val strings = LocalStbStrings.current
    var draftName by remember(settings.userName) { mutableStateOf(settings.userName) }
    val arabicKeys = remember {
        listOf(
            listOf("ا", "أ", "إ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ"),
            listOf("ر", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ", "ف"),
            listOf("ق", "ك", "ل", "م", "ن", "ه", "و", "ي", "ى", "ة", "ء")
        )
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(text = strings.nameLabel, color = StbColors.GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x55000000))
                        .border(1.5.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = draftName.ifEmpty { "—" },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                SettingsActionPill(strings.saveBtn, Color(0xFF16A34A)) { onSaveName(draftName.trim()) }
                SettingsActionPill(strings.clearNameBtn, Color(0xFFDC2626)) {
                    draftName = ""
                    onSaveName("")
                }
            }
        }
        // On-Screen Arabic Keyboard for TV Remote
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                arabicKeys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { ch ->
                            Surface(
                                onClick = { draftName += ch },
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.12f),
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = Color(0x28FFFFFF),
                                    contentColor = Color.White,
                                    focusedContainerColor = StbColors.GoldLight,
                                    focusedContentColor = Color(0xFF0A1628)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(text = ch, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SettingsActionPill(strings.spaceKey, Color(0x30FFFFFF), Modifier.weight(1.5f)) { draftName += " " }
                    SettingsActionPill("⌫ ${strings.backspaceKey}", Color(0x30FFFFFF), Modifier.weight(1f)) {
                        if (draftName.isNotEmpty()) draftName = draftName.dropLast(1)
                    }
                }
            }
        }
        item {
            Text(text = strings.locationLabel, color = StbColors.GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        items(PrayerCity.entries.chunked(3)) { rowCities ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rowCities.forEach { city ->
                    val selected = city == settings.prayerCity
                    Surface(
                        onClick = { onSelectCity(city) },
                        modifier = Modifier.weight(1f),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (selected) Color.White else Color(0x20FFFFFF),
                            contentColor = if (selected) Color(0xFF0A1628) else Color.White,
                            focusedContainerColor = StbColors.GoldLight,
                            focusedContentColor = Color(0xFF0A1628)
                        )
                    ) {
                        Text(
                            text = "${if (selected) "✓ " else ""}${strings.cityLabel(city, settings.language)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 2. SCREEN STYLE (4x3 Grid of all 12 Themes + Reduce Motion Toggle)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ScreenStylePage(
    settings: StbLauncherSettings,
    onSelectTheme: (LauncherThemeStyle) -> Unit,
    onToggleReduceMotion: () -> Unit
) {
    val strings = LocalStbStrings.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(text = strings.themeSection, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        items(LauncherThemeStyle.entries.chunked(4)) { rowThemes ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                rowThemes.forEach { theme ->
                    val selected = theme == settings.themeStyle
                    val swatch = when (theme) {
                        LauncherThemeStyle.TICKET -> Color(0xFF991B1B)
                        LauncherThemeStyle.THEATER -> Color(0xFF7F1D1D)
                        LauncherThemeStyle.PAPER_CUT -> Color(0xFFEA580C)
                        LauncherThemeStyle.STADIUM -> Color(0xFF15803D)
                        LauncherThemeStyle.KIOSK -> Color(0xFFB91C1C)
                        LauncherThemeStyle.STREET_SIGNS -> Color(0xFF065F46)
                        LauncherThemeStyle.CINEMA_REEL -> Color(0xFF27272A)
                        LauncherThemeStyle.RAMADAN -> Color(0xFF047857)
                        LauncherThemeStyle.ARCH -> Color(0xFF312E81)
                        LauncherThemeStyle.SIMPLE -> Color(0xFF0284C7)
                        LauncherThemeStyle.WHEEL -> Color(0xFF1D4ED8)
                        LauncherThemeStyle.RETRO_TV -> Color(0xFF5D4037)
                    }
                    Surface(
                        onClick = { onSelectTheme(theme) },
                        modifier = Modifier.weight(1f).height(84.dp),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(
                                BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) StbColors.GoldLight else Color(0x38FFFFFF)),
                                shape = RoundedCornerShape(14.dp)
                            ),
                            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(14.dp))
                        ),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = swatch,
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0A1628)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selected) "● مفعّل" else "○",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (selected) StbColors.GoldLight else Color(0xAAFFFFFF)
                            )
                            Text(
                                text = strings.themeLabel(theme),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        item {
            SettingsToggleRow(
                label = strings.reduceMotionLabel,
                checked = settings.reduceMotion,
                onToggle = onToggleReduceMotion
            )
        }
    }
}

/* ============================================================================
 * 3. GUIDE STYLE (2x2 Grid of 4 EPG Views)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun GuideStylePage(
    activeStyle: EpgGuideStyle,
    onSelectGuideStyle: (EpgGuideStyle) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = strings.navGuideStyle, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
        EpgGuideStyle.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { style ->
                    val selected = style == activeStyle
                    Surface(
                        onClick = { onSelectGuideStyle(style) },
                        modifier = Modifier.weight(1f).height(124.dp),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(16.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(
                                BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) StbColors.GoldLight else Color(0x38FFFFFF)),
                                shape = RoundedCornerShape(16.dp)
                            ),
                            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(16.dp))
                        ),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (selected) Color(0xFF1D4ED8) else Color(0x22FFFFFF),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0A1628)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = if (selected) "✓ مفعّل حالياً" else "اختر هذا الشكل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = strings.guideStyleLabel(style), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 4. COLORS (5 Ready Color Presets)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ColorPresetsPage(
    activePreset: LauncherColorPreset,
    language: AppLanguage,
    onSelectColorPreset: (LauncherColorPreset) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = strings.colorPresetsTitle, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            LauncherColorPreset.entries.forEach { preset ->
                val selected = preset == activePreset
                Surface(
                    onClick = { onSelectColorPreset(preset) },
                    modifier = Modifier.weight(1f).height(112.dp),
                    shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(16.dp)),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(BorderStroke(if (selected) 3.dp else 1.dp, if (selected) StbColors.GoldLight else Color(0x44FFFFFF)), shape = RoundedCornerShape(16.dp)),
                        focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(16.dp))
                    ),
                    colors = ClickableSurfaceDefaults.colors(containerColor = preset.bgColor, contentColor = Color.White, focusedContainerColor = preset.cardColor, focusedContentColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(preset.cardColor).border(1.dp, Color.White, CircleShape))
                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(preset.focusColor).border(1.dp, Color.White, CircleShape))
                        }
                        Text(
                            text = if (language == AppLanguage.ARABIC) preset.nameAr else preset.nameEn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(text = if (selected) "✓" else "", color = StbColors.GoldLight, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 5. SATELLITES (Exact 11 Satellites + XMLTV EPG + TMDB Poster Sync)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SatellitesPage(
    settings: StbLauncherSettings,
    isSyncingEpg: Boolean,
    onToggleSatellite: (SatelliteOption) -> Unit,
    onSelectEpgFilter: (EpgMediaType) -> Unit,
    onCustomEpgUrlChange: (String) -> Unit,
    onTmdbKeyChange: (String) -> Unit,
    onSyncEpgNow: () -> Unit
) {
    val strings = LocalStbStrings.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = strings.navSatellites, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = strings.satellitesPageSub(settings.selectedSatellites.size, SatelliteOption.entries.size),
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.5.sp
                    )
                }
                StbChipButton(
                    icon = Icons.Rounded.Refresh,
                    iconTint = StbColors.Emerald,
                    label = if (isSyncingEpg) strings.syncingLabel else strings.syncEpgNow,
                    onClick = onSyncEpgNow
                )
            }
        }

        items(SatelliteOption.entries.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { sat ->
                    val enabled = sat in settings.selectedSatellites
                    Surface(
                        onClick = { onToggleSatellite(sat) },
                        modifier = Modifier.weight(1f),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (enabled) Color(0xFF1E3A8A) else Color(0x1CFFFFFF),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0A1628)
                        ),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(BorderStroke(1.dp, if (enabled) StbColors.GoldLight else Color(0x28FFFFFF)), shape = RoundedCornerShape(12.dp)),
                            focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(12.dp))
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.satelliteName(sat, settings.language)}  ${sat.orbitalPos}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Text(
                                    text = sat.sampleChannels,
                                    fontSize = 10.sp,
                                    color = if (enabled) Color(0xFFBAE6FD) else Color(0xAAFFFFFF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (enabled) strings.enabledBadge else strings.disabledBadge,
                                fontSize = 18.sp,
                                color = if (enabled) StbColors.GoldLight else Color(0x88FFFFFF)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EpgMediaType.entries.forEach { f ->
                    val sel = f == settings.epgMediaFilter
                    SettingsActionPill(
                        label = strings.epgTypeLabel(f),
                        bg = if (sel) StbColors.GoldLight else Color(0x26FFFFFF),
                        fg = if (sel) Color(0xFF0A1628) else Color.White,
                        onClick = { onSelectEpgFilter(f) }
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = settings.customEpgXmlUrl,
                    onValueChange = onCustomEpgUrlChange,
                    label = { Text(strings.customEpgUrlHint, color = Color(0xCCFFFFFF), fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = StbColors.GoldLight,
                        unfocusedBorderColor = Color(0x55FFFFFF)
                    )
                )
                OutlinedTextField(
                    value = settings.tmdbApiKey,
                    onValueChange = onTmdbKeyChange,
                    label = { Text(strings.tmdbKeyHint, color = Color(0xCCFFFFFF), fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = StbColors.GoldLight,
                        unfocusedBorderColor = Color(0x55FFFFFF)
                    )
                )
            }
        }
    }
}

/* ============================================================================
 * 6. TEAMS & LEAGUES (Two-Pane: 13 Leagues on Right + Favorite Clubs Grid on Left)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TeamsAndLeaguesPage(
    settings: StbLauncherSettings,
    isSyncingMatches: Boolean,
    onToggleLeague: (FootballLeague) -> Unit,
    onToggleFavoriteClub: (String) -> Unit,
    onSyncMatchesNow: () -> Unit
) {
    val strings = LocalStbStrings.current
    var focusedLeague by remember { mutableStateOf(FootballLeague.EGYPTIAN_PREMIER) }
    val clubsForLeague = remember(focusedLeague) {
        StbContentFeed.clubsCatalog.filter { it.league == focusedLeague }.ifEmpty { StbContentFeed.clubsCatalog }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = strings.navTeamsLeagues, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text(text = strings.teamsLeaguesHint, color = Color(0xFFE2E8F0), fontSize = 11.sp)
            }
            StbChipButton(
                icon = Icons.Rounded.Refresh,
                iconTint = StbColors.Emerald,
                label = if (isSyncingMatches) strings.syncingLabel else strings.syncMatchesNow,
                onClick = onSyncMatchesNow
            )
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // 13 Leagues List
            LazyColumn(
                modifier = Modifier.width(210.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(FootballLeague.entries, key = { it.id }) { lg ->
                    val enabled = lg in settings.selectedLeagues
                    val viewing = lg == focusedLeague
                    Surface(
                        onClick = {
                            if (viewing) onToggleLeague(lg) else focusedLeague = lg
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (viewing) Color(0xFF1E40AF) else Color(0x1CFFFFFF),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0A1628)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.leagueName(lg, settings.language),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (enabled) strings.enabledBadge else strings.disabledBadge,
                                color = if (enabled) StbColors.GoldLight else Color(0x77FFFFFF),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Favorite Clubs Grid with Real Club Crests
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(clubsForLeague.chunked(3)) { rowClubs ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowClubs.forEach { club ->
                            val isFav = club.id in settings.favoriteClubIds
                            Surface(
                                onClick = { onToggleFavoriteClub(club.id) },
                                modifier = Modifier.weight(1f),
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
                                border = ClickableSurfaceDefaults.border(
                                    border = Border(BorderStroke(if (isFav) 2.dp else 1.dp, if (isFav) StbColors.GoldLight else Color(0x28FFFFFF)), shape = RoundedCornerShape(12.dp)),
                                    focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(12.dp))
                                ),
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = if (isFav) Color(0x6615803D) else Color(0x1EFFFFFF),
                                    contentColor = Color.White,
                                    focusedContainerColor = Color.White,
                                    focusedContentColor = Color(0xFF0A1628)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TeamCrestBadge(
                                        teamName = club.nameAr,
                                        logoUrl = club.logoUrl,
                                        fallbackColor = club.primaryColor,
                                        size = 32.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (settings.language == AppLanguage.ARABIC) club.nameAr else club.nameEn,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isFav) "★ مفضل" else "اضغط OK",
                                            fontSize = 9.5.sp,
                                            color = if (isFav) StbColors.GoldLight else Color(0xAAFFFFFF)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 7. VISIBLE ELEMENTS (Exact 10 Toggles + Auto-Boot DVB)
 * ============================================================================ */
private data class VisToggleItem(
    val label: String,
    val checked: Boolean,
    val updater: (VisibleElementsConfig) -> VisibleElementsConfig
)

@Composable
private fun VisibleElementsPage(
    settings: StbLauncherSettings,
    onUpdateVisibleElements: ((VisibleElementsConfig) -> VisibleElementsConfig) -> Unit,
    onToggleAutoBootDvb: () -> Unit
) {
    val strings = LocalStbStrings.current
    val v = settings.visibleElements

    val toggles = listOf(
        VisToggleItem(strings.visPrayer, v.showPrayer) { cfg -> cfg.copy(showPrayer = !cfg.showPrayer) },
        VisToggleItem(strings.visWeather, v.showWeather) { cfg -> cfg.copy(showWeather = !cfg.showWeather) },
        VisToggleItem(strings.visDate, v.showDate) { cfg -> cfg.copy(showDate = !cfg.showDate) },
        VisToggleItem(strings.visClock, v.showClock) { cfg -> cfg.copy(showClock = !cfg.showClock) },
        VisToggleItem(strings.visClock12, v.use12HourClock) { cfg -> cfg.copy(use12HourClock = !cfg.use12HourClock) },
        VisToggleItem(strings.visNetUsb, v.showNetworkAndUsb) { cfg -> cfg.copy(showNetworkAndUsb = !cfg.showNetworkAndUsb) },
        VisToggleItem(strings.visDhikr, v.showDhikr) { cfg -> cfg.copy(showDhikr = !cfg.showDhikr) },
        VisToggleItem(strings.visAutoScroll, v.autoScrollCards) { cfg -> cfg.copy(autoScrollCards = !cfg.autoScrollCards) },
        VisToggleItem(strings.visPrayerAlert, v.prayerAlertOverlay) { cfg -> cfg.copy(prayerAlertOverlay = !cfg.prayerAlertOverlay) },
        VisToggleItem(strings.visPrayerSound, v.prayerAlertSound) { cfg -> cfg.copy(prayerAlertSound = !cfg.prayerAlertSound) }
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        item {
            Text(text = strings.navVisibleElements, color = StbColors.GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        items(toggles) { item ->
            SettingsToggleRow(
                label = item.label,
                checked = item.checked,
                onToggle = { onUpdateVisibleElements(item.updater) }
            )
        }
        item {
            SettingsToggleRow(
                label = strings.autoBootDvbToggle,
                checked = settings.autoBootToDvb,
                onToggle = onToggleAutoBootDvb
            )
        }
    }
}

/* ============================================================================
 * 8. FAVORITES MANAGER (Pinned Dock Apps vs Remaining Apps)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FavoritesManagerPage(
    dockApps: List<AppItem>,
    remainingApps: List<AppItem>,
    onToggleFavoriteApp: (String) -> Unit
) {
    val strings = LocalStbStrings.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(text = strings.favoritesPinnedHeader, color = StbColors.GoldLight, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
        items(dockApps.chunked(4)) { row ->
            AppToggleGridRow(row, isPinned = true, onToggleFavoriteApp = onToggleFavoriteApp)
        }
        item {
            Text(text = strings.remainingAppsHeader, color = Color(0xFFBAE6FD), fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
        items(remainingApps.chunked(4)) { row ->
            AppToggleGridRow(row, isPinned = false, onToggleFavoriteApp = onToggleFavoriteApp)
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AppToggleGridRow(
    apps: List<AppItem>,
    isPinned: Boolean,
    onToggleFavoriteApp: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        apps.forEach { app ->
            Surface(
                onClick = { onToggleFavoriteApp(app.packageName) },
                modifier = Modifier.weight(1f),
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = if (isPinned) Color(0x44F59E0B) else Color(0x1EFFFFFF),
                    contentColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedContentColor = Color(0xFF0A1628)
                )
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val img = app.icon ?: app.banner
                    if (img != null) {
                        Image(bitmap = img, contentDescription = app.label, contentScale = ContentScale.Crop, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)))
                    }
                    Text(
                        text = "${if (isPinned) "★ " else "+ "}${app.label}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/* ============================================================================
 * 9. FONT & LANGUAGE (العربية / English + 6 Font Preview Cards)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FontAndLanguagePage(
    settings: StbLauncherSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectFontChoice: (LauncherFontChoice) -> Unit
) {
    val strings = LocalStbStrings.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(text = strings.languageSection, color = StbColors.GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == settings.language
                    SettingsActionPill(
                        label = if (lang == AppLanguage.ARABIC) strings.arabicOption else strings.englishOption,
                        bg = if (selected) Color.White else Color(0x24FFFFFF),
                        fg = if (selected) Color(0xFF0A1628) else Color.White,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectLanguage(lang) }
                    )
                }
            }
        }
        item {
            Text(text = strings.fontSection, color = StbColors.GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        items(LauncherFontChoice.entries.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { font ->
                    val selected = font == settings.fontChoice
                    Surface(
                        onClick = { onSelectFontChoice(font) },
                        modifier = Modifier.weight(1f),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(BorderStroke(if (selected) 2.dp else 1.dp, if (selected) StbColors.GoldLight else Color(0x30FFFFFF)), shape = RoundedCornerShape(14.dp)),
                            focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(14.dp))
                        ),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (selected) Color(0xFF1E3A8A) else Color(0x20FFFFFF),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0A1628)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${if (selected) "✓ " else ""}${font.displayName}",
                                fontSize = 12.sp,
                                color = if (selected) StbColors.GoldLight else Color(0xFFBAE6FD),
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = strings.fontSampleText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (checked) Color(0x3816A34A) else Color(0x1CFFFFFF),
            contentColor = Color.White,
            focusedContainerColor = Color.White,
            focusedContentColor = Color(0xFF0A1628)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (checked) Color(0xFF22C55E) else Color(0x44FFFFFF))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (checked) "ON" else "OFF",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsActionPill(
    label: String,
    bg: Color,
    modifier: Modifier = Modifier,
    fg: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = bg,
            contentColor = fg,
            focusedContainerColor = StbColors.GoldLight,
            focusedContentColor = Color(0xFF0A1628)
        )
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}
