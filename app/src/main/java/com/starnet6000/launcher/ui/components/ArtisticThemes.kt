package com.starnet6000.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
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
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.model.MatchItem
import com.starnet6000.launcher.model.MovieGuideItem
import com.starnet6000.launcher.model.SidebarAction
import com.starnet6000.launcher.ui.StbUiState
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArtisticThemeHost(
    uiState: StbUiState,
    onOpenFullscreenDvb: () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onSelectMatch: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    onSidebarAction: (SidebarAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedMovie = uiState.movies.getOrElse(uiState.selectedMovieIndex) { uiState.movies.first() }
    val selectedMatch = uiState.matches.getOrElse(uiState.selectedMatchIndex) { uiState.matches.first() }

    // Respect autoScrollCards & reduceMotion toggles
    LaunchedEffect(
        uiState.settings.themeStyle,
        uiState.settings.visibleElements.autoScrollCards,
        uiState.settings.reduceMotion,
        uiState.movies.size,
        uiState.matches.size
    ) {
        if (!uiState.settings.visibleElements.autoScrollCards || uiState.settings.reduceMotion) return@LaunchedEffect
        while (true) {
            delay(12_000L)
            if (uiState.settings.themeStyle == LauncherThemeStyle.STADIUM && uiState.matches.size > 1) {
                onSelectMatch((uiState.selectedMatchIndex + 1) % uiState.matches.size)
            } else if (uiState.movies.size > 1) {
                onSelectMovie((uiState.selectedMovieIndex + 1) % uiState.movies.size)
            }
        }
    }

    val channelNumber = (20 + uiState.selectedMovieIndex).toString()
    val channelName = if (uiState.settings.themeStyle == LauncherThemeStyle.STADIUM) {
        selectedMatch.channel
    } else {
        selectedMovie.channel
    }
    val programTitle = if (uiState.settings.themeStyle == LauncherThemeStyle.STADIUM) {
        "${selectedMatch.homeTeam} × ${selectedMatch.awayTeam}"
    } else {
        "${selectedMovie.title} • ${selectedMovie.time}"
    }

    val topBar: @Composable () -> Unit = {
        AiPrayerTopBar(uiState = uiState)
    }

    val pipCard: @Composable (Boolean) -> Unit = { compact ->
        LiveChannelPipCard(
            channelNumber = channelNumber,
            channelName = channelName,
            programTitle = programTitle,
            dvbAppLabel = uiState.dvbApp?.label,
            height = if (compact) 136.dp else 166.dp,
            onOpenFullscreenDvb = onOpenFullscreenDvb
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (uiState.settings.themeStyle) {
            LauncherThemeStyle.TICKET -> TicketThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(false) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.THEATER -> TheaterThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(false) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.PAPER_CUT -> PaperCutThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.STADIUM -> StadiumThemeLayout(
                uiState = uiState,
                match = selectedMatch,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMatch = onSelectMatch,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.KIOSK -> KioskThemeLayout(
                uiState = uiState,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.STREET_SIGNS -> StreetSignsThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu,
                onSidebarAction = onSidebarAction
            )

            LauncherThemeStyle.CINEMA_REEL -> CinemaReelThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu,
                onSidebarAction = onSidebarAction
            )

            LauncherThemeStyle.RAMADAN -> RamadanThemeLayout(
                uiState = uiState,
                topBar = topBar,
                pipCard = { pipCard(false) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.ARCH -> ArchThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.SIMPLE -> SimpleThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(false) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )

            LauncherThemeStyle.WHEEL -> WheelThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu,
                onOpenGuide = { onSidebarAction(SidebarAction.EPG) }
            )

            LauncherThemeStyle.RETRO_TV -> RetroTvThemeLayout(
                uiState = uiState,
                movie = selectedMovie,
                topBar = topBar,
                pipCard = { pipCard(true) },
                onSelectMovie = onSelectMovie,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )
        }
    }
}

/* ============================================================================
 * 1. TICKET THEME ("التذكرة" — Perforated Cream Ticket + Arabic Plot + 35mm Strip)
 * ============================================================================ */
@Composable
private fun TicketThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF7C1622), Color(0xFF470B14), Color(0xFF22050A))
                )
            )
    ) {
        topBar()

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Perforated Vintage Cream Ticket with Movie Poster, Plot & Detached Stub
            Row(
                modifier = Modifier
                    .weight(1.55f)
                    .height(216.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF6ECDA))
                    .border(2.dp, Color(0xFFD6C29F), RoundedCornerShape(18.dp))
            ) {
                // Main ticket body
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoviePosterCard(
                        movie = movie,
                        isSelected = true,
                        width = 112.dp,
                        height = 178.dp,
                        onClick = {}
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF991B1B))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = movie.channel, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF1E293B))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(text = movie.satellite, color = StbColors.GoldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = movie.title,
                            color = Color(0xFF1C1917),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (uiState.settings.language == AppLanguage.ARABIC) movie.metaAr else movie.metaEn,
                            color = Color(0xFF78350F),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = movie.plotAr,
                            color = Color(0xFF44403C),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Perforated dashed tear-line
                Canvas(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .padding(vertical = 10.dp)
                ) {
                    drawLine(
                        color = Color(0xFFA8A29E),
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                // Detached ticket stub
                Column(
                    modifier = Modifier
                        .width(106.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFEDE0C8))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.ticketTimeLabel,
                        color = Color(0xFF78350F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = movie.time,
                        color = Color(0xFF991B1B),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = movie.statusAr,
                        color = Color(0xFF44403C),
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1C1917)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "||| || ||| ||", color = Color(0xFFF6ECDA), fontSize = 10.sp)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(0.95f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pipCard()
            }
        }

        // Perforated 35mm Filmstrip along the bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF110709))
                .padding(vertical = 6.dp)
        ) {
            FilmSprocketsRow()
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(uiState.movies, key = { idx, it -> "tkt_${idx}_${it.id}" }) { idx, item ->
                    MoviePosterCard(
                        movie = item,
                        isSelected = idx == uiState.selectedMovieIndex,
                        width = 108.dp,
                        height = 122.dp,
                        onClick = { onSelectMovie(idx) }
                    )
                }
            }
            FilmSprocketsRow()
        }

        FavoriteAppsPillStrip(
            apps = uiState.dockApps,
            onLaunchApp = onLaunchApp,
            onOpenAppMenu = onOpenAppMenu
        )
    }
}

