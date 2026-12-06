package com.novalecto.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.designsystem.components.NovaLectoPinField
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.components.NovaLectoTopBar
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AdminAuthRoute(
    onAuthorized: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AdminAuthViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isAuthorized) {
        if (uiState.isAuthorized) {
            viewModel.consumeAuthorization()
            onAuthorized()
        }
    }

    AdminAuthScreen(
        uiState = uiState,
        onPinChange = viewModel::onPinChange,
        onSubmit = viewModel::submitPin,
        onBackClick = onBackClick,
    )
}

@Composable
fun AdminAuthScreen(
    uiState: AdminAuthUiState,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NovaLectoTopBar(
                title = "Acceso administrativo",
                subtitle = "Área exclusiva para adultos",
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            NovaLectoTintedPanel {
                Text(
                    text = "Ingresa tu PIN de administrador",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Esta sección protege la creación, edición y eliminación de perfiles infantiles, así como la seguridad de la aplicación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            NovaLectoPinField(
                value = uiState.pin,
                onValueChange = onPinChange,
                label = "PIN de administrador",
                errorMessage = uiState.errorMessage,
                imeAction = ImeAction.Done,
                onDone = onSubmit,
            )

            NovaLectoPrimaryButton(
                text = "Entrar al panel",
                onClick = onSubmit,
                leadingIcon = NovaLectoIcons.Lock,
                isLoading = uiState.isVerifying,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
