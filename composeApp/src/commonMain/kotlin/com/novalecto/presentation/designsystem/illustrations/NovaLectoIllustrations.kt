package com.novalecto.presentation.designsystem.illustrations

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ilustración de un libro mágico abierto con destellos y estrellas flotantes sutiles.
 */
@Composable
fun MagicBookIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primarySoft = MaterialTheme.colorScheme.primaryContainer
    val starGold = NovaLectoThemeTokens.colors.starGold
    val magicViolet = NovaLectoThemeTokens.colors.magicViolet
    val secondary = MaterialTheme.colorScheme.secondary

    val infiniteTransition = rememberInfiniteTransition(label = "magicBookFloat")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "starFloat",
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Halo luminoso suave detrás del libro
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    starGold.copy(alpha = glowAlpha),
                    magicViolet.copy(alpha = 0.14f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.5f, h * 0.44f),
                radius = w * 0.46f,
            ),
            radius = w * 0.46f,
            center = Offset(w * 0.5f, h * 0.44f),
        )

        // Tapa del libro
        drawRoundRect(
            color = primary,
            topLeft = Offset(w * 0.14f, h * 0.50f),
            size = Size(w * 0.72f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )

        // Página izquierda
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.48f)
            quadraticTo(w * 0.33f, h * 0.41f, w * 0.18f, h * 0.48f)
            lineTo(w * 0.18f, h * 0.78f)
            quadraticTo(w * 0.33f, h * 0.71f, w * 0.50f, h * 0.78f)
            close()
        }
        drawPath(leftPage, color = Color(0xFFFFFDF8))
        drawPath(leftPage, color = primarySoft, style = Stroke(width = w * 0.018f))

        // Página derecha
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.48f)
            quadraticTo(w * 0.67f, h * 0.41f, w * 0.82f, h * 0.48f)
            lineTo(w * 0.82f, h * 0.78f)
            quadraticTo(w * 0.67f, h * 0.71f, w * 0.50f, h * 0.78f)
            close()
        }
        drawPath(rightPage, color = Color(0xFFFFFBF2))
        drawPath(rightPage, color = primarySoft, style = Stroke(width = w * 0.018f))

        // Líneas sutiles de lectura
        for (i in 0..2) {
            val yOffset = h * (0.56f + i * 0.065f)
            drawLine(
                color = primary.copy(alpha = 0.24f),
                start = Offset(w * 0.24f, yOffset),
                end = Offset(w * 0.44f, yOffset - h * 0.015f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = primary.copy(alpha = 0.24f),
                start = Offset(w * 0.56f, yOffset - h * 0.015f),
                end = Offset(w * 0.76f, yOffset),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round,
            )
        }

        // Marcador esmeralda
        val bookmark = Path().apply {
            moveTo(w * 0.63f, h * 0.46f)
            lineTo(w * 0.70f, h * 0.46f)
            lineTo(w * 0.70f, h * 0.64f)
            lineTo(w * 0.665f, h * 0.60f)
            lineTo(w * 0.63f, h * 0.64f)
            close()
        }
        drawPath(bookmark, color = secondary)

        // Estrellas mágicas flotando sobre el libro
        val dy = floatOffset * (h / 128f)
        drawSparkleStar(
            center = Offset(w * 0.50f, h * 0.24f + dy),
            outerRadius = w * 0.095f,
            color = starGold,
        )
        drawSparkleStar(
            center = Offset(w * 0.30f, h * 0.30f - dy * 0.8f),
            outerRadius = w * 0.055f,
            color = magicViolet,
        )
        drawSparkleStar(
            center = Offset(w * 0.71f, h * 0.28f + dy * 0.7f),
            outerRadius = w * 0.06f,
            color = secondary,
        )
        drawCircle(
            color = starGold.copy(alpha = 0.85f),
            radius = w * 0.022f,
            center = Offset(w * 0.40f, h * 0.16f - dy * 0.5f),
        )
        drawCircle(
            color = magicViolet.copy(alpha = 0.75f),
            radius = w * 0.018f,
            center = Offset(w * 0.61f, h * 0.18f + dy * 0.6f),
        )
    }
}

/**
 * Ilustración de brújula de descubrimiento y aventura para estados vacíos o misiones.
 */