@Composable
private fun FilmSprocketsRow() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .padding(horizontal = 12.dp)
    ) {
        val step = 28f
        var x = 0f
        while (x < size.width - 14f) {
            drawRoundRect(
                color = Color(0x55F6ECDA),
                topLeft = Offset(x, 1f),
                size = Size(14f, 6f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            x += step
        }
    }
}

/* ============================================================================
 * 2. THEATER THEME ("المسرح" — Animated Red Curtains + Spotlight Center Stage)
 * ============================================================================ */
@Composable
private fun TheaterThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    val strings = LocalStbStrings.current
    var curtainsOpened by remember { mutableStateOf(uiState.settings.reduceMotion) }
    LaunchedEffect(uiState.settings.reduceMotion) {
        if (uiState.settings.reduceMotion) {
            curtainsOpened = true
        } else {
            curtainsOpened = false
            delay(120L)
            curtainsOpened = true
        }
    }

    val curtainFraction by animateFloatAsState(
        targetValue = if (curtainsOpened) 0.12f else 0.50f,
        animationSpec = tween(
            durationMillis = if (uiState.settings.reduceMotion) 0 else 900,
            easing = FastOutSlowInEasing
        ),
        label = "theater_curtain"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF450A0A), Color(0xFF1F0409), Color(0xFF0A0204))
                )
            )
    ) {
        // Spotlight glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x40FDE68A), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.width * 0.38f
                )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            topBar()

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spotlight Poster + Stage Info
                Row(
                    modifier = Modifier
                        .weight(1.45f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x99160408))
                        .border(1.5.dp, Color(0x55FDE68A), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoviePosterCard(
                        movie = movie,
                        isSelected = true,
                        width = 132.dp,
                        height = 192.dp,
                        onClick = {}
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.theaterTonightBadge,
                            color = StbColors.GoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = movie.title,
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2
                        )
                        Text(
                            text = "${movie.channel} • ${movie.satellite} • ${movie.time}",
                            color = Color(0xFFFED7AA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = movie.plotAr,
                            color = Color(0xFFD6D3D1),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(modifier = Modifier.weight(0.95f)) { pipCard() }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(uiState.movies, key = { idx, it -> "th_${idx}_${it.id}" }) { idx, item ->
                    MoviePosterCard(
                        movie = item,
                        isSelected = idx == uiState.selectedMovieIndex,
                        width = 104.dp,
                        height = 118.dp,
                        onClick = { onSelectMovie(idx) }
                    )
                }
            }

            FavoriteAppsPillStrip(
                apps = uiState.dockApps,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )
        }

        // Animated Left & Right Red Velvet Curtains
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(curtainFraction)
                .align(Alignment.CenterStart)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFF450A0A))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(curtainFraction)
                .align(Alignment.CenterEnd)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF450A0A), Color(0xFFB91C1C), Color(0xFF7F1D1D))
                    )
                )
        )
    }
}

