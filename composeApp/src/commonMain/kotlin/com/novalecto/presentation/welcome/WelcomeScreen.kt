package com.novalecto.presentation.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.MagicBookIllustration
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import com.novalecto.presentation.theme.NovaLectoThemeTokens
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WelcomeRoute(
    onOpenDesignSystemDemo: () -> Unit,
    viewModel: WelcomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WelcomeScreen(
        uiState = uiState,
        onOpenDesignSystemDemo = onOpenDesignSystemDemo,
    )
}

@Composable
fun WelcomeScreen(
    uiState: WelcomeUiState,
    onOpenDesignSystemDemo: () -> Unit = {},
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
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MagicBookIllustration(size = 148.dp)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = uiState.appName,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = uiState.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (uiState.isReady && uiState.platformName.isNotBlank()) {
                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(NovaLectoThemeTokens.radius.pill),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "Base lista • ${uiState.platformName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            NovaLectoTintedPanel(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
            ) {
                Text(
                    text = "Identidad visual preparada",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Explora colores, tipografías, ilustraciones, botones, navegación y estados en la pantalla de demostración.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                NovaLectoPrimaryButton(
                    text = "Explorar sistema visual",
                    onClick = onOpenDesignSystemDemo,
                    leadingIcon = NovaLectoIcons.Palette,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
