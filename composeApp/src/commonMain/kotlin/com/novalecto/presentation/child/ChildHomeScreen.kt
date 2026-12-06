package com.novalecto.presentation.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.components.NovaLectoAvatarBadge
import com.novalecto.presentation.designsystem.components.NovaLectoAccentTile
import com.novalecto.presentation.designsystem.components.NovaLectoBottomBar
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoHeroBanner
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoNavItem
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.library.BookCoverIllustration
import com.novalecto.presentation.library.BookReadingProgressBlock
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ChildHomeRoute(
    profileId: Long,
    onOpenLibraryClick: () -> Unit,
    onOpenBookDetail: (Long) -> Unit,
    onOpenReader: (Long) -> Unit,
    onChangeProfileClick: () -> Unit,
    onOpenAdminAccess: () -> Unit,
    viewModel: ChildHomeViewModel = koinViewModel(
        key = "child_home_$profileId",
        parameters = { parametersOf(profileId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ChildHomeScreen(
        uiState = uiState,
        onOpenLibraryClick = onOpenLibraryClick,
        onOpenBookDetail = onOpenBookDetail,
        onOpenReader = onOpenReader,
        onChangeProfileClick = onChangeProfileClick,
        onOpenAdminAccess = onOpenAdminAccess,
    )
}

@Composable
fun ChildHomeScreen(
    uiState: ChildHomeUiState,
    onOpenLibraryClick: () -> Unit,
    onOpenBookDetail: (Long) -> Unit,
    onOpenReader: (Long) -> Unit,
    onChangeProfileClick: () -> Unit,
    onOpenAdminAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navItems = remember {
        listOf(
            NovaLectoNavItem("home", "Inicio", NovaLectoIcons.Home),
            NovaLectoNavItem("library", "Biblioteca", NovaLectoIcons.Library),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (uiState.summary != null) {
                NovaLectoBottomBar(
                    items = navItems,
                    selectedItemId = "home",
                    onItemSelected = { item ->
                        if (item.id == "library") onOpenLibraryClick()
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            StarrySparklesBackground(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                when {
                    uiState.isLoading -> NovaLectoLoadingState(message = "Abriendo tu espacio...")

                    uiState.summary == null -> NovaLectoEmptyState(
                        title = "Perfil no disponible",
                        description = "Selecciona otro perfil para continuar en NovaLecto.",
                        actionLabel = "Ir a perfiles",
                        onActionClick = onChangeProfileClick,
                    )

                    else -> {
                        val summary = uiState.summary
                        val profile = summary.profile

                        NovaLectoHeroBanner(
                            badgeText = "${profile.age} años • Espacio personal",
                            title = "¡Hola, ${profile.nickname}!",
                            subtitle = "Tus avances, favoritos y lectura se guardan por separado solo para tu perfil.",
                            trailingContent = {
                                NovaLectoAvatarBadge(
                                    assetKey = summary.avatar?.assetKey,
                                    size = 76.dp,
                                )
                            },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ProfileStatTile(
                                label = "Experiencia",
                                value = "${profile.totalXp} XP",
                                modifier = Modifier.weight(1f),
                            )
                            ProfileStatTile(
                                label = "Lecturas",
                                value = "${summary.startedBooksCount}",
                                modifier = Modifier.weight(1f),
                            )
                            ProfileStatTile(
                                label = "Favoritos",
                                value = "${summary.favoriteBooksCount}",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        NovaLectoAccentTile(
                            title = "Explorar Biblioteca",
                            subtitle = "${uiState.publishedBooksCount} libros disponibles por edad, género y dificultad",
                            icon = NovaLectoIcons.Library,
                            accentColor = MaterialTheme.colorScheme.primary,
                            accentContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            onClick = onOpenLibraryClick,
                        )

                        uiState.recentBook?.let { recent ->
                            NovaLectoElevatedCard(
                                onClick = { onOpenBookDetail(recent.book.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Continuar tu última lectura",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    BookCoverIllustration(
                                        coverPath = recent.book.coverPath,
                                        genre = recent.book.genre,
                                        title = recent.book.title,
                                        showTitleOverlay = false,
                                        modifier = Modifier.width(68.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = recent.book.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = recent.book.author,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        recent.readingProgress?.let { progress ->
                                            Spacer(modifier = Modifier.height(8.dp))
                                            BookReadingProgressBlock(progress = progress)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                NovaLectoPrimaryButton(
                                    text = "Continuar leyendo",
                                    onClick = { onOpenReader(recent.book.id) },
                                    leadingIcon = NovaLectoIcons.Play,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        NovaLectoSecondaryButton(
                            text = "Cambiar de perfil",
                            onClick = onChangeProfileClick,
                            leadingIcon = NovaLectoIcons.Profile,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        NovaLectoOutlinedButton(
                            text = "Acceso adulto (Administrador)",
                            onClick = onOpenAdminAccess,
                            leadingIcon = NovaLectoIcons.Lock,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    NovaLectoTintedPanel(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