/* ============================================================================
 * 3. PAPER CUT THEME ("الورق المقصوص" — Layered Orange Wavy Paper + Fanned Posters)
 * ============================================================================ */
@Composable
private fun PaperCutThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF7C2D12))
    ) {
        // Layered Paper-Cut Organic Waves
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val wave1 = Path().apply {
                moveTo(0f, h * 0.28f)
                cubicTo(w * 0.30f, h * 0.14f, w * 0.65f, h * 0.42f, w, h * 0.24f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave1, color = Color(0xFFC2410C))

            val wave2 = Path().apply {
                moveTo(0f, h * 0.50f)
                cubicTo(w * 0.28f, h * 0.64f, w * 0.68f, h * 0.36f, w, h * 0.54f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave2, color = Color(0xFFEA580C))

            val wave3 = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.35f, h * 0.60f, w * 0.72f, h * 0.84f, w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave3, color = Color(0xFFF97316))

            val wave4 = Path().apply {
                moveTo(0f, h * 0.86f)
                cubicTo(w * 0.40f, h * 0.94f, w * 0.75f, h * 0.80f, w, h * 0.90f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave4, color = Color(0xFF431407))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            topBar()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.4f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x993B1306))
                        .border(1.5.dp, Color(0x66FED7AA), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "${movie.channel} • ${movie.satellite} • ${movie.time}",
                        color = Color(0xFFFED7AA),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = movie.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                    Text(
                        text = movie.plotAr,
                        color = Color(0xFFFFEDD5),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(modifier = Modifier.weight(0.95f)) { pipCard() }
            }

            // Fanned Angled Paper-Cut Posters Strip
            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(uiState.movies, key = { idx, it -> "pc_${idx}_${it.id}" }) { idx, item ->
                    val tilt = if (uiState.settings.reduceMotion) 0f else if (idx % 2 == 0) -4.5f else 4.5f
                    val selected = idx == uiState.selectedMovieIndex
                    MoviePosterCard(
                        movie = item,
                        isSelected = selected,
                        width = if (selected) 128.dp else 112.dp,
                        height = if (selected) 166.dp else 148.dp,
                        onClick = { onSelectMovie(idx) },
                        modifier = Modifier.graphicsLayer {
                            rotationZ = if (selected) 0f else tilt
                        }
                    )
                }
            }

            FavoriteAppsPillStrip(
                apps = uiState.dockApps,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )
        }
    }
}

/* ============================================================================
 * 4. STADIUM THEME ("الملعب" — Green Pitch + Flip-Clock Scoreboard + Split-Shield Cards)
 * ============================================================================ */
