package com.novalecto.presentation.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ilustración integrada para bloques [ContentBlockType.IMAGE].
 * Se compone de forma perezosa solo cuando el bloque entra en pantalla, evitando cargar imágenes innecesarias.
 */
@Composable
fun ReaderIllustrationBlock(
    imagePath: String?,
    caption: String?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(NovaLectoThemeTokens.radius.lg)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, NovaLectoThemeTokens.colors.borderSoft, shape),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(NovaLectoThemeTokens.radius.md))
                    .background(illustrationGradient(imagePath)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (imagePath) {
                        "illus_faro_luz" -> drawLighthouseScene()
                        "illus_constelaciones" -> drawConstellationScene()
                        "illus_bosque_brujula" -> drawForestCompassScene()
                        "illus_reloj_arena" -> drawHourglassScene()
                        "illus_huellas_niebla" -> drawMistTracksScene()
                        "illus_planetas" -> drawPlanetsScene()
                        "illus_dirigible" -> drawAirshipScene()
                        else -> drawDefaultStoryScene()
                    }
                }
            }

            if (!caption.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                )
            }
        }
    }
}

private fun illustrationGradient(imagePath: String?): Brush = when (imagePath) {
    "illus_faro_luz", "illus_constelaciones" -> Brush.linearGradient(
        listOf(Color(0xFF1A2859), Color(0xFF47379E)),
    )
    "illus_bosque_brujula" -> Brush.linearGradient(
        listOf(Color(0xFF176651), Color(0xFF397C56)),
    )
    "illus_reloj_arena" -> Brush.linearGradient(
        listOf(Color(0xFF1F2D5A), Color(0xFF3A5BA0)),
    )
    "illus_huellas_niebla" -> Brush.linearGradient(
        listOf(Color(0xFF284D4A), Color(0xFF5D8A7B)),
    )
    "illus_planetas" -> Brush.linearGradient(
        listOf(Color(0xFF10193F), Color(0xFF3B2B85)),
    )
    "illus_dirigible" -> Brush.linearGradient(
        listOf(Color(0xFF2B4C9B), Color(0xFF6B78E5)),
    )
    else -> Brush.linearGradient(
        listOf(NovaLectoPalette.SapphireBlue, NovaLectoPalette.MagicViolet),
    )
}

private fun DrawScope.drawLighthouseScene() {
    val w = size.width
    val h = size.height
    drawSceneStar(Offset(w * 0.16f, h * 0.22f), w * 0.025f, NovaLectoPalette.StarlightGold)
    drawSceneStar(Offset(w * 0.84f, h * 0.20f), w * 0.020f, Color.White)
    // Haz de luz
    drawPath(
        Path().apply {
            moveTo(w * 0.34f, h * 0.26f)
            lineTo(w * 0.98f, h * 0.08f)
            lineTo(w * 0.98f, h * 0.44f)
            close()
        },
        color = NovaLectoPalette.StarlightGold.copy(alpha = 0.28f),
    )
    // Faro
    drawPath(
        Path().apply {
            moveTo(w * 0.27f, h * 0.28f)
            lineTo(w * 0.37f, h * 0.28f)
            lineTo(w * 0.41f, h * 0.78f)
            lineTo(w * 0.23f, h * 0.78f)
            close()
        },
        color = Color(0xFFFFF8EB),
    )
    drawRoundRect(
        color = NovaLectoPalette.StarlightGold,
        topLeft = Offset(w * 0.27f, h * 0.20f),
        size = Size(w * 0.10f, h * 0.09f),
        cornerRadius = CornerRadius(10f, 10f),
    )
    // Mar
    drawRect(
        color = Color(0xFF142147),
        topLeft = Offset(0f, h * 0.74f),
        size = Size(w, h * 0.26f),
    )
}

