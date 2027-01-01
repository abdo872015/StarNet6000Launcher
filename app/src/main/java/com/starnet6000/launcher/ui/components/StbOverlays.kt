package com.starnet6000.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.starnet6000.launcher.data.RadioPlaybackState
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.MatchItem
import com.starnet6000.launcher.model.NetworkType
import com.starnet6000.launcher.model.RadioStation
import com.starnet6000.launcher.model.StbCategory
import com.starnet6000.launcher.model.StbHardwareInfo
import com.starnet6000.launcher.model.StbHubRole
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.theme.StbColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun RadioPlayerOverlay(
    stations: List<RadioStation>,
    radioState: RadioPlaybackState,
    language: AppLanguage,
    onPlayStation: (RadioStation) -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC804060C)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(620.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF8111626))
                .border(1.5.dp, Color(0x88F97316), RoundedCornerShape(24.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Radio, contentDescription = null, tint = Color(0xFFFB923C), modifier = Modifier.size(26.dp))
                    Column {
                        Text(text = strings.radioTitle, color = Color(0xFFFB923C), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text(text = strings.radioSub, color = StbColors.TextSecondary, fontSize = 12.sp)
                    }
                }
                StbChipButton(icon = Icons.Rounded.Close, label = strings.close, onClick = onDismiss)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stations.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEachIndexed { colIdx, st ->
                            val active = radioState.activeStation?.id == st.id
                            val title = if (language == AppLanguage.ARABIC) st.nameAr else st.nameEn
                            Surface(
                                onClick = { onPlayStation(st) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(if (rowIdx == 0 && colIdx == 0) Modifier.focusRequester(firstFocus) else Modifier),
                                shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = if (active) Color(0xFFEA580C) else Color(0x16FFFFFF),
                                    contentColor = Color.White,
                                    focusedContainerColor = Color.White,
                                    focusedContentColor = StbColors.DeepNight
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = st.categoryAr, fontSize = 10.sp, color = if (active) Color(0xFFFED7AA) else StbColors.TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x28F97316))
                    .border(1.dp, Color(0x44FB923C), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeName = radioState.activeStation?.let {
                    if (language == AppLanguage.ARABIC) it.nameAr else it.nameEn
                }
                val statusText = when {
                    radioState.isBuffering -> strings.radioBuffering
                    radioState.isPlaying && activeName != null -> strings.radioNowPlaying(activeName)
                    radioState.errorMessage != null -> radioState.errorMessage
                    else -> strings.radioStopped
                }
                Text(text = statusText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (radioState.activeStation != null) {
                    StbChipButton(icon = Icons.Rounded.Stop, iconTint = StbColors.Rose, label = strings.stopRadio, onClick = onStop)
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MatchesListOverlay(
    matches: List<MatchItem>,
    isSyncing: Boolean,
    onSelectMatch: (Int) -> Unit,
    onSyncMatches: () -> Unit,
    onOpenLeaguesSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC804060C)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(680.dp)
                .fillMaxHeight(0.84f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF8092315))
                .border(1.5.dp, StbColors.Emerald.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.SportsSoccer, contentDescription = null, tint = StbColors.Emerald, modifier = Modifier.size(24.dp))
                    Text(text = strings.matchesTitle, color = StbColors.Emerald, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StbChipButton(
                        icon = Icons.Rounded.Refresh,
                        iconTint = StbColors.GoldLight,
                        label = if (isSyncing) strings.syncingLabel else "",
                        onClick = onSyncMatches
                    )
                    StbChipButton(
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = StbColors.Emerald,
                        label = strings.navTeamsLeagues,
                        onClick = onOpenLeaguesSettings
                    )
                    StbChipButton(icon = Icons.Rounded.Close, label = strings.close, onClick = onDismiss)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(matches, key = { _, m -> m.id }) { idx, mt ->
                    Surface(
                        onClick = { onSelectMatch(idx) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier),
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
                        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Color(0x1EFFFFFF),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = StbColors.DeepNight
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TeamCrestBadge(teamName = mt.homeTeam, logoUrl = mt.homeLogoUrl, fallbackColor = mt.homeColor, size = 38.dp)
                                Column {
                                    Text(text = mt.homeTeam, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                    Text(text = mt.league, fontSize = 10.sp, color = StbColors.TextSecondary, maxLines = 1)
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(text = mt.scoreOrTime, fontSize = 16.sp, fontWeight = FontWeight.Black, color = StbColors.GoldLight)
                                Text(text = "${mt.statusLabel} • ${mt.channel}", fontSize = 10.sp, color = StbColors.Emerald)
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(text = mt.awayTeam, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                Spacer(modifier = Modifier.width(10.dp))
                                TeamCrestBadge(teamName = mt.awayTeam, logoUrl = mt.awayLogoUrl, fallbackColor = mt.awayColor, size = 38.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AllAppsDrawerOverlay(
    selectedCategory: StbCategory,
    searchQuery: String,
    apps: List<AppItem>,
    favoritePackages: Set<String>,
    onSelectCategory: (StbCategory) -> Unit,
    onQueryChange: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppMenu: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF2060913))
            .padding(horizontal = 42.dp, vertical = 26.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StbCategory.entries.forEachIndexed { idx, cat ->
                        val active = cat == selectedCategory
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            modifier = if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier,
                            shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(50)),
                            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
                            colors = ClickableSurfaceDefaults.colors(
                                containerColor = if (active) StbColors.Gold else Color(0x1EFFFFFF),
                                contentColor = if (active) StbColors.DeepNight else Color.White,
                                focusedContainerColor = Color.White,
                                focusedContentColor = StbColors.DeepNight
                            )
                        ) {
                            Text(
                                text = strings.categoryLabel(cat),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        placeholder = { Text(text = strings.searchPlaceholder, color = StbColors.TextMuted, fontSize = 12.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null, tint = StbColors.Sky) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0x1EFFFFFF),
                            unfocusedContainerColor = Color(0x12FFFFFF),
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color(0x30FFFFFF)
                        ),
                        modifier = Modifier.width(250.dp)
                    )
                    StbChipButton(Icons.Rounded.Mic, strings.voiceSearch, onVoiceSearch, iconTint = StbColors.Sky)
                    StbChipButton(Icons.Rounded.Close, strings.close, onDismiss)
                }
            }

            if (apps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = strings.noSearchResults, color = StbColors.TextSecondary, fontSize = 18.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 164.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps, key = { "drawer_${it.packageName}" }) { app ->
                        StbCompactAppCard(
                            app = app,
                            isFavorite = app.packageName in favoritePackages,
                            onClick = { onLaunchApp(app) },
                            onOpenMenu = { onOpenAppMenu(app) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StbAppContextOverlay(
    app: AppItem,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onBindRole: (StbHubRole) -> Unit,
    onToggleFavorite: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(app.packageName) { runCatching { firstFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC804060C)),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .width(420.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xF8101627))
                .border(1.dp, StbColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(app.accentColor.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val img = app.icon ?: app.banner
                        if (img != null) {
                            Image(bitmap = img, contentDescription = app.label, contentScale = ContentScale.Crop, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)))
                        } else {
                            Text(text = app.label.take(1).uppercase(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = app.label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = app.packageName, color = StbColors.TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            item { OverlayActionRow(Icons.Rounded.OpenInNew, strings.openApp, onOpen, modifier = Modifier.focusRequester(firstFocus)) }
            item { OverlayActionRow(Icons.Rounded.SatelliteAlt, strings.bindAsDvb, { onBindRole(StbHubRole.DVB) }, accentTint = StbColors.GoldLight) }
            item { OverlayActionRow(Icons.Rounded.LiveTv, strings.bindAsIptv, { onBindRole(StbHubRole.IPTV) }, accentTint = StbColors.Emerald) }
            item { OverlayActionRow(Icons.Rounded.Movie, strings.bindAsVod, { onBindRole(StbHubRole.VOD) }, accentTint = StbColors.Rose) }
            item { OverlayActionRow(Icons.Rounded.Usb, strings.bindAsUsb, { onBindRole(StbHubRole.USB) }, accentTint = StbColors.Sky) }
            item { OverlayActionRow(if (isFavorite) Icons.Rounded.StarBorder else Icons.Rounded.Star, if (isFavorite) strings.removeFromDock else strings.pinToDock, onToggleFavorite) }
            if (isFavorite) {
                item { OverlayActionRow(Icons.Rounded.SwapHoriz, strings.moveAppEarlier, onMoveEarlier) }
                item { OverlayActionRow(Icons.Rounded.SwapHoriz, strings.moveAppLater, onMoveLater) }
            }
            item { OverlayActionRow(Icons.Rounded.VisibilityOff, strings.hideApp, onHide) }
            item { OverlayActionRow(Icons.Rounded.Info, strings.appInfo, onAppInfo) }
            if (!app.isSystemApp) {
                item { OverlayActionRow(Icons.Rounded.Delete, strings.uninstallApp, onUninstall, isDestructive = true) }
            }
            item { OverlayActionRow(Icons.Rounded.Close, strings.close, onDismiss) }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HardwareInfoOverlay(
    info: StbHardwareInfo,
    onBoostRam: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStbStrings.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    val ramUsedGb = info.ramUsedMb / 1024f
    val ramTotalGb = (info.ramTotalMb / 1024f).coerceAtLeast(1f)
    val netLabel = when (info.networkType) {
        NetworkType.ETHERNET -> strings.lanConnected
        NetworkType.WIFI -> strings.wifiConnected
        NetworkType.OTHER -> strings.wifiConnected
        NetworkType.OFFLINE -> strings.offline
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC004060C)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF80D1323))
                .border(1.5.dp, StbColors.Sky.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = strings.hwInfoTitle, color = StbColors.GoldLight, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = strings.hwInfoSub, color = StbColors.TextSecondary, fontSize = 12.sp)
                }
                StbChipButton(Icons.Rounded.Close, strings.close, onDismiss)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoStatTile(strings.hwCpu, info.socLabel, "Quad Cortex-A55 • Mali-G310 V2", StbColors.Sky, Modifier.weight(1f))
                    InfoStatTile(strings.hwOs, "Android ${info.androidVersion}", "AI-SR 4K/8K • AV1 • HDR10+", StbColors.Emerald, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoStatTile(strings.hwRam, String.format("%.1f GB / %.1f GB", ramUsedGb, ramTotalGb), "${info.ramUsedMb} MB / ${info.ramTotalMb} MB", Color.White, Modifier.weight(1f))
                    InfoStatTile(strings.hwStorage, strings.freeStorageLabel(info.storageFreeGb, info.storageTotalGb), if (info.usbMounted) strings.usbMounted else "Internal eMMC", Color.White, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoStatTile(strings.hwTuner, "DVB-S2X + DVB-T2", "StarNet Twin Combo", StbColors.GoldLight, Modifier.weight(1f))
                    InfoStatTile(strings.hwNetwork, info.ipAddress.ifBlank { netLabel }, netLabel, if (info.networkType == NetworkType.OFFLINE) StbColors.Rose else StbColors.Emerald, Modifier.weight(1f))
                }
            }

            OverlayActionRow(Icons.Rounded.Bolt, strings.boostRamButton, onBoostRam, accentTint = StbColors.Emerald, modifier = Modifier.focusRequester(firstFocus))
        }
    }
}

@Composable
private fun InfoStatTile(title: String, value: String, sub: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x14FFFFFF))
            .border(1.dp, Color(0x1CFFFFFF), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = title, color = StbColors.TextMuted, fontSize = 11.sp)
        Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = sub, color = StbColors.TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun OverlayActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    accentTint: Color? = null,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isDestructive) Color(0x33DC2626) else Color(0x18FFFFFF),
            contentColor = Color.White,
            focusedContainerColor = Color.White,
            focusedContentColor = StbColors.DeepNight
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(2.dp, StbColors.GoldLight), shape = RoundedCornerShape(12.dp))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (accentTint != null) {
                Icon(imageVector = icon, contentDescription = null, tint = accentTint, modifier = Modifier.size(18.dp))
            } else {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
