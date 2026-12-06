package com.novalecto.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.BookDetailInfo
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.components.NovaLectoTopBar
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BookDetailRoute(
    profileId: Long,
    bookId: Long,
    onBackClick: () -> Unit,
    onOpenReader: () -> Unit,
    viewModel: BookDetailViewModel = koinViewModel(
        key = "book_detail_${profileId}_$bookId",
        parameters = { parametersOf(profileId, bookId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onContinueReading = onOpenReader,
        onConsumeStatusMessage = viewModel::consumeStatusMessage,
    )
}

@Composable
fun BookDetailScreen(
    uiState: BookDetailUiState,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onContinueReading: () -> Unit,
    onConsumeStatusMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onConsumeStatusMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            NovaLectoTopBar(
                title = "Detalle del libro",
                subtitle = uiState.detail?.book?.author,
                onBackClick = onBackClick,
                actions = {
                    uiState.detail?.let { detail ->
                        FavoriteToggleIconButton(
                            isFavorite = detail.isFavorite,
                            onClick = onToggleFavorite,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            StarrySparklesBackground(modifier = Modifier.fillMaxSize())

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        NovaLectoLoadingState(message = "Cargando detalles del libro...")
                    }
                }

                uiState.detail == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        NovaLectoEmptyState(
                            title = "Libro no disponible",
                            description = "Este libro no se encuentra publicado o ya no está en la biblioteca.",
                            actionLabel = "Volver a la biblioteca",
                            onActionClick = onBackClick,
                        )
                    }
                }

                else -> {
                    val detail = uiState.detail
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val isWide = maxWidth >= 720.dp
                        Column(
                            modifier = Modifier
                                .widthIn(max = 960.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    BookCoverIllustration(
                                        coverPath = detail.book.coverPath,
                                        genre = detail.book.genre,
                                        title = detail.book.title,
                                        modifier = Modifier.width(230.dp),
                                    )
                                    BookHeaderAndActions(
                                        detail = detail,
                                        onToggleFavorite = onToggleFavorite,
                                        onContinueReading = onContinueReading,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BookCoverIllustration(
                                        coverPath = detail.book.coverPath,
                                        genre = detail.book.genre,
                                        title = detail.book.title,
                                        modifier = Modifier.width(196.dp),
                                    )
                                }
                                BookHeaderAndActions(
                                    detail = detail,
                                    onToggleFavorite = onToggleFavorite,
                                    onContinueReading = onContinueReading,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            NovaLectoTintedPanel {
                                Text(
                                    text = "Sobre esta historia",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = detail.book.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            ChaptersSection(
                                chapters = detail.chapters,
                                currentChapterId = detail.readingProgress?.currentChapterId,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookHeaderAndActions(
    detail: BookDetailInfo,
    onToggleFavorite: () -> Unit,
    onContinueReading: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val book = detail.book
    val genreStyle = book.genre.visualStyle()
    val progress = detail.readingProgress

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Autor: ${book.author}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LibraryBadgePill(
                text = book.genre.displayLabel(),
                containerColor = genreStyle.containerColor,
                contentColor = genreStyle.contentColor,
            )
            LibraryBadgePill(
                text = book.ageGroup.displayLabel(),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            LibraryBadgePill(
                text = book.difficulty.displayLabel(),
                containerColor = NovaLectoThemeTokens.colors.starGoldSoft,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            LibraryBadgePill(
                text = book.lengthCategory.displayLabel(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (progress != null) {
            NovaLectoTintedPanel(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            ) {
                BookReadingProgressBlock(progress = progress)
                detail.currentChapter?.let { chapter ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Último capítulo: ${chapter.chapterNumber}. ${chapter.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        val primaryLabel = when {
            progress == null -> "Comenzar lectura"
            progress.isCompleted -> "Volver a leer"
            else -> "Continuar lectura"
        }

        NovaLectoPrimaryButton(
            text = primaryLabel,
            onClick = onContinueReading,
            leadingIcon = NovaLectoIcons.Play,
            modifier = Modifier.fillMaxWidth(),
        )

        if (detail.isFavorite) {
            NovaLectoSecondaryButton(
                text = "Quitar de favoritos",
                onClick = onToggleFavorite,
                leadingIcon = NovaLectoIcons.Favorite,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            NovaLectoOutlinedButton(
                text = "Agregar a favoritos",
                onClick = onToggleFavorite,
                leadingIcon = NovaLectoIcons.FavoriteBorder,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChaptersSection(
    chapters: List<BookChapter>,
    currentChapterId: Long?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Capítulos (${chapters.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        if (chapters.isEmpty()) {
            NovaLectoTintedPanel {
                Text(
                    text = "Este libro aún no tiene capítulos listados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            chapters.forEach { chapter ->
                val isCurrent = currentChapterId != null && chapter.id == currentChapterId
                NovaLectoElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = chapter.chapterNumber.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (isCurrent) {
                                Text(
                                    text = "Tu punto actual de lectura",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Actual",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
