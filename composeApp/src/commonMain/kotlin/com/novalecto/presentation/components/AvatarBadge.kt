package com.novalecto.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.novalecto.domain.model.Avatar
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens

/**
 * Insignia ilustrada de avatar reutilizable para selección y visualización de perfiles.
 */
@Composable
fun NovaLectoAvatarBadge(
    assetKey: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val palette = avatarVisualPalette(assetKey)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.background),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
            when (assetKey) {
                "avatar_owl" -> drawOwl(palette.primary, palette.accent)
                "avatar_fox" -> drawFox(palette.primary, palette.accent)
                "avatar_cat" -> drawCat(palette.primary, palette.accent)
                "avatar_dragon" -> drawDragon(palette.primary, palette.accent)
                "avatar_astronaut" -> drawAstronaut(palette.primary, palette.accent)
                "avatar_compass" -> drawCompassEmblem(palette.primary, palette.accent)
                else -> drawStarExplorer(palette.primary, palette.accent)
            }
        }
    }
}

@Composable
fun AvatarOptionCard(
    avatar: Avatar,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "avatarCardBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            NovaLectoThemeTokens.colors.borderSoft
        },
        label = "avatarCardBorder",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(NovaLectoThemeTokens.radius.md),
        color = containerColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NovaLectoAvatarBadge(assetKey = avatar.assetKey, size = 56.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = avatar.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class AvatarPalette(
    val background: Color,
    val primary: Color,
    val accent: Color,
)

private fun avatarVisualPalette(assetKey: String?): AvatarPalette = when (assetKey) {
    "avatar_owl" -> AvatarPalette(NovaLectoPalette.SapphireSoft, NovaLectoPalette.SapphireBlue, NovaLectoPalette.StarlightGold)
    "avatar_fox" -> AvatarPalette(NovaLectoPalette.StarlightSoft, NovaLectoPalette.StarlightAmber, NovaLectoPalette.InkPrimary)
    "avatar_cat" -> AvatarPalette(NovaLectoPalette.MagicVioletSoft, NovaLectoPalette.MagicViolet, NovaLectoPalette.StarlightGold)
    "avatar_dragon" -> AvatarPalette(NovaLectoPalette.AdventureEmeraldSoft, NovaLectoPalette.AdventureEmerald, NovaLectoPalette.StarlightGold)
    "avatar_astronaut" -> AvatarPalette(NovaLectoPalette.SkyTintSurface, NovaLectoPalette.SapphireBlueDark, NovaLectoPalette.AdventureEmerald)
    "avatar_compass" -> AvatarPalette(NovaLectoPalette.ParchmentWarm, NovaLectoPalette.SapphireBlue, NovaLectoPalette.StarlightAmber)
    else -> AvatarPalette(NovaLectoPalette.SapphireSoft, NovaLectoPalette.SapphireBlue, NovaLectoPalette.StarlightGold)
}

private fun DrawScope.drawOwl(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    drawCircle(color = primary, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.56f))
    // Orejas
    drawPath(
        Path().apply {
            moveTo(w * 0.22f, h * 0.34f); lineTo(w * 0.32f, h * 0.14f); lineTo(w * 0.42f, h * 0.30f); close()
        },
        color = primary,
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.78f, h * 0.34f); lineTo(w * 0.68f, h * 0.14f); lineTo(w * 0.58f, h * 0.30f); close()
        },
        color = primary,
    )
    // Ojos
    drawCircle(color = Color.White, radius = w * 0.14f, center = Offset(w * 0.37f, h * 0.50f))
    drawCircle(color = Color.White, radius = w * 0.14f, center = Offset(w * 0.63f, h * 0.50f))
    drawCircle(color = NovaLectoPalette.InkPrimary, radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.50f))
    drawCircle(color = NovaLectoPalette.InkPrimary, radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.50f))
    // Pico
    drawPath(
        Path().apply {
            moveTo(w * 0.44f, h * 0.58f); lineTo(w * 0.56f, h * 0.58f); lineTo(w * 0.50f, h * 0.70f); close()
        },
        color = accent,
    )
}