private fun DrawScope.drawConstellationScene() {
    val w = size.width
    val h = size.height
    val pts = listOf(
        Offset(w * 0.18f, h * 0.62f),
        Offset(w * 0.34f, h * 0.36f),
        Offset(w * 0.52f, h * 0.48f),
        Offset(w * 0.68f, h * 0.24f),
        Offset(w * 0.84f, h * 0.40f),
    )
    for (i in 0 until pts.lastIndex) {
        drawLine(
            color = NovaLectoPalette.StarlightGold.copy(alpha = 0.55f),
            start = pts[i],
            end = pts[i + 1],
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }
    pts.forEach { p ->
        drawSceneStar(p, w * 0.026f, NovaLectoPalette.StarlightGold)
    }
}

private fun DrawScope.drawForestCompassScene() {
    val w = size.width
    val h = size.height
    drawCircle(color = NovaLectoPalette.StarlightGold.copy(alpha = 0.22f), radius = h * 0.38f, center = center)
    drawCircle(color = NovaLectoPalette.StarlightGold, radius = h * 0.28f, center = center)
    drawCircle(color = Color(0xFFFFFDF8), radius = h * 0.22f, center = center)
    drawPath(
        Path().apply {
            moveTo(center.x, center.y - h * 0.16f)
            lineTo(center.x - h * 0.05f, center.y)
            lineTo(center.x + h * 0.05f, center.y)
            close()
        },
        color = NovaLectoPalette.CoralError,
    )
    drawPath(
        Path().apply {
            moveTo(center.x, center.y + h * 0.16f)
            lineTo(center.x - h * 0.05f, center.y)
            lineTo(center.x + h * 0.05f, center.y)
            close()
        },
        color = NovaLectoPalette.SapphireBlue,
    )
}

private fun DrawScope.drawHourglassScene() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = NovaLectoPalette.StarlightGold,
        topLeft = Offset(w * 0.38f, h * 0.16f),
        size = Size(w * 0.24f, h * 0.06f),
        cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
        color = NovaLectoPalette.StarlightGold,
        topLeft = Offset(w * 0.38f, h * 0.78f),
        size = Size(w * 0.24f, h * 0.06f),
        cornerRadius = CornerRadius(8f, 8f),
    )
    val glass = Path().apply {
        moveTo(w * 0.40f, h * 0.22f)
        lineTo(w * 0.60f, h * 0.22f)
        lineTo(w * 0.50f, h * 0.50f)
        lineTo(w * 0.60f, h * 0.78f)
        lineTo(w * 0.40f, h * 0.78f)
        lineTo(w * 0.50f, h * 0.50f)
        close()
    }
    drawPath(glass, color = Color.White.copy(alpha = 0.20f))
    drawPath(glass, color = Color.White, style = Stroke(width = 4f))
    drawCircle(color = NovaLectoPalette.StarlightGold, radius = h * 0.04f, center = Offset(w * 0.50f, h * 0.46f))
    drawCircle(color = NovaLectoPalette.StarlightGold, radius = h * 0.03f, center = Offset(w * 0.50f, h * 0.58f))
}

private fun DrawScope.drawMistTracksScene() {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(0f, h * 0.85f)
            lineTo(w * 0.30f, h * 0.30f)
            lineTo(w * 0.62f, h * 0.85f)
            close()
        },
        color = Color.White.copy(alpha = 0.22f),
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.42f, h * 0.85f)
            lineTo(w * 0.74f, h * 0.26f)
            lineTo(w, h * 0.85f)
            close()
        },
        color = Color.White.copy(alpha = 0.30f),
    )
    listOf(0.32f, 0.46f, 0.60f).forEachIndexed { i, xRatio ->
        val y = h * (0.68f - i * 0.07f)
        drawCircle(color = NovaLectoPalette.StarlightSoft, radius = h * 0.045f, center = Offset(w * xRatio, y))
    }
}

private fun DrawScope.drawPlanetsScene() {
    val w = size.width
    val h = size.height
    drawCircle(color = NovaLectoPalette.StarlightGold, radius = h * 0.14f, center = Offset(w * 0.20f, h * 0.50f))
    drawOval(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.10f, h * 0.20f),
        size = Size(w * 0.76f, h * 0.60f),
        style = Stroke(width = 3f),
    )
    drawCircle(color = Color(0xFF4ECDC4), radius = h * 0.09f, center = Offset(w * 0.46f, h * 0.30f))
    drawCircle(color = Color(0xFFE07A5F), radius = h * 0.13f, center = Offset(w * 0.72f, h * 0.56f))
    drawOval(
        color = NovaLectoPalette.StarlightGold,
        topLeft = Offset(w * 0.60f, h * 0.50f),
        size = Size(w * 0.24f, h * 0.12f),
        style = Stroke(width = 5f),
    )
}

private fun DrawScope.drawAirshipScene() {
    val w = size.width
    val h = size.height
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = h * 0.14f, center = Offset(w * 0.24f, h * 0.70f))
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = h * 0.18f, center = Offset(w * 0.40f, h * 0.68f))
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = h * 0.15f, center = Offset(w * 0.76f, h * 0.72f))
    drawOval(
        color = NovaLectoPalette.StarlightGold,
        topLeft = Offset(w * 0.30f, h * 0.22f),
        size = Size(w * 0.40f, h * 0.28f),
    )
    drawRoundRect(
        color = Color(0xFFFFF8EC),
        topLeft = Offset(w * 0.43f, h * 0.54f),
        size = Size(w * 0.14f, h * 0.08f),
        cornerRadius = CornerRadius(8f, 8f),
    )
}

private fun DrawScope.drawDefaultStoryScene() {
    drawSceneStar(center, size.minDimension * 0.16f, NovaLectoPalette.StarlightGold)
}

private fun DrawScope.drawSceneStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
) {
    val innerRadius = outerRadius * 0.38f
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
