package com.example.proj_soundvault.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proj_soundvault.ui.theme.ClassicBlue100
import com.example.proj_soundvault.ui.theme.ClassicBlue500
import com.example.proj_soundvault.ui.theme.NavDarkBg
import com.example.proj_soundvault.ui.theme.NavDarkBorder
import com.example.proj_soundvault.ui.theme.NavInactiveIcon
import com.example.proj_soundvault.ui.theme.NavOrbBright
import kotlin.math.roundToInt

enum class SoundVaultTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon
) {
    CATALOG("home_catalog", "Katalog", Icons.Rounded.Home),
    OFFERS("my_offers", "Penawaran", Icons.Rounded.LocalOffer),
    WISHLIST("wishlist", "Wishlist", Icons.Rounded.FavoriteBorder, Icons.Rounded.Favorite),
    PROFILE("profile", "Profil", Icons.Rounded.Person)
}

@Composable
fun FloatingNotchBottomBar(
    selectedTab: SoundVaultTab,
    onTabSelected: (SoundVaultTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = SoundVaultTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "notch_tab_index"
    )

    // Animasi lompatan vertikal (hop) saat bola berpindah tab
    val hopProgress = remember { Animatable(0f) }
    LaunchedEffect(selectedIndex) {
        hopProgress.snapTo(0f)
        hopProgress.animateTo(1f, animationSpec = tween(durationMillis = 140))
        hopProgress.animateTo(
            0f,
            animationSpec = spring(
                dampingRatio = 0.55f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val density = LocalDensity.current
    val orbSize = 44.dp
    val barHeight = 64.dp
    val barTopOffset = 22.dp
    val innerHorizontalPadding = 12.dp
    val totalHeight = barHeight + barTopOffset

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(totalHeight)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val innerPadPx = with(density) { innerHorizontalPadding.toPx() }
        val barTopPx = with(density) { barTopOffset.toPx() }
        val barHeightPx = with(density) { barHeight.toPx() }
        val cornerRadiusPx = with(density) { 22.dp.toPx() }
        val notchHalfWidthPx = with(density) { 30.dp.toPx() }
        val notchDepthPx = with(density) { 27.dp.toPx() }
        val orbSizePx = with(density) { orbSize.toPx() }
        val hopOffsetPx = with(density) { (hopProgress.value * 10f).dp.toPx() }

        val usableWidthPx = (totalWidthPx - innerPadPx * 2f).coerceAtLeast(1f)
        val slotWidthPx = usableWidthPx / tabs.size
        val notchCenterX = innerPadPx + slotWidthPx * animatedIndex + slotWidthPx / 2f

        // 1. Notched Pill Bar digambar langsung via Canvas + cubicTo (simetris di semua tab)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
        ) {
            val top = barTopPx
            val bottom = top + barHeightPx
            val width = size.width
            val r = cornerRadiusPx

            val maxSafeHalfWidth = minOf(
                notchHalfWidthPx,
                (notchCenterX - r).coerceAtLeast(12f),
                ((width - r) - notchCenterX).coerceAtLeast(12f)
            )
            val leftEdge = notchCenterX - maxSafeHalfWidth
            val rightEdge = notchCenterX + maxSafeHalfWidth

            val path = Path().apply {
                moveTo(r, top)
                lineTo(leftEdge, top)

                // Kurva lekukan simetris (curved notch)
                cubicTo(
                    x1 = leftEdge + maxSafeHalfWidth * 0.42f,
                    y1 = top,
                    x2 = notchCenterX - maxSafeHalfWidth * 0.54f,
                    y2 = top + notchDepthPx,
                    x3 = notchCenterX,
                    y3 = top + notchDepthPx
                )
                cubicTo(
                    x1 = notchCenterX + maxSafeHalfWidth * 0.54f,
                    y1 = top + notchDepthPx,
                    x2 = rightEdge - maxSafeHalfWidth * 0.42f,
                    y2 = top,
                    x3 = rightEdge,
                    y3 = top
                )

                lineTo(width - r, top)
                cubicTo(width, top, width, top, width, top + r)
                lineTo(width, bottom - r)
                cubicTo(width, bottom, width, bottom, width - r, bottom)
                lineTo(r, bottom)
                cubicTo(0f, bottom, 0f, bottom, 0f, bottom - r)
                lineTo(0f, top + r)
                cubicTo(0f, top, 0f, top, r, top)
                close()
            }

            // Bayangan lembut di bawah pill bar
            drawPath(
                path = path,
                color = Color(0x33072A4A)
            )
            drawPath(
                path = path,
                color = NavDarkBg
            )
            drawPath(
                path = path,
                color = NavDarkBorder,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Glow lembut di belakang bola aktif
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NavOrbBright.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(notchCenterX, barTopPx + 2.dp.toPx() - hopOffsetPx),
                    radius = orbSizePx * 0.85f
                ),
                radius = orbSizePx * 0.85f,
                center = Offset(notchCenterX, barTopPx + 2.dp.toPx() - hopOffsetPx)
            )
        }

        // 2. Bola melayang aktif (Floating Orb)
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (notchCenterX - orbSizePx / 2f).roundToInt(),
                        y = (barTopPx - orbSizePx * 0.46f - hopOffsetPx).roundToInt()
                    )
                }
                .size(orbSize)
                .shadow(elevation = 8.dp, shape = CircleShape, ambientColor = NavOrbBright, spotColor = NavOrbBright)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(NavOrbBright, ClassicBlue500)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = selectedTab.activeIcon,
                contentDescription = selectedTab.label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // 3. Slot klik 4 tab & label tab aktif di bawah lekukan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = barTopOffset, start = innerHorizontalPadding, end = innerHorizontalPadding)
                .height(barHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text(
                            text = tab.label,
                            color = ClassicBlue100,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    } else {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = NavInactiveIcon,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
