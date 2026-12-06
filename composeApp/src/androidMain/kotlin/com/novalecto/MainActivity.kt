package com.novalecto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.novalecto.app.App
import com.novalecto.presentation.theme.NovaLectoTheme
import com.novalecto.presentation.welcome.WelcomeScreen
import com.novalecto.presentation.welcome.WelcomeUiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    NovaLectoTheme {
        WelcomeScreen(
            uiState = WelcomeUiState(
                appName = "NovaLecto",
                subtitle = "Tu biblioteca educativa local para aprender y disfrutar leyendo",
                platformName = "Android",
                isReady = true,
            ),
        )
    }
}