private val SplitShieldShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.08f, 0f)
    lineTo(w * 0.92f, 0f)
    lineTo(w, h * 0.14f)
    lineTo(w, h * 0.72f)
    lineTo(w * 0.50f, h)
    lineTo(0f, h * 0.72f)
    lineTo(0f, h * 0.14f)
    close()
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StadiumThemeLayout(
    uiState: StbUiState,
    match: MatchItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMatch: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14532D))
    ) {
        // Mowed green grass stripes + white pitch markings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stripeCount = 12
            val stripeWidth = size.width / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = if (i % 2 == 0) Color(0xFF15803D) else Color(0xFF166534),
                    topLeft = Offset(i * stripeWidth, 0f),
                    size = Size(stripeWidth + 1f, size.height)
                )
            }
            // Pitch outer line & center circle
            drawRect(
                color = Color(0x45FFFFFF),
                topLeft = Offset(24f, 52f),
                size = Size(size.width - 48f, size.height - 80f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            drawLine(
                color = Color(0x45FFFFFF),
                start = Offset(size.width / 2f, 52f),
                end = Offset(size.width / 2f, size.height - 28f),
                strokeWidth = 3f
            )
            drawCircle(
                color = Color(0x45FFFFFF),
                radius = size.height * 0.22f,
                center = Offset(size.width / 2f, size.height * 0.46f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            drawCircle(
                color = Color(0x66FFFFFF),
                radius = 5f,
                center = Offset(size.width / 2f, size.height * 0.46f)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            topBar()

            // Center Flip-Clock Scoreboard + Live Channel PiP
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dark Navy Flip-Clock Stadium Scoreboard
                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xF00B1528), Color(0xF4060C18))
                            )
                        )
                        .border(2.dp, Color(0x6638BDF8), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = match.league,
                            color = StbColors.GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E3A8A))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${match.channel} • ${match.satelliteAr}",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Home Team
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            TeamCrestBadge(
                                teamName = match.homeTeam,
                                logoUrl = match.homeLogoUrl,
                                fallbackColor = match.homeColor,
                                size = 56.dp
                            )
                            Text(
                                text = match.homeTeam,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Mechanical Flip-Clock Digits (e.g., 15 : 50 or 2 - 1)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FlipClockDigitCard(match.flipLeft)
                                Text(
                                    text = ":",
                                    color = StbColors.GoldLight,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black
                                )
                                FlipClockDigitCard(match.flipRight)
                            }
                            Text(
                                text = match.statusLabel,
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Away Team
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            TeamCrestBadge(
                                teamName = match.awayTeam,
                                logoUrl = match.awayLogoUrl,
                                fallbackColor = match.awayColor,
                                size = 56.dp
                            )
                            Text(
                                text = match.awayTeam,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(0.9f)) { pipCard() }
            }

            // Two-Tone Split-Shield Match Cards along the bottom (matching user's TV photo!)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(uiState.matches, key = { idx, it -> "st_${idx}_${it.id}" }) { idx, mt ->
                    val selected = idx == uiState.selectedMatchIndex
                    val isFavClub = mt.homeClubId in uiState.settings.favoriteClubIds ||
                        mt.awayClubId in uiState.settings.favoriteClubIds
                    Surface(
                        onClick = { onSelectMatch(idx) },
                        modifier = Modifier
                            .width(142.dp)
                            .height(114.dp),
                        shape = ClickableSurfaceDefaults.shape(SplitShieldShape),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.10f),
                        border = ClickableSurfaceDefaults.border(
                            border = Border(
                                BorderStroke(if (selected) 2.5.dp else 1.5.dp, if (selected) StbColors.GoldLight else Color(0x88FFFFFF)),
                                shape = SplitShieldShape
                            ),
                            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = SplitShieldShape)
                        ),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Vertical two-tone split matching both clubs' jerseys!
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(mt.homeColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(mt.awayColor)
                                )
                            }
                            // Subtle dark bottom gradient for crisp text
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x22000000), Color(0x88000000))
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isFavClub) "★ ${mt.league}" else mt.league,
                                    color = if (isFavClub) StbColors.GoldLight else Color.White,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TeamCrestBadge(mt.homeTeam, mt.homeLogoUrl, mt.homeColor, size = 34.dp)
                                    TeamCrestBadge(mt.awayTeam, mt.awayLogoUrl, mt.awayColor, size = 34.dp)
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xDD0B1528))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = mt.scoreOrTime,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FavoriteAppsPillStrip(
                apps = uiState.dockApps,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu
            )
        }
    }
}

