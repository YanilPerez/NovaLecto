package com.novalecto.presentation.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.domain.model.ChildProfileWithAvatar
import com.novalecto.presentation.components.NovaLectoAvatarBadge
import com.novalecto.presentation.components.ProfileEditorForm
import com.novalecto.presentation.designsystem.components.NovaLectoAccentTile
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoHeroBanner
import com.novalecto.presentation.designsystem.components.NovaLectoIconButton
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPinField
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.components.NovaLectoTopBar
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AdminDashboardRoute(
    onRequireAuthorization: () -> Unit,
    onExitToProfiles: () -> Unit,
    viewModel: AdminDashboardViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isAuthorized) {
        if (!uiState.isAuthorized) {
            onRequireAuthorization()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.lockAndExit()
        }
    }

    if (!uiState.isAuthorized) return

    AdminDashboardScreen(
        uiState = uiState,
        onBackAndLock = {
            viewModel.lockAndExit()
            onExitToProfiles()
        },
        onOpenCreateProfile = viewModel::openCreateProfileDialog,
        onOpenEditProfile = viewModel::openEditProfileDialog,
        onDismissProfileDialog = viewModel::dismissProfileDialog,
        onProfileNicknameChange = viewModel::onProfileNicknameChange,
        onProfileAgeChange = viewModel::onProfileAgeChange,
        onProfileAvatarSelected = viewModel::onProfileAvatarSelected,
        onSaveProfile = viewModel::saveProfileDialog,
        onOpenDeleteProfile = viewModel::openDeleteProfileDialog,
        onDismissDeleteProfile = viewModel::dismissDeleteProfileDialog,
        onDeletePinChange = viewModel::onDeleteConfirmationPinChange,
        onConfirmDeleteProfile = viewModel::confirmDeleteProfile,
        onOpenChangePin = viewModel::openChangePinDialog,
        onDismissChangePin = viewModel::dismissChangePinDialog,
        onCurrentPinChange = viewModel::onCurrentPinChange,
        onNewPinChange = viewModel::onNewPinChange,
        onConfirmNewPinChange = viewModel::onConfirmNewPinChange,
        onSubmitChangePin = viewModel::submitChangePin,
    )
}

