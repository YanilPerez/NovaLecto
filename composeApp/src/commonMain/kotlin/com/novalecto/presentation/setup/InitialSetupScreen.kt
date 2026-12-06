package com.novalecto.presentation.setup

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.components.ProfileEditorForm
import com.novalecto.presentation.designsystem.components.NovaLectoHeroBanner
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPinField
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.MagicBookIllustration
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InitialSetupRoute(
    onSetupCompleted: (Long) -> Unit,
    viewModel: InitialSetupViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.completedProfileId) {
        uiState.completedProfileId?.let { profileId ->
            onSetupCompleted(profileId)
        }
    }

    InitialSetupScreen(
        uiState = uiState,
        onPinChange = viewModel::onPinChange,
        onConfirmPinChange = viewModel::onConfirmPinChange,
        onContinueFromPin = viewModel::onContinueFromPinStep,
        onBackToPin = viewModel::onBackToPinStep,
        onNicknameChange = viewModel::onNicknameChange,
        onAgeChange = viewModel::onAgeChange,
        onAvatarSelected = viewModel::onAvatarSelected,
        onSubmit = viewModel::submitSetup,
    )
}

@Composable
fun InitialSetupScreen(
    uiState: InitialSetupUiState,
    onPinChange: (String) -> Unit,
    onConfirmPinChange: (String) -> Unit,
    onContinueFromPin: () -> Unit,
    onBackToPin: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onAgeChange: (Int) -> Unit,
    onAvatarSelected: (Long) -> Unit,
    onSubmit: () -> Unit,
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            NovaLectoHeroBanner(
                badgeText = if (uiState.step == SetupStep.ADMIN_PIN) "Paso 1 de 2 • Adulto" else "Paso 2 de 2 • Lector",
                title = if (uiState.step == SetupStep.ADMIN_PIN) {
                    "Bienvenido a NovaLecto"
                } else {
                    "Primer perfil infantil"
                },
                subtitle = if (uiState.step == SetupStep.ADMIN_PIN) {
                    "Un padre, madre, tutor o docente configura un PIN local para cuidar el acceso administrativo."
                } else {
                    "Personaliza el primer perfil para comenzar la aventura de lectura."
                },
                trailingContent = { MagicBookIllustration(size = 84.dp) },
            )

            AnimatedContent(
                targetState = uiState.step,
                label = "setupStepTransition",
            ) { step ->
                when (step) {
                    SetupStep.ADMIN_PIN -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            NovaLectoTintedPanel {
                                Text(
                                    text = "Privacidad local y sin cuentas",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Todo se guarda de forma segura en este dispositivo. No necesitas correo electrónico ni número telefónico.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            NovaLectoPinField(
                                value = uiState.pin,
                                onValueChange = onPinChange,
                                label = "PIN de administrador",
                                supportingText = "Elige entre 4 y 6 números fáciles de recordar.",
                                imeAction = ImeAction.Next,
                            )

                            NovaLectoPinField(
                                value = uiState.confirmPin,
                                onValueChange = onConfirmPinChange,
                                label = "Confirmar PIN",
                                errorMessage = uiState.pinError,
                                imeAction = ImeAction.Done,
                                onDone = onContinueFromPin,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            NovaLectoPrimaryButton(
                                text = "Continuar",
                                onClick = onContinueFromPin,
                                leadingIcon = NovaLectoIcons.ChevronRight,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    SetupStep.FIRST_PROFILE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            ProfileEditorForm(
                                nickname = uiState.nickname,
                                onNicknameChange = onNicknameChange,
                                age = uiState.age,
                                onAgeChange = onAgeChange,
                                avatars = uiState.avatars,
                                selectedAvatarId = uiState.selectedAvatarId,
                                onAvatarSelected = onAvatarSelected,
                                errorMessage = uiState.profileError,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                NovaLectoOutlinedButton(
                                    text = "Atrás",
                                    onClick = onBackToPin,
                                    enabled = !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                                NovaLectoPrimaryButton(
                                    text = "Finalizar",
                                    onClick = onSubmit,
                                    leadingIcon = NovaLectoIcons.Check,
                                    isLoading = uiState.isSubmitting,
                                    modifier = Modifier.weight(1.5f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
