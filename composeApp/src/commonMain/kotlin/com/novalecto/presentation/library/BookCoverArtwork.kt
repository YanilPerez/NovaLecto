package com.novalecto.presentation.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.novalecto.domain.model.BookGenre
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Portada ilustrada generada vectorialmente para cada libro de NovaLecto.
 * Combina lomo editorial, degradado temático por género y una escena ilustrativa acorde al libro.
 */
@Composable
fun BookCoverIllustration(
    coverPath: String?,
    genre: BookGenre,
    title: String,
    modifier: Modifier = Modifier,
    showTitleOverlay: Boolean = true,
) {
    val style = genre.visualStyle()
    val shape = RoundedCornerShape(NovaLectoThemeTokens.radius.md)

    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(style.coverStart, style.coverEnd),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Lomo izquierdo del libro
            drawRect(
                color = Color.Black.copy(alpha = 0.16f),
                topLeft = Offset.Zero,
                size = Size(w * 0.09f, h),
            )
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = Offset(w * 0.09f, 0f),
                end = Offset(w * 0.09f, h),
                strokeWidth = 2f,
            )

            // Halo suave central
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.54f, h * 0.40f),
                    radius = w * 0.44f,
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.54f, h * 0.40f),
            )

            when (coverPath) {
                "cover_faro" -> drawLighthouseCover(style.accentColor)
                "cover_brujula" -> drawForestCompassCover(style.accentColor)
                "cover_reloj" -> drawHourglassCover(style.accentColor)
                "cover_huellas" -> drawMountainTracksCover(style.accentColor)
                "cover_planetas" -> drawSolarSystemCover(style.accentColor)
                "cover_ciudad" -> drawCloudAirshipCover(style.accentColor)
                else -> when (genre) {
                    BookGenre.FANTASY -> drawLighthouseCover(style.accentColor)
                    BookGenre.ADVENTURE -> drawForestCompassCover(style.accentColor)
                    BookGenre.MYSTERY -> drawHourglassCover(style.accentColor)
                    BookGenre.ANIMALS -> drawMountainTracksCover(style.accentColor)
                    BookGenre.SCIENCE -> drawSolarSystemCover(style.accentColor)
                }
            }
        }

        // Etiqueta superior de género
        Surface(
            shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
            color = Color.Black.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
        ) {
            Text(
                text = genre.displayLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }

        if (showTitleOverlay) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.58f),
                            ),
                        ),
                    )
                    .padding(start = 14.dp, end = 10.dp, top = 16.dp, bottom = 10.dp),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLighthouseCover(accent: Color) {
    val w = size.width
    val h = size.height

    // Estrellas
    drawCoverStar(Offset(w * 0.28f, h * 0.20f), w * 0.045f, accent)
    drawCoverStar(Offset(w * 0.78f, h * 0.24f), w * 0.035f, Color.White.copy(alpha = 0.9f))
    drawCircle(color = accent.copy(alpha = 0.8f), radius = w * 0.018f, center = Offset(w * 0.42f, h * 0.14f))

    // Haz de luz
    val beam = Path().apply {
        moveTo(w * 0.54f, h * 0.30f)
        lineTo(w * 0.96f, h * 0.18f)
        lineTo(w * 0.96f, h * 0.42f)
        close()
    }
    drawPath(beam, color = accent.copy(alpha = 0.32f))

    // Torre del faro
    val tower = Path().apply {
        moveTo(w * 0.46f, h * 0.33f)
        lineTo(w * 0.62f, h * 0.33f)
        lineTo(w * 0.68f, h * 0.68f)
        lineTo(w * 0.40f, h * 0.68f)
        close()
    }
    drawPath(tower, color = Color(0xFFFFF8EC))
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.47f, h * 0.26f),
        size = Size(w * 0.14f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
    )

    // Colina
    drawOval(
        color = Color(0xFF1D2459),
        topLeft = Offset(w * 0.18f, h * 0.62f),
        size = Size(w * 0.74f, h * 0.22f),
    )
}

private fun DrawScope.drawForestCompassCover(accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.55f
    val cy = h * 0.42f
    val r = w * 0.22f

    // Árboles estilizados al fondo
    val tree1 = Path().apply {
        moveTo(w * 0.26f, h * 0.44f); lineTo(w * 0.38f, h * 0.68f); lineTo(w * 0.14f, h * 0.68f); close()
    }
    val tree2 = Path().apply {
        moveTo(w * 0.80f, h * 0.46f); lineTo(w * 0.92f, h * 0.68f); lineTo(w * 0.68f, h * 0.68f); close()
    }
    drawPath(tree1, color = Color.White.copy(alpha = 0.18f))
    drawPath(tree2, color = Color.White.copy(alpha = 0.18f))

    // Brújula dorada
    drawCircle(color = accent, radius = r, center = Offset(cx, cy))
    drawCircle(color = Color(0xFFFFFDF7), radius = r * 0.78f, center = Offset(cx, cy))
    val north = Path().apply {
        moveTo(cx, cy - r * 0.56f)
        lineTo(cx - r * 0.18f, cy)
        lineTo(cx + r * 0.18f, cy)
        close()
    }
    val south = Path().apply {
        moveTo(cx, cy + r * 0.56f)
        lineTo(cx - r * 0.18f, cy)
        lineTo(cx + r * 0.18f, cy)
        close()
    }
    drawPath(north, color = Color(0xFFD94B4B))
    drawPath(south, color = Color(0xFF2B4C9B))
    drawCircle(color = accent, radius = r * 0.12f, center = Offset(cx, cy))
}

