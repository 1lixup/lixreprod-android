/*
 * Lixreprod — Uchiha Awakening intro
 * A smooth anime-inspired eye opening reveals the classic three-tomoe Sharingan.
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import chromahub.rhythm.app.R
import kotlinx.coroutines.delay
import kotlin.math.max

@Composable
internal fun UchihaAwakeningOverlay(onFinished: () -> Unit) {
    val context = LocalContext.current
    val eyeOpening = remember { Animatable(0.025f) }
    val irisScale = remember { Animatable(0.82f) }
    val eyeAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Begin with the eye almost closed, then reveal the Sharingan in one fluid motion.
        delay(180)
        // Start the activation cue as the eyelids begin to open, rather than
        // after the reveal; this keeps the visual and sound in sync.
        try {
            MediaPlayer.create(context, R.raw.sharingan_activation)?.let { player ->
                player.setOnCompletionListener { it.release() }
                player.start()
            }
        } catch (_: Exception) {
            // Audio is optional; never block app startup.
        }
        eyeOpening.animateTo(1f, tween(1050, easing = FastOutSlowInEasing))
        irisScale.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(1050)
        eyeAlpha.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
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
                    .fillMaxSize(0.86f)
                    .alpha(eyeAlpha.value)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val eyeWidth = size.width * 0.46f
                val eyeHeight = size.height * 0.245f * max(eyeOpening.value, 0.025f)
                val eye = Path().apply {
                    moveTo(cx - eyeWidth, cy)
                    cubicTo(
                        cx - eyeWidth * 0.48f, cy - eyeHeight * 1.22f,
                        cx + eyeWidth * 0.48f, cy - eyeHeight * 1.22f,
                        cx + eyeWidth, cy
                    )
                    cubicTo(
                        cx + eyeWidth * 0.48f, cy + eyeHeight * 1.05f,
                        cx - eyeWidth * 0.48f, cy + eyeHeight * 1.05f,
                        cx - eyeWidth, cy
                    )
                    close()
                }

                // A narrow anime-style eye outline grows vertically as the eyelids open.
                drawPath(
                    path = eye,
                    color = Color(0xFF3A1018),
                    style = Stroke(width = size.minDimension * 0.012f)
                )

                clipPath(eye) {
                    val radius = size.minDimension * 0.205f * irisScale.value
                    val center = Offset(cx, cy)
                    drawRect(Color(0xFF080407))
                    drawCircle(Color(0xFF17050B), radius * 1.12f, center)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF5263),
                                Color(0xFFD10B2B),
                                Color(0xFF760016),
                                Color(0xFF26030C)
                            ),
                            center = center,
                            radius = radius * 1.2f
                        ),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        Color(0xFF25040C),
                        radius * 0.78f,
                        center,
                        style = Stroke(width = radius * 0.045f)
                    )

                    // Three classic comma-shaped tomoe, evenly spaced around the pupil.
                    for (i in 0 until 3) {
                        val angle = i * 120f
                        val tomoe = Path().apply {
                            val radians = Math.toRadians(angle.toDouble())
                            val c = kotlin.math.cos(radians).toFloat()
                            val s = kotlin.math.sin(radians).toFloat()
                            fun point(x: Float, y: Float) =
                                Offset(cx + x * c - y * s, cy + x * s + y * c)

                            val p0 = point(-radius * 0.08f, -radius * 0.27f)
                            moveTo(p0.x, p0.y)
                            val p1 = point(-radius * 0.25f, -radius * 0.48f)
                            val p2 = point(-radius * 0.55f, -radius * 0.45f)
                            val p3 = point(-radius * 0.49f, -radius * 0.24f)
                            cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
                            val p4 = point(-radius * 0.45f, -radius * 0.08f)
                            val p5 = point(-radius * 0.25f, -radius * 0.08f)
                            val p6 = point(-radius * 0.17f, -radius * 0.20f)
                            cubicTo(p4.x, p4.y, p5.x, p5.y, p6.x, p6.y)
                            val p7 = point(-radius * 0.12f, -radius * 0.27f)
                            cubicTo(p7.x, p7.y, p0.x, p0.y, p0.x, p0.y)
                            close()
                        }
                        drawPath(path = tomoe, color = Color(0xFF100309))
                    }

                    drawCircle(Color.Black, radius * 0.30f, center)
                    drawCircle(Color(0xFF050407), radius * 0.12f, center)
                    drawCircle(
                        Color(0xFFFF9AA5).copy(alpha = 0.45f),
                        radius * 1.06f,
                        center,
                        style = Stroke(width = radius * 0.018f)
                    )
                }
            }
        }
    }
}
