package com.starnet6000.launcher.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.EpgGuideStyle
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.MovieGuideItem
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors

/**
 * Full "دليل كل القنوات" EPG Guide Overlay supporting all 4 views from user's TV photos:
 * 1. POSTERS ("البوسترات") — Now Showing & Later sections + top synopsis
 * 2. MOVIE_COLOR ("لون الفيلم") — Ambient movie-tinted hero + horizontal selector
 * 3. CURTAIN ("الستارة") — Vertical expanding poster strips
 * 4. TIMELINE_GRID ("الجدول") — Horizontal TV EPG channel schedule table
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun EpgGuideOverlay(
    movies: List<MovieGuideItem>,
    selectedIndex: Int,
    guideStyle: EpgGuideStyle,
    activeFilter: EpgMediaType,
    language: AppLanguage,
    isSyncing: Boolean,
    onSelectGuideStyle: (EpgGuideStyle) -> Unit,
    onSelectFilter: (EpgMediaType) -> Unit,
    onSelectMovie: (Int) -> Unit,
    onSyncEpg: () -> Unit,
    onOpenSatellitesSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    val selectedMovie = movies.getOrElse(selectedIndex) { movies.firstOrNull() }
    val bgBrush = if (guideStyle == EpgGuideStyle.MOVIE_COLOR && selectedMovie != null) {
        Brush.linearGradient(listOf(selectedMovie.colorStart.copy(alpha = 0.92f), selectedMovie.colorEnd, Color(0xFF060913)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFA091428), Color(0xFA040914)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header: Title + Quick Actions (اختيار القمر، شكل الدليل، تحديث، رجوع)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.guideAllChannelsTitle,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = strings.guideStyleLabel(guideStyle),
                        color = StbColors.GoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Quick cycle 4 Guide Styles right from the Guide header
                    val nextStyle = EpgGuideStyle.entries[(guideStyle.ordinal + 1) % EpgGuideStyle.entries.size]
                    StbChipButton(
                        icon = Icons.Rounded.ViewModule,
                        iconTint = StbColors.GoldLight,
                        label = "${strings.changeGuideStyleBtn}: ${strings.guideStyleLabel(guideStyle)}",
                        onClick = { onSelectGuideStyle(nextStyle) }
                    )
                    StbChipButton(
                        icon = Icons.Rounded.SatelliteAlt,
                        iconTint = StbColors.Sky,
                        label = strings.chooseSatelliteBtn,
                        onClick = onOpenSatellitesSettings
                    )
                    StbChipButton(
                        icon = Icons.Rounded.Refresh,
                        iconTint = StbColors.Emerald,
                        label = if (isSyncing) strings.syncingLabel else strings.syncEpgNow,
                        onClick = onSyncEpg
                    )
                    StbChipButton(
                        icon = Icons.Rounded.Close,
                        label = strings.close,
                        onClick = onDismiss
                    )
                }
            }

            // Media Filter Chips (الكل / أفلام / مسلسلات / برامج)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EpgMediaType.entries.forEachIndexed { idx, filter ->
                    val selected = filter == activeFilter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        modifier = if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier,
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(50)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = if (selected) StbColors.GoldLight else Color(0x22FFFFFF),
                            contentColor = if (selected) Color(0xFF0F172A) else Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color(0xFF0F172A)
                        )
                    ) {
                        Text(
                            text = strings.epgTypeLabel(filter),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Main Body switched across all 4 EPG Guide Styles
            when (guideStyle) {
                EpgGuideStyle.POSTERS -> PostersGuideView(
                    movies = movies,
                    selectedIndex = selectedIndex,
                    selectedMovie = selectedMovie,
                    language = language,
                    onSelectMovie = onSelectMovie,
                    modifier = Modifier.weight(1f)
                )

                EpgGuideStyle.MOVIE_COLOR -> MovieColorGuideView(
                    movies = movies,
                    selectedIndex = selectedIndex,
                    selectedMovie = selectedMovie,
                    language = language,
                    onSelectMovie = onSelectMovie,
                    modifier = Modifier.weight(1f)
                )

                EpgGuideStyle.CURTAIN -> CurtainGuideView(
                    movies = movies,
                    selectedIndex = selectedIndex,
                    onSelectMovie = onSelectMovie,
                    modifier = Modifier.weight(1f)
                )

                EpgGuideStyle.TIMELINE_GRID -> TimelineGridGuideView(
                    movies = movies,
                    selectedIndex = selectedIndex,
                    onSelectMovie = onSelectMovie,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PostersGuideView(
    movies: List<MovieGuideItem>,
    selectedIndex: Int,
    selectedMovie: MovieGuideItem?,
    language: AppLanguage,
    onSelectMovie: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStbStrings.current
    val nowList = remember(movies) {
        movies.mapIndexedNotNull { idx, item -> if (item.isLiveNow) idx to item else null }
    }
    val laterList = remember(movies) {
        movies.mapIndexedNotNull { idx, item -> if (!item.isLiveNow) idx to item else null }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedMovie != null) {
            item(key = "synopsis_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x550F172A))
                        .border(1.dp, Color(0x38FFFFFF), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = selectedMovie.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text(
                            text = "${selectedMovie.channel} (${selectedMovie.satellite}) • ${selectedMovie.time} - ${selectedMovie.endTime}",
                            color = StbColors.GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${if (language == AppLanguage.ARABIC) selectedMovie.metaAr else selectedMovie.metaEn} — ${selectedMovie.statusAr}",
                        color = Color(0xFF93C5FD),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedMovie.plotAr,
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (nowList.isNotEmpty()) {
            item(key = "now_header") {
                Text(
                    text = "● ${strings.nowShowingHeader} (${nowList.size})",
                    color = Color(0xFFFCA5A5),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
            item(key = "now_row") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(nowList, key = { _, pair -> "now_${pair.second.id}" }) { _, (origIdx, item) ->
                        MoviePosterCard(
                            movie = item,
                            isSelected = origIdx == selectedIndex,
                            width = 132.dp,
                            height = 174.dp,
                            onClick = { onSelectMovie(origIdx) }
                        )
                    }
                }
            }
        }

        if (laterList.isNotEmpty()) {
            item(key = "later_header") {
                Text(
                    text = "◷ ${strings.laterHeader} (${laterList.size})",
                    color = StbColors.GoldLight,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
            item(key = "later_row") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(laterList, key = { _, pair -> "later_${pair.second.id}" }) { _, (origIdx, item) ->
                        MoviePosterCard(
                            movie = item,
                            isSelected = origIdx == selectedIndex,
                            width = 132.dp,
                            height = 174.dp,
                            onClick = { onSelectMovie(origIdx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieColorGuideView(
    movies: List<MovieGuideItem>,
    selectedIndex: Int,
    selectedMovie: MovieGuideItem?,
    language: AppLanguage,
    onSelectMovie: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (selectedMovie != null) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x50000000))
                    .border(1.5.dp, Color(0x44FFFFFF), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoviePosterCard(
                    movie = selectedMovie,
                    isSelected = true,
                    width = 170.dp,
                    height = 240.dp,
                    onClick = {}
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${selectedMovie.channel} • ${selectedMovie.satellite} • ${selectedMovie.time} - ${selectedMovie.endTime}",
                        color = StbColors.GoldLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedMovie.title,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 2
                    )
                    Text(
                        text = "${if (language == AppLanguage.ARABIC) selectedMovie.metaAr else selectedMovie.metaEn} • ${selectedMovie.statusAr}",
                        color = Color(0xFFE2E8F0),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedMovie.plotAr,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(movies, key = { idx, it -> "mc_${idx}_${it.id}" }) { idx, item ->
                MoviePosterCard(
                    movie = item,
                    isSelected = idx == selectedIndex,
                    width = 112.dp,
                    height = 140.dp,
                    onClick = { onSelectMovie(idx) }
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CurtainGuideView(
    movies: List<MovieGuideItem>,
    selectedIndex: Int,
    onSelectMovie: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = movies.take(7)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        visible.forEachIndexed { idx, movie ->
            val expanded = idx == selectedIndex
            Surface(
                onClick = { onSelectMovie(idx) },
                modifier = Modifier
                    .weight(if (expanded) 2.6f else 1f)
                    .fillMaxHeight(),
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(18.dp)),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                border = ClickableSurfaceDefaults.border(
                    border = Border(
                        BorderStroke(if (expanded) 2.5.dp else 1.dp, if (expanded) StbColors.GoldLight else Color(0x38FFFFFF)),
                        shape = RoundedCornerShape(18.dp)
                    ),
                    focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = RoundedCornerShape(18.dp))
                ),
                colors = ClickableSurfaceDefaults.colors(containerColor = movie.colorEnd, focusedContainerColor = movie.colorEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(movie.colorStart, movie.colorEnd)))
                ) {
                    if (!movie.posterUrl.isNullOrBlank()) {
                        AsyncImage(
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
                                    colors = listOf(Color(0x44000000), Color(0x55000000), Color(0xEE04060C))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = movie.time, color = StbColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(
                            text = movie.title,
                            color = Color.White,
                            fontSize = if (expanded) 18.sp else 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${movie.channel} • ${movie.satellite}",
                            color = Color(0xFFBAE6FD),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (expanded) {
                            Text(
                                text = movie.plotAr,
                                color = Color(0xFFE2E8F0),
                                fontSize = 11.5.sp,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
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
private fun TimelineGridGuideView(
    movies: List<MovieGuideItem>,
    selectedIndex: Int,
    onSelectMovie: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(movies, key = { idx, it -> "tl_${idx}_${it.id}" }) { idx, item ->
            val selected = idx == selectedIndex
            Surface(
                onClick = { onSelectMovie(idx) },
                modifier = Modifier.fillMaxWidth(),
                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = if (selected) Color(0xFF1E3A8A) else Color(0x22FFFFFF),
                    contentColor = Color.White,
                    focusedContainerColor = Color(0xFF2563EB),
                    focusedContentColor = Color.White
                ),
                border = ClickableSurfaceDefaults.border(
                    border = Border(BorderStroke(1.dp, if (selected) StbColors.GoldLight else Color(0x28FFFFFF)), shape = RoundedCornerShape(14.dp)),
                    focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(14.dp))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Channel & Satellite Badge
                    Column(
                        modifier = Modifier
                            .width(170.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x55000000))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = item.channel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = item.satellite, color = StbColors.GoldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Time Slot Block
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${item.time} - ${item.endTime}",
                                color = if (item.isLiveNow) Color(0xFFFCA5A5) else StbColors.GoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(text = item.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(text = item.plotAr, color = Color(0xFFCBD5E1), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    // Status Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (item.isLiveNow) Color(0xFFDC2626) else Color(0x33FFFFFF))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (item.isLiveNow) "يُعرض الآن" else item.tag,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
