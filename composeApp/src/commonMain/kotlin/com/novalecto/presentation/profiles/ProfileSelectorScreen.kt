package com.novalecto.presentation.profiles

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.domain.model.ChildProfileWithAvatar
import com.novalecto.presentation.components.NovaLectoAvatarBadge
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileSelectorRoute(
    onProfileEntered: (Long) -> Unit,
    onOpenAdminAccess: () -> Unit,
    viewModel: ProfileSelectorViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.selectedProfileId) {
        uiState.selectedProfileId?.let { profileId ->
            viewModel.consumeNavigation()
            onProfileEntered(profileId)
        }
    }

    ProfileSelectorScreen(
        uiState = uiState,
        onProfileClick = viewModel::onProfileSelected,
        onOpenAdminAccess = onOpenAdminAccess,
    )
}

@Composable
fun ProfileSelectorScreen(
    uiState: ProfileSelectorUiState,
    onProfileClick: (Long) -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "NovaLecto",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "¿Quién va a leer hoy?",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Toca tu perfil para entrar a tu espacio personal.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(6.dp))

                when {
                    uiState.isLoading -> NovaLectoLoadingState(message = "Cargando perfiles...")

                    uiState.profiles.isEmpty() -> NovaLectoEmptyState(
                        title = "Aún no hay perfiles infantiles",
                        description = "Un adulto puede crear el primer perfil desde el panel administrativo.",
                        actionLabel = "Acceso adulto",
                        onActionClick = onOpenAdminAccess,
                    )

                    else -> {
                        uiState.profiles.forEach { item ->
                            ProfileOptionCard(
                                item = item,
                                onClick = { onProfileClick(item.profile.id) },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NovaLectoOutlinedButton(
                text = "Acceso adulto (Administrador)",
                onClick = onOpenAdminAccess,
                leadingIcon = NovaLectoIcons.Lock,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProfileOptionCard(
    item: ChildProfileWithAvatar,
    onClick: () -> Unit,
) {
    val profile = item.profile
    NovaLectoElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NovaLectoAvatarBadge(
                assetKey = item.avatar?.assetKey,
                size = 64.dp,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.nickname,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${profile.age} años",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    if (profile.isActive) {
                        Surface(
                            shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "Último activo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = NovaLectoIcons.ChevronRight,
                contentDescription = "Entrar como ${profile.nickname}",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
