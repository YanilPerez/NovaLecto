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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.components.NovaLectoAvatarBadge
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoHeroBanner
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ChildHomeRoute(
    profileId: Long,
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
        onChangeProfileClick = onChangeProfileClick,
        onOpenAdminAccess = onOpenAdminAccess,
    )
}

@Composable
fun ChildHomeScreen(
    uiState: ChildHomeUiState,
    onChangeProfileClick: () -> Unit,
    onOpenAdminAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        StarrySparklesBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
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

                    NovaLectoTintedPanel(
                        containerColor = NovaLectoThemeTokens.colors.starGoldSoft,
                    ) {
                        Text(
                            text = "Tu perfil está listo",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "La biblioteca de historias, el lector interactivo y las misiones se habilitarán en las próximas fases.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
