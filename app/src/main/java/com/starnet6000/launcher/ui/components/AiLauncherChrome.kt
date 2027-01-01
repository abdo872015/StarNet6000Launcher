package com.starnet6000.launcher.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.MovieGuideItem
import com.starnet6000.launcher.model.NetworkType
import com.starnet6000.launcher.model.SidebarAction
import com.starnet6000.launcher.ui.StbUiState
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Right vertical 10-button navigation rail matching the user's real TV screenshots:
 * الدليل، القنوات، الأقمار، السيرفرات، الملفات، DVB، راديو، التطبيقات، أندرويد، الإعدادات
 * Adapts styling to the active screen theme (Ticket red rail, Stadium navy circles, Paper Cut warm circles, etc.)
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AiRightSidebar(
    themeStyle: LauncherThemeStyle,
    isRadioPlaying: Boolean,
    onSidebarAction: (SidebarAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStbStrings.current
    val items = remember {
        listOf(
            SidebarAction.EPG to Icons.Rounded.MenuBook,
            SidebarAction.CHANNELS to Icons.Rounded.LiveTv,
            SidebarAction.SATELLITES to Icons.Rounded.Public,
            SidebarAction.SERVERS to Icons.Rounded.Dns,
            SidebarAction.FILES to Icons.Rounded.Folder,
            SidebarAction.DVB to Icons.Rounded.SatelliteAlt,
            SidebarAction.RADIO to Icons.Rounded.Radio,
            SidebarAction.APPS to Icons.Rounded.Apps,
            SidebarAction.ANDROID_SETTINGS to Icons.Rounded.Android,
            SidebarAction.SETTINGS to Icons.Rounded.Settings
        )
    }

    val railColors = when (themeStyle) {
        LauncherThemeStyle.TICKET -> listOf(Color(0xFF7F1D1D), Color(0xFF450A0A))
        LauncherThemeStyle.STADIUM -> listOf(Color(0xFF0A1628), Color(0xFF060E1B))
        LauncherThemeStyle.THEATER -> listOf(Color(0xFF4C0519), Color(0xFF1F030A))
        LauncherThemeStyle.PAPER_CUT -> listOf(Color(0xFF9A3412), Color(0xFF431407))
        LauncherThemeStyle.SIMPLE -> listOf(Color(0xFF1E293B), Color(0xFF0F172A))
        LauncherThemeStyle.RAMADAN -> listOf(Color(0xFF064E3B), Color(0xFF022C22))
        else -> listOf(Color(0xFF181C2E), Color(0xFF0B0E18))
    }

    val circularStyle = themeStyle == LauncherThemeStyle.STADIUM || themeStyle == LauncherThemeStyle.PAPER_CUT
    val buttonShape = if (circularStyle) RoundedCornerShape(18.dp) else RoundedCornerShape(10.dp)

    Column(
        modifier = modifier
            .width(74.dp)
            .fillMaxHeight()
            .background(Brush.verticalGradient(railColors))
            .border(1.dp, Color(0x24FFFFFF))
            .padding(horizontal = 5.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(items, key = { it.first.name }) { (action, icon) ->
                val activeRadio = action == SidebarAction.RADIO && isRadioPlaying
                val defaultBg = when {
                    activeRadio -> Color(0xFFF97316)
                    themeStyle == LauncherThemeStyle.STADIUM -> Color(0xFF132238)
                    themeStyle == LauncherThemeStyle.TICKET -> Color(0xFFF9F2E2)
                    themeStyle == LauncherThemeStyle.PAPER_CUT -> Color(0xFFFFF7ED)
                    else -> Color(0xFFF4EBD5)
                }
                val defaultFg = when {
                    activeRadio -> Color.White
                    themeStyle == LauncherThemeStyle.STADIUM -> Color(0xFFE2E8F0)
                    else -> Color(0xFF141722)
                }

                Surface(
                    onClick = { onSidebarAction(action) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ClickableSurfaceDefaults.shape(buttonShape),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.08f),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = defaultBg,
                        contentColor = defaultFg,
                        focusedContainerColor = StbColors.GoldLight,
                        focusedContentColor = Color(0xFF0E1018)
                    ),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(
                            BorderStroke(1.dp, if (themeStyle == LauncherThemeStyle.STADIUM) Color(0x4060A5FA) else Color(0x22000000)),
                            shape = buttonShape
                        ),
                        focusedBorder = Border(BorderStroke(2.dp, Color.White), shape = buttonShape)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = strings.sidebarLabel(action),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.sidebarLabel(action),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Text(
            text = "StarNet\n6000 X5M",
            color = Color(0xB8FDE68A),
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 9.sp
        )
    }
}

/**
 * Exact Top Status Bar matching user's TV screenshots and respecting all 10 VisibleElementsConfig toggles:
 * Greeting (مرحباً كارلا الشقية) • Hourly Dhikr • USB • Internet • Next Prayer • Weather • Date • Clock
 */
@Composable
fun AiPrayerTopBar(
    uiState: StbUiState,
    modifier: Modifier = Modifier
) {
    val strings = LocalStbStrings.current
    val settings = uiState.settings
    val vis = settings.visibleElements
    val language = settings.language

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val locale = remember(language) {
        if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    }
    val clockFmt = remember(vis.use12HourClock, locale) {
        SimpleDateFormat(if (vis.use12HourClock) "h:mm a" else "HH:mm", locale)
    }
    val dateFmt = remember(locale) { SimpleDateFormat("EEEE d MMMM", locale) }
    val clockStr = remember(nowMillis, clockFmt) { clockFmt.format(Date(nowMillis)) }
    val dateStr = remember(nowMillis, dateFmt) { dateFmt.format(Date(nowMillis)) }

    val prayerName = if (language == AppLanguage.ARABIC) {
        uiState.prayerInfo.nextPrayerNameAr
    } else {
        uiState.prayerInfo.nextPrayerNameEn
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Start: Greeting + Optional Hourly Dhikr
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            val displayGreeting = if (settings.userName.isNotBlank()) {
                "${strings.greetingPrefix} ${settings.userName}"
            } else {
                strings.greetingPrefix
            }
            Text(
                text = displayGreeting,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (vis.showDhikr && uiState.hourlyDhikr.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x45000000))
                        .border(1.dp, Color(0x30FDE68A), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = uiState.hourlyDhikr,
                        color = StbColors.GoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Center-End: USB + Network + Prayer + Weather + Date + Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (vis.showNetworkAndUsb) {
                if (uiState.hardwareInfo.usbMounted) {
                    TopStatusBadge(
                        icon = Icons.Rounded.Usb,
                        tint = StbColors.Emerald,
                        text = "${strings.usbLabelTop} ${strings.usbConnectedTop}"
                    )
                }
                val isOnline = uiState.hardwareInfo.networkType != NetworkType.OFFLINE
                TopStatusBadge(
                    icon = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    tint = if (isOnline) StbColors.Emerald else StbColors.Rose,
                    text = if (isOnline) "${strings.internetLabelTop} ${strings.connectedWord}" else strings.offline
                )
            }

            if (vis.showPrayer) {
                TopStatusBadge(
                    icon = Icons.Rounded.Mosque,
                    tint = StbColors.GoldLight,
                    text = "$prayerName ${uiState.prayerInfo.nextPrayerTime}"
                )
            }

            if (vis.showWeather) {
                TopStatusBadge(
                    icon = Icons.Rounded.WbSunny,
                    tint = Color(0xFFFBBF24),
                    text = "${strings.cityShort(settings.prayerCity, language)} ${uiState.weatherInfo.temperatureC}°"
                )
            }

            if (vis.showDate) {
                Text(
                    text = dateStr,
                    color = Color(0xE6FFFFFF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            if (vis.showClock) {
                Text(
                    text = clockStr,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TopStatusBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x4D000000))
            .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * Live Channel PiP preview box — clicking launches the bound DVB-S2X/T2 Live TV app fullscreen.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LiveChannelPipCard(
    channelNumber: String,
    channelName: String,
    programTitle: String,
    dvbAppLabel: String?,
    height: Dp = 170.dp,
    onOpenFullscreenDvb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStbStrings.current
    Surface(
        onClick = onOpenFullscreenDvb,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(2.dp, Color(0xCCFFFFFF)), shape = RoundedCornerShape(14.dp)),
            focusedBorder = Border(BorderStroke(3.dp, StbColors.GoldLight), shape = RoundedCornerShape(14.dp))
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = Glow(elevationColor = StbColors.Gold.copy(alpha = 0.65f), elevation = 16.dp)
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color(0xFF0E1726),
            focusedContainerColor = Color(0xFF0E1726)
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StbColors.Rose)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(text = "LIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    Text(
                        text = "$channelName • $programTitle",
                        color = Color(0xFF111827),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = channelNumber,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF064E3B), Color(0xFF0F172A), Color(0xFF0C4A6E))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tv,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = dvbAppLabel ?: strings.liveTunerLabel,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = strings.liveChannelFullscreenHint,
                        color = StbColors.GoldLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Horizontal Favorite Apps strip
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FavoriteAppsPillStrip(
    apps: List<AppItem>,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) return

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    ) {
        items(apps, key = { "fav_pill_${it.packageName}" }) { app ->
            Surface(
                onClick = { onLaunchApp(app) },
                onLongClick = { onOpenAppMenu(app) },
                modifier = Modifier
                    .width(76.dp)
                    .height(44.dp)
                    .onPreviewKeyEvent { ev ->
                        val native = ev.nativeKeyEvent
                        if (native.action == KeyEvent.ACTION_DOWN && native.keyCode == KeyEvent.KEYCODE_MENU) {
                            onOpenAppMenu(app)
                            true
                        } else {
                            false
                        }
                    },
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.12f),
                border = ClickableSurfaceDefaults.border(
                    border = Border(BorderStroke(1.dp, Color(0x30FFFFFF)), shape = RoundedCornerShape(10.dp)),
                    focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(10.dp))
                ),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = Color(0xFF141B2D),
                    focusedContainerColor = Color(0xFF1E293B)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(app.accentColor.copy(alpha = 0.85f), Color(0xFF0F172A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val img = app.banner ?: app.icon
                    if (img != null) {
                        Image(
                            bitmap = img,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (app.banner != null) 70.dp else 30.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Text(
                            text = app.label.take(4),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MoviePosterCard(
    movie: MovieGuideItem,
    isSelected: Boolean,
    width: Dp = 116.dp,
    height: Dp = 142.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .width(width)
            .height(height),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.09f),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                BorderStroke(if (isSelected) 2.5.dp else 1.dp, if (isSelected) StbColors.GoldLight else Color(0x38FFFFFF)),
                shape = RoundedCornerShape(12.dp)
            ),
            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(12.dp))
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = movie.colorEnd,
            focusedContainerColor = movie.colorEnd
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(movie.colorStart, movie.colorEnd)))
        ) {
            if (!movie.posterUrl.isNullOrBlank()) {
                coil.compose.AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x55000000), Color.Transparent, Color(0xE004060C))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (movie.isLiveNow) Color(0xFFDC2626) else Color(0xCC000000))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (movie.isLiveNow) "الآن" else movie.tag,
                            color = if (movie.isLiveNow) Color.White else StbColors.GoldLight,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xB8000000))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(text = movie.time, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column {
                    Text(
                        text = movie.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 13.sp
                    )
                    Text(
                        text = "${movie.channel} • ${movie.satellite}",
                        color = Color(0xE6FDE68A),
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Renders real football team crest PNG via Coil AsyncImage with a crisp fallback club shield.
 */
@Composable
fun TeamCrestBadge(
    teamName: String,
    logoUrl: String?,
    fallbackColor: Color,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (logoUrl.isNullOrBlank()) fallbackColor else Color(0x33FFFFFF))
            .border(1.5.dp, Color(0xAAFFFFFF), CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUrl.isNullOrBlank()) {
            coil.compose.AsyncImage(
                model = logoUrl,
                contentDescription = teamName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = teamName.take(2),
                color = Color.White,
                fontSize = (size.value * 0.28f).sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
