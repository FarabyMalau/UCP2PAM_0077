package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.ui.screen.FormHewanScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.TernakViewModelFactory

@Composable
fun TernakNavGraph(
    sessionManager: SessionManager,
    viewModelFactory: TernakViewModelFactory
) {
    val navController = rememberNavController()
    val startDestination = if (sessionManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            val hewanViewModel: HewanViewModel = viewModel(factory = viewModelFactory)
            HomeScreen(
                viewModel = hewanViewModel,
                username = sessionManager.getUsername(),
                onNavigateToAdd = {
                    navController.navigate(Screen.AddHewan.route)
                },
                onNavigateToEdit = { hewanId ->
                    navController.navigate(Screen.EditHewan.createRoute(hewanId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddHewan.route) {
            val parentEntry = navController.getBackStackEntry(Screen.Home.route)
            val hewanViewModel: HewanViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = viewModelFactory
            )
            FormHewanScreen(
                viewModel = hewanViewModel,
                hewanId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId")
            val parentEntry = navController.getBackStackEntry(Screen.Home.route)
            val hewanViewModel: HewanViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = viewModelFactory
            )
            FormHewanScreen(
                viewModel = hewanViewModel,
                hewanId = hewanId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}