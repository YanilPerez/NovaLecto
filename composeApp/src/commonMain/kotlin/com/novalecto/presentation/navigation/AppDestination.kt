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
    data object Library : AppDestination("library/{profileId}") {
        const val ARG_PROFILE_ID = "profileId"
        fun createRoute(profileId: Long): String = "library/$profileId"
    }
    data object BookDetail : AppDestination("book_detail/{profileId}/{bookId}") {
        const val ARG_PROFILE_ID = "profileId"
        const val ARG_BOOK_ID = "bookId"
        fun createRoute(profileId: Long, bookId: Long): String = "book_detail/$profileId/$bookId"
    }
    data object Reader : AppDestination("reader/{profileId}/{bookId}") {
        const val ARG_PROFILE_ID = "profileId"
        const val ARG_BOOK_ID = "bookId"
        fun createRoute(profileId: Long, bookId: Long): String = "reader/$profileId/$bookId"
    }
    data object AdminAuth : AppDestination("admin_auth")
    data object AdminDashboard : AppDestination("admin_dashboard")
    data object Welcome : AppDestination("welcome")
    data object DesignSystemDemo : AppDestination("design_system_demo")
}
