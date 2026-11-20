package com.example.projectakhir.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectakhir.ui.auth.LoginScreen
import com.example.projectakhir.ui.auth.OtpScreen
import com.example.projectakhir.ui.auth.RegisterScreen
import com.example.projectakhir.ui.main.MainScreen
import com.example.projectakhir.ui.notification.NotificationScreen
import com.example.projectakhir.ui.settings.SettingsScreen

@Composable
private fun AuthContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        content()
    }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {

        composable("login") {
            AuthContainer {
                LoginScreen(
                    onLoginSuccess = {
                        nav.navigate("main") { popUpTo("login") { inclusive = true } }
                    },
                    onGoRegister = { nav.navigate("register") }
                )
            }
        }

        composable("register") {
            AuthContainer {
                RegisterScreen(
                    onRegistered = { email -> nav.navigate("otp/$email") },
                    onBack = { nav.popBackStack() }
                )
            }
        }

        composable(
            route = "otp/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { entry ->
            AuthContainer {
                OtpScreen(
                    email = entry.arguments?.getString("email") ?: "",
                    onVerified = {
                        nav.navigate("login") { popUpTo("login") { inclusive = true } }
                    }
                )
            }
        }

        composable("main") {
            MainScreen(
                onOpenNotifications = { nav.navigate("notifications") },
                onOpenSettings = { nav.navigate("settings") }
            )
        }

        composable("notifications") {
            NotificationScreen(onBack = { nav.popBackStack() })
        }

        composable("settings") {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onLogout = {
                    nav.navigate("login") { popUpTo("main") { inclusive = true } }
                }
            )
        }
    }
}