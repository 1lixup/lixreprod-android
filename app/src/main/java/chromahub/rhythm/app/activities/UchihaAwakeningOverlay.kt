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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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

                // Red iris with a dark outer rim and a clean black pupil.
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
                drawCircle(
                    Color(0xFF16050A),
                    radius * 0.78f,
                    center,
                    style = Stroke(width = radius * 0.045f)
                )

                // Three real comma-shaped tomoe, not dots, rotated evenly around the pupil.
                for (i in 0 until 3) {
                    rotate(degrees = i * 120f, pivot = center) {
                        val tomoe = Path().apply {
                            moveTo(cx - radius * 0.09f, cy - radius * 0.27f)
                            cubicTo(
                                cx - radius * 0.25f, cy - radius * 0.48f,
                                cx - radius * 0.55f, cy - radius * 0.45f,
                                cx - radius * 0.49f, cy - radius * 0.24f
                            )
                            cubicTo(
                                cx - radius * 0.45f, cy - radius * 0.08f,
                                cx - radius * 0.25f, cy - radius * 0.08f,
                                cx - radius * 0.17f, cy - radius * 0.20f
                            )
                            cubicTo(
                                cx - radius * 0.12f, cy - radius * 0.27f,
                                cx - radius * 0.16f, cy - radius * 0.30f,
                                cx - radius * 0.09f, cy - radius * 0.27f
                            )
                            close()
                        }
                        drawPath(path = tomoe, color = Color(0xFF100309))
                    }
                }

                drawCircle(Color.Black, radius * 0.30f, center)
                drawCircle(Color(0xFF050407), radius * 0.12f, center)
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
