package com.starnet6000.launcher.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Glow
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.ui.theme.StbColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StbCompactAppCard(
    app: AppItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        onLongClick = onOpenMenu,
        modifier = modifier
            .width(158.dp)
            .height(64.dp)
            .onPreviewKeyEvent { ev ->
                val native = ev.nativeKeyEvent
                if (native.action == KeyEvent.ACTION_DOWN && native.keyCode == KeyEvent.KEYCODE_MENU) {
                    onOpenMenu()
                    true
                } else {
                    false
                }
            },
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Color(0x24FFFFFF)), shape = RoundedCornerShape(14.dp)),
            focusedBorder = Border(BorderStroke(2.5.dp, Color.White), shape = RoundedCornerShape(14.dp))
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = Glow(elevationColor = app.accentColor.copy(alpha = 0.65f), elevation = 14.dp)
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = StbColors.SurfaceCard,
            focusedContainerColor = StbColors.SurfaceCard
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            app.accentColor.copy(alpha = 0.48f),
                            Color(0xFF101626)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x55000000)),
                    contentAlignment = Alignment.Center
                ) {
                    val img = app.icon ?: app.banner
                    if (img != null) {
                        Image(
                            bitmap = img,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Text(
                            text = app.label.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isFavorite) {
                        Text(
                            text = "★",
                            color = StbColors.GoldLight,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