private fun DrawScope.drawHourglassCover(accent: Color) {
    val w = size.width
    val h = size.height

    drawCoverStar(Offset(w * 0.26f, h * 0.24f), w * 0.03f, accent)
    drawCoverStar(Offset(w * 0.80f, h * 0.28f), w * 0.03f, Color.White.copy(alpha = 0.75f))

    // Tapas del reloj de arena
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.34f, h * 0.24f),
        size = Size(w * 0.40f, h * 0.045f),
        cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.34f, h * 0.62f),
        size = Size(w * 0.40f, h * 0.045f),
        cornerRadius = CornerRadius(8f, 8f),
    )

    // Ampollas de vidrio
    val glass = Path().apply {
        moveTo(w * 0.38f, h * 0.29f)
        lineTo(w * 0.70f, h * 0.29f)
        lineTo(w * 0.54f, h * 0.45f)
        lineTo(w * 0.70f, h * 0.62f)
        lineTo(w * 0.38f, h * 0.62f)
        lineTo(w * 0.54f, h * 0.45f)
        close()
    }
    drawPath(glass, color = Color.White.copy(alpha = 0.22f))
    drawPath(glass, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.025f))

    // Arena dorada inferior
    val sand = Path().apply {
        moveTo(w * 0.54f, h * 0.50f)
        lineTo(w * 0.66f, h * 0.61f)
        lineTo(w * 0.42f, h * 0.61f)
        close()
    }
    drawPath(sand, color = accent)
}

private fun DrawScope.drawMountainTracksCover(accent: Color) {
    val w = size.width
    val h = size.height

    // Montañas
    val m1 = Path().apply {
        moveTo(w * 0.14f, h * 0.66f)
        lineTo(w * 0.42f, h * 0.30f)
        lineTo(w * 0.70f, h * 0.66f)
        close()
    }
    val m2 = Path().apply {
        moveTo(w * 0.42f, h * 0.66f)
        lineTo(w * 0.70f, h * 0.36f)
        lineTo(w * 0.94f, h * 0.66f)
        close()
    }
    drawPath(m1, color = Color.White.copy(alpha = 0.24f))
    drawPath(m2, color = Color.White.copy(alpha = 0.34f))

    // Huella estilizada
    val pawX = w * 0.54f
    val pawY = h * 0.50f
    drawOval(
        color = accent,
        topLeft = Offset(pawX - w * 0.08f, pawY - h * 0.04f),
        size = Size(w * 0.16f, h * 0.11f),
    )
    drawCircle(color = accent, radius = w * 0.032f, center = Offset(pawX - w * 0.09f, pawY - h * 0.07f))
    drawCircle(color = accent, radius = w * 0.032f, center = Offset(pawX - w * 0.03f, pawY - h * 0.10f))
    drawCircle(color = accent, radius = w * 0.032f, center = Offset(pawX + w * 0.03f, pawY - h * 0.10f))
    drawCircle(color = accent, radius = w * 0.032f, center = Offset(pawX + w * 0.09f, pawY - h * 0.07f))
}

private fun DrawScope.drawSolarSystemCover(accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.54f
    val cy = h * 0.42f

    // Órbita
    drawOval(
        color = Color.White.copy(alpha = 0.30f),
        topLeft = Offset(cx - w * 0.32f, cy - h * 0.14f),
        size = Size(w * 0.64f, h * 0.28f),
        style = Stroke(width = w * 0.018f),
    )

    // Planeta principal
    drawCircle(color = accent, radius = w * 0.16f, center = Offset(cx, cy))
    drawOval(
        color = Color(0xFFFFD873),
        topLeft = Offset(cx - w * 0.26f, cy - h * 0.045f),
        size = Size(w * 0.52f, h * 0.09f),
        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
    )

    // Luna y estrellas
    drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.26f, h * 0.27f))
    drawCoverStar(Offset(w * 0.80f, h * 0.22f), w * 0.04f, Color(0xFFFFD873))
    drawCoverStar(Offset(w * 0.30f, h * 0.56f), w * 0.03f, accent)
}

private fun DrawScope.drawCloudAirshipCover(accent: Color) {
    val w = size.width
    val h = size.height

    // Nubes
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = w * 0.11f, center = Offset(w * 0.30f, h * 0.58f))
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = w * 0.14f, center = Offset(w * 0.44f, h * 0.56f))
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = w * 0.10f, center = Offset(w * 0.58f, h * 0.59f))

    // Globo del dirigible
    drawOval(
        color = accent,
        topLeft = Offset(w * 0.28f, h * 0.24f),
        size = Size(w * 0.52f, h * 0.22f),
    )
    // Góndola
    drawRoundRect(
        color = Color(0xFFFFF8EC),
        topLeft = Offset(w * 0.44f, h * 0.49f),
        size = Size(w * 0.20f, h * 0.06f),
        cornerRadius = CornerRadius(6f, 6f),
    )
    drawLine(
        color = Color.White.copy(alpha = 0.8f),
        start = Offset(w * 0.46f, h * 0.45f),
        end = Offset(w * 0.46f, h * 0.49f),
        strokeWidth = 3f,
    )
    drawLine(
        color = Color.White.copy(alpha = 0.8f),
        start = Offset(w * 0.62f, h * 0.45f),
        end = Offset(w * 0.62f, h * 0.49f),
        strokeWidth = 3f,
    )
}

private fun DrawScope.drawCoverStar(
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