@Composable
fun AdventureCompassIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primarySoft = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val starGold = NovaLectoThemeTokens.colors.starGold

    val infiniteTransition = rememberInfiniteTransition(label = "compassTilt")
    val needleAngle by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "needleAngle",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w * 0.5f, h * 0.54f)
        val outerR = w * 0.34f

        // Anillo superior de la brújula
        drawCircle(
            color = starGold,
            radius = w * 0.065f,
            center = Offset(w * 0.5f, h * 0.15f),
            style = Stroke(width = w * 0.032f),
        )

        // Fondo suave alrededor
        drawCircle(
            color = primarySoft.copy(alpha = 0.6f),
            radius = w * 0.42f,
            center = center,
        )

        // Cuerpo de la brújula
        drawCircle(
            color = starGold,
            radius = outerR,
            center = center,
        )
        drawCircle(
            color = Color(0xFFFFFDF8),
            radius = outerR * 0.80f,
            center = center,
        )

        // Puntos cardinales
        val tickDist = outerR * 0.64f
        drawCircle(color = primary, radius = w * 0.02f, center = Offset(center.x, center.y - tickDist))
        drawCircle(color = primary, radius = w * 0.02f, center = Offset(center.x, center.y + tickDist))
        drawCircle(color = primary, radius = w * 0.02f, center = Offset(center.x - tickDist, center.y))
        drawCircle(color = primary, radius = w * 0.02f, center = Offset(center.x + tickDist, center.y))

        // Aguja animada
        rotate(degrees = needleAngle, pivot = center) {
            val north = Path().apply {
                moveTo(center.x, center.y - outerR * 0.52f)
                lineTo(center.x - outerR * 0.16f, center.y)
                lineTo(center.x + outerR * 0.16f, center.y)
                close()
            }
            val south = Path().apply {
                moveTo(center.x, center.y + outerR * 0.52f)
                lineTo(center.x - outerR * 0.16f, center.y)
                lineTo(center.x + outerR * 0.16f, center.y)
                close()
            }
            drawPath(north, color = secondary)
            drawPath(south, color = primary)
        }
        drawCircle(color = Color.White, radius = w * 0.04f, center = center)
        drawCircle(color = primary, radius = w * 0.02f, center = center)

        // Destellos cercanos
        drawSparkleStar(
            center = Offset(w * 0.85f, h * 0.24f),
            outerRadius = w * 0.055f,
            color = starGold,
        )
        drawSparkleStar(
            center = Offset(w * 0.16f, h * 0.30f),
            outerRadius = w * 0.042f,
            color = secondary,
        )
    }
}

/**
 * Ilustración de farolito de biblioteca para representar errores de forma tranquila y amigable.
 */
@Composable
fun LanternErrorIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val errorColor = MaterialTheme.colorScheme.error
    val errorSoft = MaterialTheme.colorScheme.errorContainer
    val inkPrimary = MaterialTheme.colorScheme.onSurface
    val starGold = NovaLectoThemeTokens.colors.starGold

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawCircle(
            color = errorSoft,
            radius = w * 0.40f,
            center = Offset(w * 0.5f, h * 0.52f),
        )

        // Asa superior
        drawArc(
            color = inkPrimary,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.18f),
            size = Size(w * 0.20f, h * 0.18f),
            style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
        )

        // Techo del farol
        val roof = Path().apply {
            moveTo(w * 0.50f, h * 0.26f)
            lineTo(w * 0.70f, h * 0.38f)
            lineTo(w * 0.30f, h * 0.38f)
            close()
        }
        drawPath(roof, color = inkPrimary)

        // Vidrio del farol
        drawRoundRect(
            color = Color(0xFFFFFBF2),
            topLeft = Offset(w * 0.34f, h * 0.38f),
            size = Size(w * 0.32f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
        drawRoundRect(
            color = inkPrimary,
            topLeft = Offset(w * 0.34f, h * 0.38f),
            size = Size(w * 0.32f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Stroke(width = w * 0.025f),
        )

        // Chispita tenue / aviso
        drawCircle(
            color = starGold.copy(alpha = 0.75f),
            radius = w * 0.065f,
            center = Offset(w * 0.50f, h * 0.55f),
        )
        drawCircle(
            color = errorColor,
            radius = w * 0.095f,
            center = Offset(w * 0.71f, h * 0.34f),
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.71f, h * 0.295f),
            end = Offset(w * 0.71f, h * 0.35f),
            strokeWidth = w * 0.025f,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.015f,
            center = Offset(w * 0.71f, h * 0.385f),
        )

        // Base del farol
        drawRoundRect(
            color = inkPrimary,
            topLeft = Offset(w * 0.30f, h * 0.72f),
            size = Size(w * 0.40f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
    }
}

/**
 * Fondo decorativo muy sutil con estrellas discretas para pantallas de bienvenida o hero.
 */
@Composable
fun StarrySparklesBackground(
    modifier: Modifier = Modifier,
) {
    val starColor = NovaLectoThemeTokens.colors.starGold
    val violetColor = NovaLectoThemeTokens.colors.magicViolet
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawSparkleStar(Offset(w * 0.14f, h * 0.16f), w * 0.022f, starColor.copy(alpha = 0.45f))
        drawSparkleStar(Offset(w * 0.86f, h * 0.14f), w * 0.026f, violetColor.copy(alpha = 0.35f))
        drawSparkleStar(Offset(w * 0.88f, h * 0.80f), w * 0.020f, starColor.copy(alpha = 0.40f))
        drawCircle(primaryColor.copy(alpha = 0.14f), radius = w * 0.012f, center = Offset(w * 0.22f, h * 0.82f))
        drawCircle(violetColor.copy(alpha = 0.16f), radius = w * 0.010f, center = Offset(w * 0.78f, h * 0.32f))
    }
}

private fun DrawScope.drawSparkleStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
) {
    val innerRadius = outerRadius * 0.36f
    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * 45.0 - 90.0) * (PI / 180.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
