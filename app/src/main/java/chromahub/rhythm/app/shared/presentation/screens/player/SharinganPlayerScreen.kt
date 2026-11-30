/*
 * SPDX-FileCopyrightText: 2026 LS Studio
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package chromahub.rhythm.app.shared.presentation.screens.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chromahub.rhythm.app.shared.data.model.Song
import coil.compose.AsyncImage
import kotlin.math.roundToInt

private val SharinganBlack = Color(0xFF080609)
private val SharinganRed = Color(0xFFCE1738)
private val SharinganMuted = Color(0xFF9B7C84)

@Composable
internal fun SharinganPlayerScreen(
    song: Song?,
    isPlaying: Boolean,
    progress: () -> Float,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onBack: () -> Unit,
    onLyricsClick: () -> Unit,
    backgroundUri: String?,
    backgroundStyle: String,
    accent: String,
    modifier: Modifier = Modifier
) {
    val accentColor = when (accent) {
        "VIOLET" -> Color(0xFF9B72D0)
        "CRIMSON" -> Color(0xFFE04B62)
        else -> SharinganRed
    }
    val backdropColors = when (backgroundStyle) {
        "NIGHT" -> listOf(Color(0xFF080B18), Color(0xFF090811), Color(0xFF03040A))
        "EMBER" -> listOf(Color(0xFF2B0B0A), Color(0xFF100609), Color(0xFF050406))
        else -> listOf(Color(0xFF19070D), SharinganBlack, Color(0xFF050406))
    }
    // Reveal the iris vertically like an eye opening; keep the effect brief and subtle.
    var eyeOpened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { eyeOpened = true }
    val eyeOpenFraction by animateFloatAsState(
        targetValue = if (eyeOpened) 1f else 0.08f,
        animationSpec = tween(durationMillis = 820, delayMillis = 120),
        label = "sharinganEyeOpen"
    )
    val eyeFade by animateFloatAsState(
        targetValue = if (eyeOpened) 1f else 0.82f,
        animationSpec = tween(durationMillis = 520, delayMillis = 100),
        label = "sharinganEyeFade"
    )
    val progressValue = progress().coerceIn(0f, 1f)
    val duration = (song?.duration ?: 0L).coerceAtLeast(0L)
    val current = (duration * progressValue).toLong()
    val title = song?.title?.takeIf { it.isNotBlank() } ?: "Sin reproducción"
    val artist = song?.artist?.takeIf { it.isNotBlank() } ?: "Elegí una canción"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = backdropColors)),
        contentAlignment = Alignment.Center
    ) {
        if (backgroundUri != null) {
            AsyncImage(
                model = backgroundUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.68f)))
        }
        SharinganEye(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .aspectRatio(1f)
                .graphicsLayer {
                    // The three-tomoe eye stays behind the whole player, never on the album cover.
                    alpha = 0.16f * eyeFade
                    scaleX = 1.08f
                    scaleY = 0.72f + (0.36f * eyeOpenFraction)
                }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                color = Color.White,
                fontSize = 34.sp,
                modifier = Modifier.clickable(onClick = onBack).padding(horizontal = 8.dp)
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LIXREPROD", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("SHARINGAN MODE", color = SharinganRed, fontSize = 9.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "♫",
                color = SharinganMuted,
                fontSize = 24.sp,
                modifier = Modifier.clickable(onClick = onLyricsClick).padding(horizontal = 8.dp)
            )
        }

        Spacer(Modifier.weight(0.45f))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.70f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF160A0F)),
            contentAlignment = Alignment.Center
        ) {
            if (song?.artworkUri != null) {
                AsyncImage(
                    model = song.artworkUri,
                    contentDescription = "Carátula de ${song.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("♫", color = SharinganMuted, fontSize = 48.sp)
            }
        }
        Spacer(Modifier.weight(0.45f))

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
            Text(
                title,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                artist,
                color = SharinganMuted,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(22.dp))
        Slider(
            value = progressValue,
            onValueChange = onSeek,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color(0xFF48202B)
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatSharinganTime(current), color = SharinganMuted, fontSize = 11.sp)
            Text(formatSharinganTime(duration), color = SharinganMuted, fontSize = 11.sp)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(54.dp)) {
                Text("Ⅱ◀", color = SharinganMuted, fontSize = 19.sp)
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .size(72.dp)
            ) {
                Text(if (isPlaying) "Ⅱ" else "▶", color = accentColor, fontSize = 30.sp, textAlign = TextAlign.Center)
            }
            IconButton(onClick = onSkipNext, modifier = Modifier.size(54.dp)) {
                Text("▶Ⅱ", color = SharinganMuted, fontSize = 19.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "THREE TOMOE  •  UCHIHA",
            color = Color(0xFF75414D),
            fontSize = 9.sp,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SharinganEye(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.46f
        drawCircle(Color(0xFF140308), r, c)
        drawCircle(SharinganRed, r * 0.91f, c)
        drawCircle(Color(0xFF7E0B25), r * 0.78f, c, style = Stroke(width = r * 0.035f))
        drawCircle(Color(0xFF080609), r * 0.24f, c)
        drawCircle(Color(0xFF050405), r * 0.105f, c)
        repeat(3) { index ->
            rotate(index * 120f, c) {
                val path = Path().apply {
                    moveTo(c.x, c.y - r * 0.27f)
                    cubicTo(c.x + r * 0.16f, c.y - r * 0.49f, c.x + r * 0.43f, c.y - r * 0.45f, c.x + r * 0.39f, c.y - r * 0.24f)
                    cubicTo(c.x + r * 0.35f, c.y - r * 0.08f, c.x + r * 0.15f, c.y - r * 0.12f, c.x + r * 0.12f, c.y - r * 0.22f)
                    cubicTo(c.x + r * 0.22f, c.y - r * 0.18f, c.x + r * 0.25f, c.y - r * 0.29f, c.x + r * 0.18f, c.y - r * 0.34f)
                    close()
                }
                drawPath(path, Color(0xFF090508))
            }
        }
        drawCircle(Color(0xFF050405), r * 0.16f, c)
        drawCircle(Color(0xFF3A0916), r * 0.91f, c, style = Stroke(width = r * 0.018f))
    }
}

private fun formatSharinganTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
