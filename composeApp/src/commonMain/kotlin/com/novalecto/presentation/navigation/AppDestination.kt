package com.novalecto.presentation.navigation

/**
 * Rutas de navegación de NovaLecto.
 */
sealed class AppDestination(val route: String) {
    data object Startup : AppDestination("startup")
    data object InitialSetup : AppDestination("initial_setup")
    data object ProfileSelector : AppDestination("profile_selector")
    data object ChildHome : AppDestination("child_home/{profileId}") {
        const val ARG_PROFILE_ID = "profileId"
        fun createRoute(profileId: Long): String = "child_home/$profileId"
    }
    data object AdminAuth : AppDestination("admin_auth")
    data object AdminDashboard : AppDestination("admin_dashboard")
    data object Welcome : AppDestination("welcome")
    data object DesignSystemDemo : AppDestination("design_system_demo")
}
