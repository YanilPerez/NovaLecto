package com.novalecto.presentation.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.AdventureCompassIllustration
import com.novalecto.presentation.designsystem.illustrations.LanternErrorIllustration
import com.novalecto.presentation.theme.NovaLectoThemeTokens

/**
 * Estado de carga amigable con animación sutil y bloques skeleton opcionales.
 */
@Composable
fun NovaLectoLoadingState(
    message: String = "Preparando tu biblioteca mágica...",
    modifier: Modifier = Modifier,
    showSkeletonPreview: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(44.dp),
            strokeWidth = 4.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        if (showSkeletonPreview) {
            Spacer(modifier = Modifier.height(20.dp))
            NovaLectoShimmerPlaceholder(height = 68.dp, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            NovaLectoShimmerPlaceholder(height = 18.dp, modifier = Modifier.fillMaxWidth(0.7f))
        }
    }
}

/**
 * Bloque skeleton con pulso suave para representar contenido en preparación.
 */
@Composable
fun NovaLectoShimmerPlaceholder(
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmerPulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(NovaLectoThemeTokens.radius.md))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)),
    )
}

/**
 * Estado vacío con ilustración de brújula e invitación clara a explorar.
 */
@Composable
fun NovaLectoEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AdventureCompassIllustration(size = 112.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            NovaLectoPrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                leadingIcon = NovaLectoIcons.Missions,
            )
        }
    }
}

/**
 * Estado de error tranquilo y comprensible para niños con opción de reintento.
 */
@Composable
fun NovaLectoErrorState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    retryLabel: String = "Intentar de nuevo",
    onRetryClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LanternErrorIllustration(size = 112.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (onRetryClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            NovaLectoSecondaryButton(
                text = retryLabel,
                onClick = onRetryClick,
                leadingIcon = NovaLectoIcons.Refresh,
            )
        }
    }
}
