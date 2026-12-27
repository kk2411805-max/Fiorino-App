package com.kadir.fiorinocockpit.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun LiveFiorinoCar(
    speedKmh: Int,
    lightsOn: Boolean,
    modifier: Modifier = Modifier
) {
    var spinTarget by remember { mutableStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }

    val spinAngle by animateFloatAsState(
        targetValue = spinTarget,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        finishedListener = { isSpinning = false },
        label = "fiorino_spin"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "fiorino_motion")
    val movingFactor = (speedKmh.coerceIn(0, 140) / 140f)

    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (650 - (movingFactor * 380)).toInt().coerceAtLeast(220),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fiorino_bob"
    )

    val headLightGlow by animateFloatAsState(
        targetValue = if (lightsOn) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "headlight_glow"
    )

    val driveShiftX by animateFloatAsState(
        targetValue = if (speedKmh > 0) (movingFactor * 18f) else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "drive_shift_x"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isSpinning) {
                    // Tekrar basınca mevcut açıda durdurma hissi
                    spinTarget = spinAngle
                    isSpinning = false
                } else {
                    spinTarget += 360f
                    isSpinning = true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .graphicsLayer {
                    rotationY = spinAngle
                    cameraDistance = 12f * density
                    translationX = driveShiftX
                    translationY = if (speedKmh > 0) bobOffset * (2.5f + movingFactor * 4.5f) else 0f
                }
        ) {
            val w = size.width
            val h = size.height
            val bodyColor = Color(0xFFE6ECF5)
            val glassColor = Color(0xFF1F2D3D)
            val wheelColor = Color(0xFF10141A)

            // Zemin gölgesi
            drawOval(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.14f, h * 0.80f),
                size = Size(w * 0.72f, h * 0.16f)
            )

            // Far ışık huzmesi (ışık açıksa)
            if (headLightGlow > 0.01f) {
                val beamBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFFF3B0).copy(alpha = 0.55f * headLightGlow),
                        Color.Transparent
                    ),
                    startX = w * 0.78f,
                    endX = w * 0.99f
                )
                drawRect(
                    brush = beamBrush,
                    topLeft = Offset(w * 0.78f, h * 0.44f),
                    size = Size(w * 0.21f, h * 0.26f)
                )
            }

            // Fiorino gövde silüeti (kısa burun + dik tavan)
            val bodyPath = Path().apply {
                moveTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.18f, h * 0.34f)
                quadraticTo(w * 0.18f, h * 0.24f, w * 0.28f, h * 0.24f)
                lineTo(w * 0.60f, h * 0.24f)
                quadraticTo(w * 0.67f, h * 0.24f, w * 0.71f, h * 0.43f)
                lineTo(w * 0.84f, h * 0.50f)
                quadraticTo(w * 0.88f, h * 0.53f, w * 0.88f, h * 0.62f)
                lineTo(w * 0.88f, h * 0.74f)
                close()
            }
            drawPath(path = bodyPath, color = bodyColor)
            drawPath(path = bodyPath, color = Color(0xFF9FB0C4), style = Stroke(width = 3f))

            // Ön ve yan cam
            drawRoundRect(
                color = glassColor,
                topLeft = Offset(w * 0.25f, h * 0.30f),
                size = Size(w * 0.34f, h * 0.20f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = glassColor,
                topLeft = Offset(w * 0.62f, h * 0.31f),
                size = Size(w * 0.08f, h * 0.19f),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Ön far
            drawCircle(
                color = if (lightsOn) Color(0xFFFFF59D) else Color(0xFFB0BEC5),
                radius = h * 0.065f,
                center = Offset(w * 0.83f, h * 0.58f)
            )

            // Tekerlekler
            val wheelRadius = h * 0.145f
            listOf(w * 0.31f, w * 0.74f).forEach { cx ->
                drawCircle(
                    color = wheelColor,
                    radius = wheelRadius,
                    center = Offset(cx, h * 0.76f)
                )
                drawCircle(
                    color = Color(0xFFCFD8DC),
                    radius = wheelRadius * 0.45f,
                    center = Offset(cx, h * 0.76f)
                )
            }
        }
    }
}
