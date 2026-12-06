package com.novalecto.presentation.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.ContentBlockType
import com.novalecto.domain.model.ReadingProgressCalculator
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoErrorState
import com.novalecto.presentation.designsystem.components.NovaLectoIconButton
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ReaderRoute(
    profileId: Long,
    bookId: Long,
    onBackClick: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel(
        key = "reader_${profileId}_$bookId",
        parameters = { parametersOf(profileId, bookId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReaderScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onIncreaseFontSize = viewModel::increaseFontSize,
        onDecreaseFontSize = viewModel::decreaseFontSize,
        onPreviousChapter = viewModel::goToPreviousChapter,
        onNextOrComplete = viewModel::goToNextChapterOrComplete,
        onVisibleBlockChanged = viewModel::onVisibleBlockChanged,
        onScrollHandled = viewModel::onScrollHandled,
        onWordSelected = viewModel::onWordSelected,
        onDismissDictionary = viewModel::dismissDictionaryPopup,
        onToggleSaveWord = viewModel::toggleSaveCurrentWord,
        onOpenSavedWords = viewModel::openSavedWordsDialog,
        onCloseSavedWords = viewModel::closeSavedWordsDialog,
        onRemoveSavedWord = viewModel::removeSavedWord,
        onDismissCompletionBanner = viewModel::dismissCompletionBanner,
        onConsumeStatusMessage = viewModel::consumeStatusMessage,
    )
}

@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    onBackClick: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextOrComplete: () -> Unit,
    onVisibleBlockChanged: (Long) -> Unit,
    onScrollHandled: () -> Unit,
    onWordSelected: (blockId: Long, word: String, range: IntRange) -> Unit,
    onDismissDictionary: () -> Unit,
    onToggleSaveWord: () -> Unit,
    onOpenSavedWords: () -> Unit,
    onCloseSavedWords: () -> Unit,
    onRemoveSavedWord: (String) -> Unit,
    onDismissCompletionBanner: () -> Unit,
    onConsumeStatusMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onConsumeStatusMessage()
        }
    }

    val activeChapter = uiState.activeChapter
    val blocks = activeChapter?.blocks.orEmpty()

    // Restaura la posición exacta del bloque guardado al abrir o cambiar de capítulo.
    LaunchedEffect(uiState.scrollToBlockId, blocks) {
        val targetId = uiState.scrollToBlockId ?: return@LaunchedEffect
        val blockIdx = blocks.indexOfFirst { it.id == targetId }
        if (blockIdx >= 0) {
            // +1 por la cabecera del capítulo al inicio de la lista
            listState.scrollToItem(blockIdx + 1)
        } else {
            listState.scrollToItem(0)
        }
        onScrollHandled()
    }

    // Guarda automáticamente el bloque visible mientras el lector avanza o retrocede.
    LaunchedEffect(listState, blocks) {
        if (blocks.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            val firstIdx = listState.firstVisibleItemIndex
            val blockIdx = (firstIdx - 1).coerceIn(0, blocks.lastIndex)
            blocks.getOrNull(blockIdx)?.id
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { visibleBlockId ->
                onVisibleBlockChanged(visibleBlockId)
            }
    }

    if (uiState.showSavedWordsDialog) {
        SavedWordsDialog(
            savedWords = uiState.savedWords,
            onRemoveWord = onRemoveWord,
            onDismiss = onCloseSavedWords,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NovaLectoPalette.ParchmentBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            ReaderTopBar(
                title = uiState.book?.title ?: "Lector",
                chapterSubtitle = activeChapter?.let {
                    "Capítulo ${it.chapter.chapterNumber} de ${uiState.chapters.size}"
                },
                progressPercent = uiState.progressPercent,
                isCompleted = uiState.isCompleted,
                fontSizeSp = uiState.fontSizeSp,
                savedWordsCount = uiState.savedWords.size,
                onBackClick = onBackClick,
                onDecreaseFontSize = onDecreaseFontSize,
                onIncreaseFontSize = onIncreaseFontSize,
                onOpenSavedWords = onOpenSavedWords,
            )
        },
        bottomBar = {
            if (uiState.book != null && uiState.chapters.isNotEmpty()) {
                ReaderBottomNavigationBar(
                    canGoPrevious = uiState.canGoPrevious,
                    isLastChapter = uiState.isLastChapter,
                    isCompleted = uiState.isCompleted,
                    progressPercent = uiState.progressPercent,
                    onPreviousClick = onPreviousChapter,
                    onNextOrCompleteClick = onNextOrComplete,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NovaLectoPalette.ParchmentBackground),
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NovaLectoLoadingState(message = "Abriendo tu libro...")
                    }
                }

                uiState.errorMessage != null || uiState.book == null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NovaLectoErrorState(
                            title = "No se pudo abrir la lectura",
                            description = uiState.errorMessage ?: "El libro no está disponible.",
                            retryLabel = "Volver",
                            onRetryClick = onBackClick,
                        )
                    }
                }

                uiState.chapters.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NovaLectoEmptyState(
                            title = "Este libro aún no tiene capítulos",
                            description = "Vuelve más adelante para descubrir su contenido.",
                            actionLabel = "Volver",
                            onActionClick = onBackClick,
                        )
                    }
                }

                else -> {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val isWide = maxWidth >= 720.dp
                        val horizontalPadding = if (isWide) 36.dp else 20.dp

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = 22.dp,
                                bottom = if (uiState.lookupResult != null) 220.dp else 36.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            item(key = "chapter_header_${activeChapter?.chapter?.id}") {
                                activeChapter?.let { ch ->
                                    ChapterHeaderBlock(
                                        chapterNumber = ch.chapter.chapterNumber,
                                        chapterTitle = ch.chapter.title,
                                        fontSizeSp = uiState.fontSizeSp,
                                    )
                                }
                            }

                            items(
                                items = blocks,
                                key = { block -> "block_${block.id}" },
                            ) { block ->
                                ReaderContentBlockItem(
                                    block = block,
                                    fontSizeSp = uiState.fontSizeSp,
                                    selectedRange = if (uiState.selectedBlockIdForHighlight == block.id) {
                                        uiState.selectedWordRange
                                    } else {
                                        null
                                    },
                                    onWordTapped = { word, range ->
                                        onWordSelected(block.id, word, range)
                                    },
                                )
                            }

                            if (uiState.justCompletedBanner) {
                                item(key = "book_completed_banner") {
                                    BookCompletedCallout(
                                        bookTitle = uiState.book.title,
                                        onBackToDetail = onBackClick,
                                        onKeepReading = onDismissCompletionBanner,
                                    )
                                }
                            }
                        }

                        // Diccionario emergente discreto en la parte inferior del lector
                        this@Box.AnimatedVisibility(
                            visible = uiState.lookupResult != null,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            uiState.lookupResult?.let { result ->
                                DictionaryPopupCard(
                                    lookupResult = result,
                                    onToggleSaveWord = onToggleSaveWord,
                                    onDismiss = onDismissDictionary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderTopBar(
    title: String,
    chapterSubtitle: String?,
    progressPercent: Double,
    isCompleted: Boolean,
    fontSizeSp: Int,
    savedWordsCount: Int,
    onBackClick: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    onOpenSavedWords: () -> Unit,
) {
    Surface(
        color = Color(0xFFFFFCF6),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NovaLectoIconButton(
                    icon = NovaLectoIcons.Back,
                    contentDescription = "Salir del lector",
                    onClick = onBackClick,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!chapterSubtitle.isNullOrBlank()) {
                        Text(
                            text = chapterSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                // Controles discretos para aumentar/disminuir tamaño de letra
                Surface(
                    shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, NovaLectoThemeTokens.colors.borderSoft),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        FontStepButton(
                            label = "A-",
                            enabled = fontSizeSp > ReadingProgressCalculator.MIN_FONT_SIZE_SP,
                            onClick = onDecreaseFontSize,
                        )
                        Text(
                            text = "${fontSizeSp}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        FontStepButton(
                            label = "A+",
                            enabled = fontSizeSp < ReadingProgressCalculator.MAX_FONT_SIZE_SP,
                            onClick = onIncreaseFontSize,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onOpenSavedWords,
                    shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = NovaLectoIcons.Bookmark,
                            contentDescription = "Mis palabras guardadas",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        if (savedWordsCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = savedWordsCount.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (progressPercent.coerceIn(0.0, 100.0) / 100.0).toFloat() },
                color = if (isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Butt,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
            )
        }
    }
}

@Composable
private fun FontStepButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
        color = Color.Transparent,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ChapterHeaderBlock(
    chapterNumber: Int,
    chapterTitle: String,
    fontSizeSp: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = "Capítulo $chapterNumber",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        Text(
            text = chapterTitle,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = (fontSizeSp + 6).coerceAtLeast(22).sp,
                lineHeight = ((fontSizeSp + 6).coerceAtLeast(22) * 1.25f).sp,
            ),
            color = NovaLectoPalette.InkPrimary,
        )
        Text(
            text = "Toca cualquier palabra para ver su significado.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(
            color = NovaLectoThemeTokens.colors.borderSoft.copy(alpha = 0.65f),
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun ReaderContentBlockItem(
    block: ContentBlock,
    fontSizeSp: Int,
    selectedRange: IntRange?,
    onWordTapped: (String, IntRange) -> Unit,
) {
    when (block.blockType) {
        ContentBlockType.SUBTITLE -> {
            block.textContent?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = (fontSizeSp + 3).sp,
                        lineHeight = ((fontSizeSp + 3) * 1.35f).sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        ContentBlockType.TEXT -> {
            block.textContent?.let { paragraph ->
                InteractiveReadingParagraph(
                    text = paragraph,
                    fontSizeSp = fontSizeSp,
                    selectedRange = selectedRange,
                    onWordTapped = onWordTapped,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        ContentBlockType.IMAGE -> {
            ReaderIllustrationBlock(
                imagePath = block.imagePath,
                caption = block.caption,
            )
        }
    }
}

@Composable
private fun BookCompletedCallout(
    bookTitle: String,
    onBackToDetail: () -> Unit,
    onKeepReading: () -> Unit,
) {
    NovaLectoTintedPanel(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = "¡Libro completado!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Terminaste \"$bookTitle\" y tu avance quedó guardado al 100%.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NovaLectoOutlinedButton(
                text = "Seguir aquí",
                onClick = onKeepReading,
                modifier = Modifier.weight(1f),
            )
            NovaLectoPrimaryButton(
                text = "Volver al libro",
                onClick = onBackToDetail,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ReaderBottomNavigationBar(
    canGoPrevious: Boolean,
    isLastChapter: Boolean,
    isCompleted: Boolean,
    progressPercent: Double,
    onPreviousClick: () -> Unit,
    onNextOrCompleteClick: () -> Unit,
) {
    Surface(
        color = Color(0xFFFFFCF6),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            HorizontalDivider(color = NovaLectoThemeTokens.colors.borderSoft.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NovaLectoOutlinedButton(
                    text = "Anterior",
                    onClick = onPreviousClick,
                    enabled = canGoPrevious,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = if (isCompleted) "100%" else "${progressPercent.roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                if (isLastChapter) {
                    NovaLectoSecondaryButton(
                        text = if (isCompleted) "Completado" else "Terminar",
                        onClick = onNextOrCompleteClick,
                        leadingIcon = NovaLectoIcons.Check,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    NovaLectoPrimaryButton(
                        text = "Siguiente",
                        onClick = onNextOrCompleteClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
