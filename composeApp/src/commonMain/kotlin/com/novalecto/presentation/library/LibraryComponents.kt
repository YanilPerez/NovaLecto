package com.novalecto.presentation.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.model.ResumeReadingResult
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import kotlin.math.roundToInt

@Composable
fun LibraryBadgePill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
        color = containerColor,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun FavoriteToggleIconButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isFavorite) {
            NovaLectoPalette.CoralErrorSoft
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        label = "favContainer",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isFavorite) {
            NovaLectoPalette.CoralError
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "favIcon",
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isFavorite) NovaLectoIcons.Favorite else NovaLectoIcons.FavoriteBorder,
                contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun BookReadingProgressBlock(
    progress: ReadingProgress,
    modifier: Modifier = Modifier,
) {
    val clampedPercent = progress.progressPercent.coerceIn(0.0, 100.0)
    val roundedPercent = clampedPercent.roundToInt()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (progress.isCompleted) "Lectura completada" else "Progreso de lectura",
                style = MaterialTheme.typography.labelMedium,
                color = if (progress.isCompleted) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
            Text(
                text = "$roundedPercent%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (clampedPercent / 100.0).toFloat() },
            color = if (progress.isCompleted) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(NovaLectoThemeTokens.radius.pill)),
        )
    }
}

@Composable
fun ResumeReadingPreviewDialog(
    result: ResumeReadingResult,
    onDismiss: () -> Unit,
) {
    val chapterText = result.chapter?.let {
        "Capítulo ${it.chapterNumber}: ${it.title}"
    } ?: "Inicio del libro"
    val actionTitle = if (result.wasAlreadyStarted) {
        "Continuando lectura"
    } else {
        "Lectura iniciada"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NovaLectoIcons.Library,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        title = {
            Text(
                text = actionTitle,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = result.book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(NovaLectoThemeTokens.radius.md),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Punto guardado",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapterText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BookReadingProgressBlock(progress = result.progress)
                    }
                }
                Text(
                    text = "Tu avance quedó guardado en este perfil. El lector interactivo de capítulos se habilitará en la próxima fase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            NovaLectoPrimaryButton(
                text = "Entendido",
                onClick = onDismiss,
            )
        },
    )
}
