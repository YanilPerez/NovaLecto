package com.novalecto.app

import androidx.compose.runtime.Composable
import com.novalecto.presentation.navigation.NovaLectoNavHost
import com.novalecto.presentation.theme.NovaLectoTheme

@Composable
fun App() {
    NovaLectoTheme {
        NovaLectoNavHost()
    }
}