@Composable
private fun FlipClockDigitCard(value: String) {
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF172554))
            .border(1.5.dp, Color(0x8060A5FA), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black
        )
        // Center mechanical flip split line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(Color(0xAA020617))
                .align(Alignment.Center)
        )
    }
}

/* ============================================================================
 * 5. KIOSK THEME ("الكشك")
 * ============================================================================ */
@Composable
private fun KioskThemeLayout(
    uiState: StbUiState,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))))
    ) {
        // Red & Cream Kiosk Awning Stripes
        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
            val count = 16
            val w = size.width / count
            for (i in 0 until count) {
                drawRect(
                    color = if (i % 2 == 0) Color(0xFFDC2626) else Color(0xFFFEF3C7),
                    topLeft = Offset(i * w, 0f),
                    size = Size(w + 1f, size.height)
                )
            }
        }
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1.55f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(uiState.movies, key = { idx, it -> "kiosk_${idx}_${it.id}" }) { idx, item ->
                    MoviePosterCard(
                        movie = item,
                        isSelected = idx == uiState.selectedMovieIndex,
                        width = 132.dp,
                        height = 200.dp,
                        onClick = { onSelectMovie(idx) }
                    )
                }
            }
            Box(modifier = Modifier.weight(0.85f)) { pipCard() }
        }
        FavoriteAppsPillStrip(
            apps = uiState.dockApps,
            onLaunchApp = onLaunchApp,
            onOpenAppMenu = onOpenAppMenu
        )
    }
}

