/*
 * Lixreprod — Uchiha Awakening intro
 * The intro is intentionally self-contained so the existing player UI stays unchanged.
 */
package chromahub.rhythm.app.activities

import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import chromahub.rhythm.app.R
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun UchihaAwakeningOverlay(onFinished: () -> Unit) {
    val context = LocalContext.current
    val eyeScale = remember { Animatable(0.72f) }
    val eyeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        try {
            MediaPlayer.create(context, R.raw.sharingan_activation)?.let { player ->
                player.setOnCompletionListener { it.release() }
                player.start()
            }
        } catch (_: Exception) {
            // The intro must never prevent the player from opening if audio playback fails.
        }
        eyeAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        eyeScale.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        delay(1450)
        eyeAlpha.animateTo(0f, tween(350))
        onFinished()
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050407)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize(0.72f)
                    .scale(eyeScale.value)
                    .alpha(eyeAlpha.value)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension * 0.34f
                val center = Offset(cx, cy)
                val red = Color(0xFFB50924)
                drawCircle(Color(0xFF18060D), radius * 1.16f, center)
                drawCircle(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(Color(0xFFFA334D), Color(0xFF8D061E), Color(0xFF26030D)),
                        center = center,
                        radius = radius * 1.2f
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(Color(0xFF16050A), radius * 0.78f, center, style = Stroke(width = radius * 0.045f))
                drawCircle(Color.Black, radius * 0.30f, center)
                drawCircle(Color(0xFF050407), radius * 0.12f, center)
                // Three tomoe surrounding the pupil, the recognizable Sharingan motif.
                for (i in 0 until 3) {
                    val angle = Math.toRadians((i * 120.0) - 90.0)
                    val orbit = radius * 0.57f
                    val x = cx + cos(angle).toFloat() * orbit
                    val y = cy + sin(angle).toFloat() * orbit
                    drawCircle(Color(0xFF16040A), radius * 0.105f, Offset(x, y))
                    drawCircle(red, radius * 0.052f, Offset(x, y - radius * 0.035f))
                }
                drawCircle(
                    Color(0xFFFF6677).copy(alpha = 0.55f),
                    radius * 1.08f,
                    center,
                    style = Stroke(width = radius * 0.018f)
                )
            }
        }
    }
}
