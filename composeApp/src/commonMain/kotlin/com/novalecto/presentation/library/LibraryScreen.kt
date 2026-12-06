package com.novalecto.presentation.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.LibraryBookItem
import com.novalecto.domain.model.LibrarySection
import com.novalecto.presentation.designsystem.components.NovaLectoBottomBar
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoFilterChip
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoNavItem
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSearchField
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.components.NovaLectoTopBar
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.reader.SavedWordsDialog
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LibraryRoute(
    profileId: Long,
    onNavigateHome: () -> Unit,
    onOpenBookDetail: (Long) -> Unit,
    onOpenReader: (Long) -> Unit,
    onChangeProfileClick: () -> Unit,
    viewModel: LibraryViewModel = koinViewModel(
        key = "library_$profileId",
        parameters = { parametersOf(profileId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LibraryScreen(
        uiState = uiState,
        onNavigateHome = onNavigateHome,
        onOpenBookDetail = onOpenBookDetail,
        onChangeProfileClick = onChangeProfileClick,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSectionSelected = viewModel::onSectionSelected,
        onAgeGroupSelected = viewModel::onAgeGroupSelected,
        onGenreSelected = viewModel::onGenreSelected,
        onDifficultySelected = viewModel::onDifficultySelected,
        onClearFilters = viewModel::clearFilters,
        onToggleFavorite = viewModel::toggleFavorite,
        onContinueReading = onOpenReader,
        onOpenSavedWords = viewModel::openSavedWordsDialog,
        onCloseSavedWords = viewModel::closeSavedWordsDialog,
        onRemoveSavedWord = viewModel::removeSavedWord,
        onConsumeStatusMessage = viewModel::consumeStatusMessage,
    )
}

@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    onNavigateHome: () -> Unit,
    onOpenBookDetail: (Long) -> Unit,
    onChangeProfileClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSectionSelected: (LibrarySection) -> Unit,
    onAgeGroupSelected: (BookAgeGroup?) -> Unit,
    onGenreSelected: (BookGenre?) -> Unit,
    onDifficultySelected: (BookDifficulty?) -> Unit,
    onClearFilters: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onContinueReading: (Long) -> Unit,
    onOpenSavedWords: () -> Unit,
    onCloseSavedWords: () -> Unit,
    onRemoveSavedWord: (String) -> Unit,
    onConsumeStatusMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showFiltersPanel by remember { mutableStateOf(true) }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onConsumeStatusMessage()
        }
    }

    if (uiState.showSavedWordsDialog) {
        SavedWordsDialog(
            savedWords = uiState.savedWords,
            onRemoveWord = onRemoveSavedWord,
            onDismiss = onCloseSavedWords,
        )
    }

    val navItems = remember {
        listOf(
            NovaLectoNavItem("home", "Inicio", NovaLectoIcons.Home),
            NovaLectoNavItem("library", "Biblioteca", NovaLectoIcons.Library),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            NovaLectoTopBar(
                title = "Biblioteca",
                subtitle = if (uiState.profileName.isNotBlank()) {
                    "Explorando como ${uiState.profileName} • ${uiState.profileAge} años"
                } else {
                    "Historias publicadas de NovaLecto"
                },
                onBackClick = onNavigateHome,
                actions = {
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
                            if (uiState.savedWords.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = uiState.savedWords.size.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    NovaLectoFilterChip(
                        label = if (showFiltersPanel) "Ocultar" else "Filtros",
                        selected = showFiltersPanel || uiState.filter.hasActiveCatalogFilters,
                        onClick = { showFiltersPanel = !showFiltersPanel },
                        leadingIcon = NovaLectoIcons.Filter,
                    )
                },
            )
        },
        bottomBar = {
            NovaLectoBottomBar(
                items = navItems,
                selectedItemId = "library",
                onItemSelected = { item ->
                    if (item.id == "home") onNavigateHome()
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
                        NovaLectoLoadingState(message = "Abriendo tu biblioteca...")
                    }
                }

                !uiState.profileAvailable -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        NovaLectoEmptyState(
                            title = "Perfil no disponible",
                            description = "Elige un perfil infantil para explorar tus libros y favoritos.",
                            actionLabel = "Elegir perfil",
                            onActionClick = onChangeProfileClick,
                        )
                    }
                }

                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val maxWidth = maxWidth
                        val columnCount = when {
                            maxWidth >= 960.dp -> 3
                            maxWidth >= 600.dp -> 2
                            else -> 1
                        }
                        val horizontalPadding = if (maxWidth >= 840.dp) 28.dp else 18.dp
                        val rows = remember(uiState.books, columnCount) {
                            uiState.books.chunked(columnCount)
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = 16.dp,
                                bottom = 28.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            item(key = "search_field") {
                                NovaLectoSearchField(
                                    query = uiState.filter.query,
                                    onQueryChange = onSearchQueryChange,
                                    placeholder = "Buscar libros por título...",
                                )
                            }

                            item(key = "section_tabs") {
                                SectionChipsRow(
                                    selectedSection = uiState.filter.section,
                                    totalCount = uiState.totalPublishedCount,
                                    favoritesCount = uiState.favoriteBooks.size,
                                    recentCount = uiState.recentBooks.size,
                                    onSectionSelected = onSectionSelected,
                                )
                            }

                            if (showFiltersPanel) {
                                item(key = "filters_panel") {
                                    LibraryFiltersPanel(
                                        selectedAgeGroup = uiState.filter.ageGroup,
                                        selectedGenre = uiState.filter.genre,
                                        selectedDifficulty = uiState.filter.difficulty,
                                        hasAnyFilter = uiState.filter.hasAnyFilter,
                                        onAgeGroupSelected = onAgeGroupSelected,
                                        onGenreSelected = onGenreSelected,
                                        onDifficultySelected = onDifficultySelected,
                                        onClearFilters = onClearFilters,
                                    )
                                }
                            }

                            if (uiState.filter.section == LibrarySection.ALL &&
                                !uiState.filter.hasActiveCatalogFilters &&
                                uiState.recentBooks.isNotEmpty()
                            ) {
                                item(key = "continue_reading_section") {
                                    RecentReadingShelf(
                                        recentBooks = uiState.recentBooks,
                                        onBookClick = onOpenBookDetail,
                                        onContinueClick = onContinueReading,
                                    )
                                }
                            }

                            item(key = "results_header") {
                                ResultsHeaderRow(
                                    section = uiState.filter.section,
                                    visibleCount = uiState.books.size,
                                    hasFilters = uiState.filter.hasAnyFilter,
                                    onClearFilters = onClearFilters,
                                )
                            }

                            if (uiState.books.isEmpty()) {
                                item(key = "empty_books") {
                                    LibrarySectionEmptyState(
                                        section = uiState.filter.section,
                                        hasActiveFilters = uiState.filter.hasActiveCatalogFilters,
                                        onClearFilters = onClearFilters,
                                        onBrowseAll = { onSectionSelected(LibrarySection.ALL) },
                                    )
                                }
                            } else {
                                items(
                                    items = rows,
                                    key = { row -> row.joinToString("-") { it.book.id.toString() } },
                                ) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        rowItems.forEach { item ->
                                            LibraryBookCard(
                                                item = item,
                                                compactHorizontal = columnCount == 1,
                                                onCardClick = { onOpenBookDetail(item.book.id) },
                                                onToggleFavorite = { onToggleFavorite(item.book.id) },
                                                onContinueClick = { onContinueReading(item.book.id) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(columnCount - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionChipsRow(
    selectedSection: LibrarySection,
    totalCount: Int,
    favoritesCount: Int,
    recentCount: Int,
    onSectionSelected: (LibrarySection) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NovaLectoFilterChip(
            label = "Todos ($totalCount)",
            selected = selectedSection == LibrarySection.ALL,
            onClick = { onSectionSelected(LibrarySection.ALL) },
            leadingIcon = NovaLectoIcons.Library,
        )
        NovaLectoFilterChip(
            label = "Favoritos ($favoritesCount)",
            selected = selectedSection == LibrarySection.FAVORITES,
            onClick = { onSectionSelected(LibrarySection.FAVORITES) },
            leadingIcon = NovaLectoIcons.Favorite,
        )
        NovaLectoFilterChip(
            label = "Recientes ($recentCount)",
            selected = selectedSection == LibrarySection.RECENT,
            onClick = { onSectionSelected(LibrarySection.RECENT) },
            leadingIcon = NovaLectoIcons.Bookmark,
        )
    }
}

@Composable
private fun LibraryFiltersPanel(
    selectedAgeGroup: BookAgeGroup?,
    selectedGenre: BookGenre?,
    selectedDifficulty: BookDifficulty?,
    hasAnyFilter: Boolean,
    onAgeGroupSelected: (BookAgeGroup?) -> Unit,
    onGenreSelected: (BookGenre?) -> Unit,
    onDifficultySelected: (BookDifficulty?) -> Unit,
    onClearFilters: () -> Unit,
) {
    NovaLectoTintedPanel(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Explora por edad, género y dificultad",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            AnimatedVisibility(visible = hasAnyFilter) {
                TextButton(onClick = onClearFilters) {
                    Text("Limpiar")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FilterChipGroupRow(
            label = "Edad",
            allSelected = selectedAgeGroup == null,
            onAllClick = { onAgeGroupSelected(null) },
        ) {
            BookAgeGroup.entries.forEach { ageGroup ->
                NovaLectoFilterChip(
                    label = ageGroup.displayLabel(),
                    selected = selectedAgeGroup == ageGroup,
                    onClick = { onAgeGroupSelected(ageGroup) },
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FilterChipGroupRow(
            label = "Género",
            allSelected = selectedGenre == null,
            onAllClick = { onGenreSelected(null) },
        ) {
            BookGenre.entries.forEach { genre ->
                NovaLectoFilterChip(
                    label = genre.displayLabel(),
                    selected = selectedGenre == genre,
                    onClick = { onGenreSelected(genre) },
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FilterChipGroupRow(
            label = "Dificultad",
            allSelected = selectedDifficulty == null,
            onAllClick = { onDifficultySelected(null) },
        ) {
            BookDifficulty.entries.forEach { difficulty ->
                NovaLectoFilterChip(
                    label = difficulty.displayLabel(),
                    selected = selectedDifficulty == difficulty,
                    onClick = { onDifficultySelected(difficulty) },
                )
            }
        }
    }
}

@Composable
private fun FilterChipGroupRow(
    label: String,
    allSelected: Boolean,
    onAllClick: () -> Unit,
    chips: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NovaLectoFilterChip(
                label = "Todos",
                selected = allSelected,
                onClick = onAllClick,
            )
            chips()
        }
    }
}

@Composable
private fun RecentReadingShelf(
    recentBooks: List<LibraryBookItem>,
    onBookClick: (Long) -> Unit,
    onContinueClick: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Recientemente leídos",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Retoma tu historia donde la dejaste",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = recentBooks,
                key = { "recent_${it.book.id}" },
            ) { item ->
                RecentReadingCard(
                    item = item,
                    onCardClick = { onBookClick(item.book.id) },
                    onContinueClick = { onContinueClick(item.book.id) },
                )
            }
        }
    }
}

@Composable
private fun RecentReadingCard(
    item: LibraryBookItem,
    onCardClick: () -> Unit,
    onContinueClick: () -> Unit,
) {
    val book = item.book
    NovaLectoElevatedCard(
        onClick = onCardClick,
        modifier = Modifier.width(292.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCoverIllustration(
                coverPath = book.coverPath,
                genre = book.genre,
                title = book.title,
                showTitleOverlay = false,
                modifier = Modifier.width(74.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                item.readingProgress?.let { progress ->
                    Spacer(modifier = Modifier.height(8.dp))
                    BookReadingProgressBlock(progress = progress)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        NovaLectoSecondaryButton(
            text = if (item.readingProgress?.isCompleted == true) "Volver a leer" else "Continuar lectura",
            onClick = onContinueClick,
            leadingIcon = NovaLectoIcons.Play,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ResultsHeaderRow(
    section: LibrarySection,
    visibleCount: Int,
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
) {
    val sectionTitle = when (section) {
        LibrarySection.ALL -> "Catálogo disponible"
        LibrarySection.FAVORITES -> "Tus libros favoritos"
        LibrarySection.RECENT -> "Tus lecturas recientes"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = if (visibleCount == 1) "1 libro encontrado" else "$visibleCount libros encontrados",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (hasFilters) {
            TextButton(onClick = onClearFilters) {
                Text("Ver todos")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryBookCard(
    item: LibraryBookItem,
    compactHorizontal: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val book = item.book
    val genreStyle = book.genre.visualStyle()
    val progress = item.readingProgress

    NovaLectoElevatedCard(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (compactHorizontal) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BookCoverIllustration(
                    coverPath = book.coverPath,
                    genre = book.genre,
                    title = book.title,
                    showTitleOverlay = false,
                    modifier = Modifier.width(96.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = book.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        FavoriteToggleIconButton(
                            isFavorite = item.isFavorite,
                            onClick = onToggleFavorite,
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                BookCoverIllustration(
                    coverPath = book.coverPath,
                    genre = book.genre,
                    title = book.title,
                    showTitleOverlay = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                )
                FavoriteToggleIconButton(
                    isFavorite = item.isFavorite,
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = book.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
        }

        if (progress != null) {
            Spacer(modifier = Modifier.height(12.dp))
            BookReadingProgressBlock(progress = progress)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (progress != null) {
                NovaLectoPrimaryButton(
                    text = if (progress.isCompleted) "Volver a leer" else "Continuar lectura",
                    onClick = onContinueClick,
                    leadingIcon = NovaLectoIcons.Play,
                    modifier = Modifier.weight(1f),
                )
            } else {
                NovaLectoSecondaryButton(
                    text = "Ver detalles",
                    onClick = onCardClick,
                    leadingIcon = NovaLectoIcons.Book,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LibrarySectionEmptyState(
    section: LibrarySection,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    onBrowseAll: () -> Unit,
) {
    when {
        hasActiveFilters -> NovaLectoEmptyState(
            title = "No encontramos libros con esos filtros",
            description = "Prueba buscando otro título o limpia los filtros de edad, género y dificultad.",
            actionLabel = "Limpiar filtros",
            onActionClick = onClearFilters,
        )

        section == LibrarySection.FAVORITES -> NovaLectoEmptyState(
            title = "Todavía no tienes favoritos",
            description = "Toca el corazón en cualquier libro de la biblioteca para guardarlo en tu lista personal.",
            actionLabel = "Explorar catálogo",
            onActionClick = onBrowseAll,
        )

        section == LibrarySection.RECENT -> NovaLectoEmptyState(
            title = "Aún no has comenzado una lectura",
            description = "Abre cualquier libro y toca \"Comenzar lectura\" para verlo aquí y continuar luego.",
            actionLabel = "Explorar catálogo",
            onActionClick = onBrowseAll,
        )

        else -> NovaLectoEmptyState(
            title = "No hay libros publicados",
            description = "Cuando se publiquen historias revisadas aparecerán aquí.",
        )
    }
}