@Composable
fun AdminDashboardScreen(
    uiState: AdminDashboardUiState,
    onBackAndLock: () -> Unit,
    onOpenCreateProfile: () -> Unit,
    onOpenEditProfile: (ChildProfileWithAvatar) -> Unit,
    onDismissProfileDialog: () -> Unit,
    onProfileNicknameChange: (String) -> Unit,
    onProfileAgeChange: (Int) -> Unit,
    onProfileAvatarSelected: (Long) -> Unit,
    onSaveProfile: () -> Unit,
    onOpenDeleteProfile: (ChildProfileWithAvatar) -> Unit,
    onDismissDeleteProfile: () -> Unit,
    onDeletePinChange: (String) -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    onOpenChangePin: () -> Unit,
    onDismissChangePin: () -> Unit,
    onCurrentPinChange: (String) -> Unit,
    onNewPinChange: (String) -> Unit,
    onConfirmNewPinChange: (String) -> Unit,
    onSubmitChangePin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NovaLectoTopBar(
                title = "Panel administrativo",
                subtitle = "Sesión autorizada en este dispositivo",
                onBackClick = onBackAndLock,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            NovaLectoHeroBanner(
                badgeText = "Administrador local",
                title = "Gestión de NovaLecto",
                subtitle = "Administra los perfiles infantiles y la seguridad de acceso sin conexión.",
            )

            uiState.statusMessage?.let { msg ->
                NovaLectoTintedPanel(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Perfiles infantiles (${uiState.profiles.size})",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Cada niño conserva su propio progreso y favoritos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            NovaLectoPrimaryButton(
                text = "Crear perfil infantil",
                onClick = onOpenCreateProfile,
                leadingIcon = NovaLectoIcons.Add,
                modifier = Modifier.fillMaxWidth(),
            )

            if (uiState.profiles.isEmpty()) {
                NovaLectoEmptyState(
                    title = "No hay perfiles creados",
                    description = "Crea un perfil infantil para que pueda usarse en este dispositivo.",
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.profiles.forEach { item ->
                        AdminProfileRow(
                            item = item,
                            onEdit = { onOpenEditProfile(item) },
                            onDelete = { onOpenDeleteProfile(item) },
                        )
                    }
                }
            }

            Text(
                text = "Seguridad del administrador",
                style = MaterialTheme.typography.titleLarge,
            )

            NovaLectoAccentTile(
                title = "Cambiar PIN administrativo",
                subtitle = "Requiere ingresar el PIN actual para autorizar el cambio",
                icon = NovaLectoIcons.Lock,
                accentColor = MaterialTheme.colorScheme.primary,
                accentContainerColor = MaterialTheme.colorScheme.primaryContainer,
                onClick = onOpenChangePin,
            )

            NovaLectoOutlinedButton(
                text = "Bloquear panel y volver a perfiles",
                onClick = onBackAndLock,
                leadingIcon = NovaLectoIcons.Lock,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    uiState.profileDialog?.let { dialog ->
        AlertDialog(
            onDismissRequest = onDismissProfileDialog,
            title = {
                Text(
                    text = if (dialog.editingProfileId == null) "Nuevo perfil infantil" else "Editar perfil",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ProfileEditorForm(
                        nickname = dialog.nickname,
                        onNicknameChange = onProfileNicknameChange,
                        age = dialog.age,
                        onAgeChange = onProfileAgeChange,
                        avatars = uiState.avatars,
                        selectedAvatarId = dialog.selectedAvatarId,
                        onAvatarSelected = onProfileAvatarSelected,
                        errorMessage = dialog.errorMessage,
                    )
                }
            },
            confirmButton = {
                NovaLectoPrimaryButton(
                    text = "Guardar",
                    onClick = onSaveProfile,
                    isLoading = dialog.isSaving,
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissProfileDialog, enabled = !dialog.isSaving) {
                    Text("Cancelar")
                }
            },
        )
    }

    uiState.deleteDialog?.let { dialog ->
        AlertDialog(
            onDismissRequest = onDismissDeleteProfile,
            title = {
                Text(
                    text = "Eliminar perfil",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Se eliminará el perfil de \"${dialog.nickname}\" y todos sus datos locales. Ingresa el PIN de administrador para autorizar.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    NovaLectoPinField(
                        value = dialog.confirmationPin,
                        onValueChange = onDeletePinChange,
                        label = "PIN de autorización",
                        errorMessage = dialog.errorMessage,
                        onDone = onConfirmDeleteProfile,
                    )
                }
            },
            confirmButton = {
                NovaLectoPrimaryButton(
                    text = "Autorizar y eliminar",
                    onClick = onConfirmDeleteProfile,
                    isLoading = dialog.isDeleting,
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteProfile, enabled = !dialog.isDeleting) {
                    Text("Cancelar")
                }
            },
        )
    }

    uiState.changePinDialog?.let { dialog ->
        AlertDialog(
            onDismissRequest = onDismissChangePin,
            title = {
                Text(
                    text = "Cambiar PIN administrativo",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NovaLectoPinField(
                        value = dialog.currentPin,
                        onValueChange = onCurrentPinChange,
                        label = "PIN actual",
                        imeAction = ImeAction.Next,
                    )
                    NovaLectoPinField(
                        value = dialog.newPin,
                        onValueChange = onNewPinChange,
                        label = "Nuevo PIN (4 a 6 dígitos)",
                        imeAction = ImeAction.Next,
                    )
                    NovaLectoPinField(
                        value = dialog.confirmNewPin,
                        onValueChange = onConfirmNewPinChange,
                        label = "Confirmar nuevo PIN",
                        errorMessage = dialog.errorMessage,
                        onDone = onSubmitChangePin,
                    )
                }
            },
            confirmButton = {
                NovaLectoPrimaryButton(
                    text = "Actualizar PIN",
                    onClick = onSubmitChangePin,
                    isLoading = dialog.isSaving,
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissChangePin, enabled = !dialog.isSaving) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun AdminProfileRow(
    item: ChildProfileWithAvatar,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val profile = item.profile
    NovaLectoElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NovaLectoAvatarBadge(assetKey = item.avatar?.assetKey, size = 54.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.nickname,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${profile.age} años • ${item.avatar?.displayName ?: "Sin avatar"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            NovaLectoIconButton(
                icon = NovaLectoIcons.Edit,
                contentDescription = "Editar ${profile.nickname}",
                onClick = onEdit,
            )
            Spacer(modifier = Modifier.width(NovaLectoThemeTokens.spacing.xs))
            NovaLectoIconButton(
                icon = NovaLectoIcons.Delete,
                contentDescription = "Eliminar ${profile.nickname}",
                onClick = onDelete,
            )
        }
    }
}