private fun DrawScope.drawFox(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(w * 0.18f, h * 0.42f); lineTo(w * 0.26f, h * 0.14f); lineTo(w * 0.44f, h * 0.32f); close()
            moveTo(w * 0.82f, h * 0.42f); lineTo(w * 0.74f, h * 0.14f); lineTo(w * 0.56f, h * 0.32f); close()
        },
        color = primary,
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.18f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.30f)
            lineTo(w * 0.82f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.84f)
            close()
        },
        color = primary,
    )
    drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.50f))
    drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.50f))
    drawCircle(color = accent, radius = w * 0.045f, center = Offset(w * 0.37f, h * 0.50f))
    drawCircle(color = accent, radius = w * 0.045f, center = Offset(w * 0.63f, h * 0.50f))
    drawCircle(color = accent, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.74f))
}

private fun DrawScope.drawCat(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(w * 0.20f, h * 0.46f); lineTo(w * 0.24f, h * 0.16f); lineTo(w * 0.44f, h * 0.34f); close()
            moveTo(w * 0.80f, h * 0.46f); lineTo(w * 0.76f, h * 0.16f); lineTo(w * 0.56f, h * 0.34f); close()
        },
        color = primary,
    )
    drawCircle(color = primary, radius = w * 0.34f, center = Offset(w * 0.50f, h * 0.56f))
    drawCircle(color = accent, radius = w * 0.075f, center = Offset(w * 0.38f, h * 0.52f))
    drawCircle(color = accent, radius = w * 0.075f, center = Offset(w * 0.62f, h * 0.52f))
    drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.65f))
}

private fun DrawScope.drawDragon(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    // Cresta dorada
    drawPath(
        Path().apply {
            moveTo(w * 0.42f, h * 0.24f); lineTo(w * 0.50f, h * 0.10f); lineTo(w * 0.58f, h * 0.24f); close()
        },
        color = accent,
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.18f, h * 0.26f),
        size = Size(w * 0.64f, h * 0.56f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.24f, w * 0.24f),
    )
    drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.37f, h * 0.48f))
    drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.63f, h * 0.48f))
    drawCircle(color = NovaLectoPalette.InkPrimary, radius = w * 0.045f, center = Offset(w * 0.38f, h * 0.48f))
    drawCircle(color = NovaLectoPalette.InkPrimary, radius = w * 0.045f, center = Offset(w * 0.62f, h * 0.48f))
    drawArc(
        color = accent,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.35f, h * 0.56f),
        size = Size(w * 0.30f, h * 0.16f),
        style = Stroke(width = w * 0.05f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawAstronaut(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    drawCircle(color = Color.White, radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.52f))
    drawCircle(
        color = primary,
        radius = w * 0.38f,
        center = Offset(w * 0.50f, h * 0.52f),
        style = Stroke(width = w * 0.06f),
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.24f, h * 0.36f),
        size = Size(w * 0.52f, h * 0.30f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f, w * 0.14f),
    )
    drawCircle(color = accent, radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.49f))
}

private fun DrawScope.drawCompassEmblem(primary: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.5f, h * 0.5f)
    drawCircle(color = accent, radius = w * 0.38f, center = center)
    drawCircle(color = Color.White, radius = w * 0.28f, center = center)
    drawPath(
        Path().apply {
            moveTo(center.x, h * 0.22f); lineTo(w * 0.42f, center.y); lineTo(w * 0.58f, center.y); close()
        },
        color = primary,
    )
    drawPath(
        Path().apply {
            moveTo(center.x, h * 0.78f); lineTo(w * 0.42f, center.y); lineTo(w * 0.58f, center.y); close()
        },
        color = accent,
    )
}

private fun DrawScope.drawStarExplorer(primary: Color, accent: Color) {
    drawCircle(color = primary, radius = size.minDimension * 0.34f, center = center)
    drawCircle(color = accent, radius = size.minDimension * 0.14f, center = center)
}
