package com.example.stridesync.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.stridesync.ui.screens.*
import com.example.stridesync.viewmodel.*

@Composable
fun AppNavGraph(
    navController: NavHostController,
    eventViewModel: EventViewModel,
    participantViewModel: ParticipantViewModel,
    raceKitViewModel: RaceKitViewModel,
    authViewModel: AuthViewModel
) {
    val authState by authViewModel.authState.collectAsState()
    // CR-003: Firebase UID of the logged-in user (was hardcoded to 0L)
    val currentUserId = authState.currentUser?.userId ?: ""

    NavHost(navController = navController, startDestination = NavRoutes.LOGIN) {

        composable(NavRoutes.LOGIN) {
            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    navController.navigate(NavRoutes.EVENT_DASHBOARD) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            }
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(NavRoutes.SIGN_UP) }
            )
        }

        composable(NavRoutes.SIGN_UP) {
            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    navController.navigate(NavRoutes.EVENT_DASHBOARD) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            }
            SignUpScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.EVENT_DASHBOARD) {
            EventDashboardScreen(
                eventViewModel    = eventViewModel,
                isAdmin           = authState.currentUser?.role?.name == "ADMIN",
                onEventClick      = { navController.navigate(NavRoutes.registration(it)) },
                onAdminClick      = { navController.navigate(NavRoutes.adminController(it)) },
                onKitTrackerClick = { navController.navigate(NavRoutes.kitTracker(it)) },
                onLogout          = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onUserManagement  = { navController.navigate(NavRoutes.USER_MANAGEMENT) },
                onMyRegistrations = { navController.navigate(NavRoutes.MY_REGISTRATIONS) },
                onMyKit           = { navController.navigate(NavRoutes.MY_KIT) }
            )
        }

        composable(
            NavRoutes.REGISTRATION,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStack ->
            val eventId = backStack.arguments?.getLong("eventId") ?: return@composable
            RegistrationScreen(
                eventId              = eventId,
                participantViewModel = participantViewModel,
                eventViewModel       = eventViewModel,
                currentUserId        = currentUserId,
                onBack               = { navController.popBackStack() }
            )
        }

        composable(
            NavRoutes.ADMIN_CONTROLLER,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStack ->
            val eventId = backStack.arguments?.getLong("eventId") ?: return@composable
            AdminControllerScreen(
                eventId              = eventId,
                participantViewModel = participantViewModel,
                eventViewModel       = eventViewModel,
                onBack               = { navController.popBackStack() }
            )
        }

        composable(
            NavRoutes.KIT_TRACKER,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStack ->
            val eventId = backStack.arguments?.getLong("eventId") ?: return@composable
            KitTrackerScreen(
                eventId              = eventId,
                raceKitViewModel     = raceKitViewModel,
                participantViewModel = participantViewModel,
                onBack               = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.USER_MANAGEMENT) {
            UserManagementScreen(
                authViewModel = authViewModel,
                onBack        = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.MY_REGISTRATIONS) {
            MyRegistrationsScreen(
                userId               = currentUserId,
                participantViewModel = participantViewModel,
                eventViewModel       = eventViewModel,
                onBack               = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.MY_KIT) {
            MyKitScreen(
                userId               = currentUserId,
                participantViewModel = participantViewModel,
                raceKitViewModel     = raceKitViewModel,
                eventViewModel       = eventViewModel,
                onBack               = { navController.popBackStack() }
            )
        }
    }
}