/* ============================================================================
 * 6. STREET SIGNS THEME ("لافتات الشارع" — Night City Neon Highway Signposts)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StreetSignsThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    onSidebarAction: (SidebarAction) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A192F), Color(0xFF040B16))))
    ) {
        topBar()

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Highway Signpost Column
            Column(
                modifier = Modifier.weight(1.35f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Green Highway Direction Sign
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF065F46))
                        .border(2.5.dp, Color.White, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoviePosterCard(movie, true, width = 84.dp, height = 114.dp, onClick = {})
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "↖ ${movie.channel} (${movie.satellite})", color = StbColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(text = movie.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        Text(text = movie.plotAr, color = Color(0xFFD1FAE5), fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Blue & Yellow Street Sign Shortcuts
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StreetSignBadge(
                        text = "➜ ${strings.sideEpg}",
                        bg = Color(0xFF1D4ED8),
                        fg = Color.White,
                        onClick = { onSidebarAction(SidebarAction.EPG) },
                        modifier = Modifier.weight(1f)
                    )
                    StreetSignBadge(
                        text = "➜ ${strings.sideSatellites}",
                        bg = Color(0xFFEAB308),
                        fg = Color(0xFF0F172A),
                        onClick = { onSidebarAction(SidebarAction.SATELLITES) },
                        modifier = Modifier.weight(1f)
                    )
                    StreetSignBadge(
                        text = "➜ ${strings.sideRadio}",
                        bg = Color(0xFFEA580C),
                        fg = Color.White,
                        onClick = { onSidebarAction(SidebarAction.RADIO) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Box(modifier = Modifier.weight(0.95f)) { pipCard() }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "ss_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 104.dp, height = 118.dp, onClick = { onSelectMovie(idx) })
            }
        }

        FavoriteAppsPillStrip(
            apps = uiState.dockApps,
            onLaunchApp = onLaunchApp,
            onOpenAppMenu = onOpenAppMenu
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StreetSignBadge(
    text: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(2.dp, Color.White), shape = RoundedCornerShape(10.dp)),
            focusedBorder = Border(BorderStroke(3.dp, StbColors.GoldLight), shape = RoundedCornerShape(10.dp))
        ),
        colors = ClickableSurfaceDefaults.colors(containerColor = bg, contentColor = fg, focusedContainerColor = Color.White, focusedContentColor = Color(0xFF0F172A))
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 8.dp)
        )
    }
}

/* ============================================================================
 * 7. CINEMA REEL THEME ("بكرة السينما")
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CinemaReelThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    onSidebarAction: (SidebarAction) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF27272A), Color(0xFF09090B))))
    ) {
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Film Reel Visual + Movie Info
            Row(
                modifier = Modifier
                    .weight(1.45f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF18181B))
                    .border(1.5.dp, Color(0x55F59E0B), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(110.dp)) {
                    drawCircle(color = Color(0xFF3F3F46), radius = size.minDimension / 2f)
                    drawCircle(color = Color(0xFFF59E0B), radius = size.minDimension / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
                    for (i in 0 until 6) {
                        val a = i * (PI / 3.0)
                        val cx = size.width / 2f + (size.minDimension * 0.28f * cos(a)).toFloat()
                        val cy = size.height / 2f + (size.minDimension * 0.28f * sin(a)).toFloat()
                        drawCircle(color = Color(0xFF09090B), radius = 14f, center = Offset(cx, cy))
                    }
                    drawCircle(color = Color(0xFFF59E0B), radius = 12f)
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                    Text(text = "${movie.channel} • ${movie.time}", color = StbColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = movie.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Text(text = movie.plotAr, color = Color(0xFFD4D4D8), fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReelActionChip(Icons.Rounded.LiveTv, strings.sideChannels) { onSidebarAction(SidebarAction.CHANNELS) }
                        ReelActionChip(Icons.Rounded.Radio, strings.sideRadio) { onSidebarAction(SidebarAction.RADIO) }
                        ReelActionChip(Icons.Rounded.Settings, strings.sideSettings) { onSidebarAction(SidebarAction.SETTINGS) }
                    }
                }
            }
            Box(modifier = Modifier.weight(0.95f)) { pipCard() }
        }

        FilmSprocketsRow()
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "cr_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 104.dp, height = 118.dp, onClick = { onSelectMovie(idx) })
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ReelActionChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color(0x28FFFFFF), contentColor = Color.White, focusedContainerColor = StbColors.GoldLight, focusedContentColor = Color.Black)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, modifier = Modifier.size(13.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/* ============================================================================
 * 8. RAMADAN THEME ("رمضان" — Emerald & Gold Crescent + Maghrib Countdown)
 * ============================================================================ */
@Composable
private fun RamadanThemeLayout(
    uiState: StbUiState,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    val strings = LocalStbStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF021612))))
    ) {
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x88022C22))
                    .border(2.dp, StbColors.GoldLight, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.NightsStay, null, tint = StbColors.GoldLight, modifier = Modifier.size(34.dp))
                Text(text = strings.maghribCountdownLabel, color = Color(0xFFA7F3D0), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text = uiState.prayerInfo.countdownToMaghrib, color = StbColors.GoldLight, fontSize = 36.sp, fontWeight = FontWeight.Black)
                Text(
                    text = "${strings.cityLabel(uiState.settings.prayerCity, uiState.settings.language)} • المغرب ${uiState.prayerInfo.maghribTime}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(modifier = Modifier.weight(0.95f)) { pipCard() }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "ram_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 104.dp, height = 118.dp, onClick = { onSelectMovie(idx) })
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}

/* ============================================================================
 * 9. ARCH THEME ("القوس")
 * ============================================================================ */
