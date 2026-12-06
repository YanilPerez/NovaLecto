package com.novalecto.presentation.startup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.illustrations.MagicBookIllustration
import com.novalecto.presentation.designsystem.illustrations.StarrySparklesBackground
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StartupRoute(
    onNavigateToSetup: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    viewModel: StartupViewModel = koinViewModel(),
) {
    val target by viewModel.target.collectAsStateWithLifecycle()

    LaunchedEffect(target) {
        when (target) {
            StartupTarget.InitialSetup -> onNavigateToSetup()
            StartupTarget.ProfileSelector -> onNavigateToProfiles()
            StartupTarget.Loading -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        StarrySparklesBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MagicBookIllustration(size = 132.dp)
            Spacer(modifier = Modifier.height(12.dp))
            NovaLectoLoadingState(
                message = "Iniciando NovaLecto...",
                showSkeletonPreview = false,
            )
        }
    }
}
