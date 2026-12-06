package com.novalecto.presentation.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.novalecto.domain.model.SavedWord
import com.novalecto.domain.model.WordLookupResult
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens

/**
 * Tarjeta emergente discreta de diccionario que se muestra sin abandonar el lector.
 */
@Composable
fun DictionaryPopupCard(
    lookupResult: WordLookupResult,
    onToggleSaveWord: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = lookupResult.entry
    val shape = RoundedCornerShape(NovaLectoThemeTokens.radius.xl)

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, NovaLectoThemeTokens.colors.borderSoft),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = NovaLectoIcons.Book,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lookupResult.selectedWord,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (entry != null) {
                        Text(
                            text = entry.partOfSpeech,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Text(
                            text = "Diccionario local",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = NovaLectoIcons.Close,
                        contentDescription = "Cerrar definición",
                    )
                }
            }

            if (entry != null) {
                Text(
                    text = entry.definition,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                NovaLectoTintedPanel(
                    containerColor = NovaLectoThemeTokens.colors.starGoldSoft.copy(alpha = 0.65f),
                ) {
                    Text(
                        text = "Ejemplo: \"${entry.exampleSentence}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NovaLectoPalette.StarlightDark,
                    )
                }
            } else {
                NovaLectoTintedPanel(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                ) {
                    Text(
                        text = "Esta palabra todavía no está registrada en tu diccionario local.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (lookupResult.isSaved) {
                    NovaLectoSecondaryButton(
                        text = "Palabra guardada",
                        onClick = onToggleSaveWord,
                        leadingIcon = NovaLectoIcons.Bookmark,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    NovaLectoOutlinedButton(
                        text = "Guardar palabra",
                        onClick = onToggleSaveWord,
                        leadingIcon = NovaLectoIcons.Bookmark,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * Diálogo limpio para consultar las palabras guardadas del perfil infantil activo.
 */
@Composable
fun SavedWordsDialog(
    savedWords: List<SavedWord>,
    onRemoveWord: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Mis palabras guardadas (${savedWords.size})",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            if (savedWords.isEmpty()) {
                NovaLectoEmptyState(
                    title = "Aún no guardaste palabras",
                    description = "Toca cualquier palabra mientras lees para ver su significado y guardarla aquí.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = savedWords,
                        key = { it.normalizedWord },
                    ) { item ->
                        Surface(
                            shape = RoundedCornerShape(NovaLectoThemeTokens.radius.md),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.displayWord,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        item.partOfSpeech?.let { pos ->
                                            Text(
                                                text = pos,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                    TextButton(onClick = { onRemoveWord(item.normalizedWord) }) {
                                        Text("Quitar")
                                    }
                                }
                                HorizontalDivider(
                                    color = NovaLectoThemeTokens.colors.borderSoft.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(vertical = 6.dp),
                                )
                                Text(
                                    text = item.definition ?: "Palabra guardada durante la lectura (sin definición en el diccionario local).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            NovaLectoPrimaryButton(
                text = "Seguir leyendo",
                onClick = onDismiss,
            )
        },
    )
}