@Composable
private fun ArchThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF090D1F))))
    ) {
        topBar()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(Color(0x550F172A))
                .border(2.dp, StbColors.GoldLight, RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoviePosterCard(movie, true, width = 118.dp, height = 168.dp, onClick = {})
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(text = "${movie.channel} • ${movie.satellite}", color = StbColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = movie.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Text(text = movie.plotAr, color = Color(0xFFE2E8F0), fontSize = 11.5.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                }
                Box(modifier = Modifier.width(240.dp)) { pipCard() }
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "arch_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 104.dp, height = 116.dp, onClick = { onSelectMovie(idx) })
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}

/* ============================================================================
 * 10. SIMPLE THEME ("البسيط" — Ultra-Clean Modern Minimalist Card)
 * ============================================================================ */
@Composable
private fun SimpleThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    val preset = uiState.settings.colorPreset
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(preset.bgColor, Color(0xFF0B1120))
                )
            )
    ) {
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x28FFFFFF))
                    .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "${movie.channel} • ${movie.time}", color = preset.focusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = movie.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Text(text = movie.plotAr, color = Color(0xFFE2E8F0), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
            Box(modifier = Modifier.weight(0.95f)) { pipCard() }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "simp_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 108.dp, height = 124.dp, onClick = { onSelectMovie(idx) })
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}

/* ============================================================================
 * 11. WHEEL THEME ("العجلة" — Radial EPG Carousel)
 * ============================================================================ */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun WheelThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    onOpenGuide: () -> Unit
) {
    val strings = LocalStbStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF172554), Color(0xFF060B18))))
    ) {
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Radial Wheel
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                val items = uiState.movies.take(6)
                items.forEachIndexed { idx, item ->
                    val angle = (idx * (360.0 / items.size.coerceAtLeast(1)) - 90.0) * PI / 180.0
                    val radiusX = 122.dp
                    val radiusY = 82.dp
                    MoviePosterCard(
                        movie = item,
                        isSelected = idx == uiState.selectedMovieIndex,
                        width = 82.dp,
                        height = 96.dp,
                        onClick = { onSelectMovie(idx) },
                        modifier = Modifier.offset(
                            x = radiusX * cos(angle).toFloat(),
                            y = radiusY * sin(angle).toFloat()
                        )
                    )
                }

                Surface(
                    onClick = onOpenGuide,
                    modifier = Modifier.size(86.dp),
                    shape = ClickableSurfaceDefaults.shape(CircleShape),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.12f),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = StbColors.GoldLight,
                        contentColor = Color(0xFF0F172A),
                        focusedContainerColor = Color.White,
                        focusedContentColor = Color(0xFF0F172A)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = strings.wheelCenterLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pipCard()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x38000000))
                        .padding(10.dp)
                ) {
                    Text(text = movie.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Text(text = "${movie.channel} • ${movie.time}", color = StbColors.GoldLight, fontSize = 10.sp)
                }
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}

/* ============================================================================
 * 12. RETRO TV THEME ("التلفزيون القديم" — Wood-grain CRT Frame + Dials)
 * ============================================================================ */
@Composable
private fun RetroTvThemeLayout(
    uiState: StbUiState,
    movie: MovieGuideItem,
    topBar: @Composable () -> Unit,
    pipCard: @Composable () -> Unit,
    onSelectMovie: (Int) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF1B0F0A))))
    ) {
        topBar()
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF5D4037))
                .border(4.dp, Color(0xFF8D6E63), RoundedCornerShape(24.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CRT Screen bezel
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF0A0F14))
                    .border(3.dp, Color(0xFF263238), RoundedCornerShape(28.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoviePosterCard(movie, true, width = 104.dp, height = 148.dp, onClick = {})
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(text = "CH ${20 + uiState.selectedMovieIndex} • ${movie.channel}", color = Color(0xFF4ADE80), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(text = movie.title, color = Color(0xFFF5F5F4), fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        Text(text = movie.plotAr, color = Color(0xFFD6D3D1), fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Vintage Speaker Grille + Metallic Dials + PiP
            Column(
                modifier = Modifier.weight(0.95f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pipCard()
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD7CCC8))
                            .border(2.dp, Color(0xFF3E2723), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD7CCC8))
                            .border(2.dp, Color(0xFF3E2723), CircleShape)
                    )
                }
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(uiState.movies, key = { idx, it -> "rtv_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(item, idx == uiState.selectedMovieIndex, width = 102.dp, height = 112.dp, onClick = { onSelectMovie(idx) })
            }
        }
        FavoriteAppsPillStrip(uiState.dockApps, onLaunchApp, onOpenAppMenu)
    }
}
