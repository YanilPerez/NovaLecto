package com.novalecto.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.novalecto.presentation.admin.AdminAuthRoute
import com.novalecto.presentation.admin.AdminDashboardRoute
import com.novalecto.presentation.child.ChildHomeRoute
import com.novalecto.presentation.designsystem.demo.DesignSystemDemoScreen
import com.novalecto.presentation.library.BookDetailRoute
import com.novalecto.presentation.library.LibraryRoute
import com.novalecto.presentation.profiles.ProfileSelectorRoute
import com.novalecto.presentation.reader.ReaderRoute
import com.novalecto.presentation.setup.InitialSetupRoute
import com.novalecto.presentation.startup.StartupRoute
import com.novalecto.presentation.welcome.WelcomeRoute

@Composable
fun NovaLectoNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Startup.route,
        modifier = modifier,
    ) {
        composable(route = AppDestination.Startup.route) {
            StartupRoute(
                onNavigateToSetup = {
                    navController.navigate(AppDestination.InitialSetup.route) {
                        popUpTo(AppDestination.Startup.route) { inclusive = true }
                    }
                },
                onNavigateToProfiles = {
                    navController.navigate(AppDestination.ProfileSelector.route) {
                        popUpTo(AppDestination.Startup.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = AppDestination.InitialSetup.route) {
            InitialSetupRoute(
                onSetupCompleted = { profileId ->
                    navController.navigate(AppDestination.ProfileSelector.route) {
                        popUpTo(AppDestination.InitialSetup.route) { inclusive = true }
                    }
                    navController.navigate(AppDestination.ChildHome.createRoute(profileId))
                },
            )
        }

        composable(route = AppDestination.ProfileSelector.route) {
            ProfileSelectorRoute(
                onProfileEntered = { profileId ->
                    navController.navigate(AppDestination.ChildHome.createRoute(profileId))
                },
                onOpenAdminAccess = {
                    navController.navigate(AppDestination.AdminAuth.route)
                },
            )
        }

        composable(
            route = AppDestination.ChildHome.route,
            arguments = listOf(
                navArgument(AppDestination.ChildHome.ARG_PROFILE_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong(AppDestination.ChildHome.ARG_PROFILE_ID) ?: -1L
            ChildHomeRoute(
                profileId = profileId,
                onOpenLibraryClick = {
                    navController.navigate(AppDestination.Library.createRoute(profileId)) {
                        launchSingleTop = true
                    }
                },
                onOpenBookDetail = { bookId ->
                    navController.navigate(AppDestination.BookDetail.createRoute(profileId, bookId))
                },
                onOpenReader = { bookId ->
                    navController.navigate(AppDestination.Reader.createRoute(profileId, bookId))
                },
                onChangeProfileClick = {
                    navController.navigate(AppDestination.ProfileSelector.route) {
                        popUpTo(AppDestination.ProfileSelector.route) { inclusive = true }
                    }
                },
                onOpenAdminAccess = {
                    navController.navigate(AppDestination.AdminAuth.route)
                },
            )
        }

        composable(
            route = AppDestination.Library.route,
            arguments = listOf(
                navArgument(AppDestination.Library.ARG_PROFILE_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong(AppDestination.Library.ARG_PROFILE_ID) ?: -1L
            LibraryRoute(
                profileId = profileId,
                onNavigateHome = {
                    navController.popBackStack(
                        route = AppDestination.ChildHome.createRoute(profileId),
                        inclusive = false,
                    )
                },
                onOpenBookDetail = { bookId ->
                    navController.navigate(AppDestination.BookDetail.createRoute(profileId, bookId))
                },
                onOpenReader = { bookId ->
                    navController.navigate(AppDestination.Reader.createRoute(profileId, bookId))
                },
                onChangeProfileClick = {
                    navController.navigate(AppDestination.ProfileSelector.route) {
                        popUpTo(AppDestination.ProfileSelector.route) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = AppDestination.BookDetail.route,
            arguments = listOf(
                navArgument(AppDestination.BookDetail.ARG_PROFILE_ID) { type = NavType.LongType },
                navArgument(AppDestination.BookDetail.ARG_BOOK_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong(AppDestination.BookDetail.ARG_PROFILE_ID) ?: -1L
            val bookId = backStackEntry.arguments?.getLong(AppDestination.BookDetail.ARG_BOOK_ID) ?: -1L
            BookDetailRoute(
                profileId = profileId,
                bookId = bookId,
                onBackClick = { navController.popBackStack() },
                onOpenReader = {
                    navController.navigate(AppDestination.Reader.createRoute(profileId, bookId))
                },
            )
        }

        composable(
            route = AppDestination.Reader.route,
            arguments = listOf(
                navArgument(AppDestination.Reader.ARG_PROFILE_ID) { type = NavType.LongType },
                navArgument(AppDestination.Reader.ARG_BOOK_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong(AppDestination.Reader.ARG_PROFILE_ID) ?: -1L
            val bookId = backStackEntry.arguments?.getLong(AppDestination.Reader.ARG_BOOK_ID) ?: -1L
            ReaderRoute(
                profileId = profileId,
                bookId = bookId,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(route = AppDestination.AdminAuth.route) {
            AdminAuthRoute(
                onAuthorized = {
                    navController.navigate(AppDestination.AdminDashboard.route) {
                        popUpTo(AppDestination.AdminAuth.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(route = AppDestination.AdminDashboard.route) {
            AdminDashboardRoute(
                onRequireAuthorization = {
                    navController.navigate(AppDestination.AdminAuth.route) {
                        popUpTo(AppDestination.AdminDashboard.route) { inclusive = true }
                    }
                },
                onExitToProfiles = {
                    navController.navigate(AppDestination.ProfileSelector.route) {
                        popUpTo(AppDestination.ProfileSelector.route) { inclusive = true }
                    }
                },
            )
        }

        composable(route = AppDestination.Welcome.route) {
            WelcomeRoute(
                onOpenDesignSystemDemo = {
                    navController.navigate(AppDestination.DesignSystemDemo.route)
                },
            )
        }

        composable(route = AppDestination.DesignSystemDemo.route) {
            DesignSystemDemoScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
