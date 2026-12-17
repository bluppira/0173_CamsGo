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
import com.example.projectakhir.ui.home.CreatePostScreen
import com.example.projectakhir.ui.home.PostDetailScreen
import com.example.projectakhir.ui.main.MainScreen
import com.example.projectakhir.ui.notification.NotificationScreen
import com.example.projectakhir.ui.settings.SettingsScreen

// Pembungkus layar auth: memberi jarak aman dari status bar dan keyboard
@Composable
private fun AuthContainer(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding()) { content() }
}

@Composable
fun AppNavigation() {
    // Pengendali perpindahan antar layar
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {

        // ----- LOGIN / AKTIVASI AKUN -----
        composable("login") {
            AuthContainer {
                LoginScreen(
                    onLoginSuccess = {
                        // Ke layar utama; login dihapus dari riwayat
                        nav.navigate("main") { popUpTo("login") { inclusive = true } }
                    }
                )
            }
        }

        // ----- MAIN: Beranda, Message, Profil -----
        composable("main") {
            MainScreen(
                onOpenNotifications = { nav.navigate("notifications") },
                onOpenSettings = { nav.navigate("settings") },
                onPostClick = { id -> nav.navigate("post/$id") },
                onCreateClick = { nav.navigate("create_post") }
            )
        }

        // ----- NOTIFIKASI -----
        composable("notifications") {
            NotificationScreen(onBack = { nav.popBackStack() })
        }

        // ----- PENGATURAN -----
        composable("settings") {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onLogout = {
                    nav.navigate("login") { popUpTo("main") { inclusive = true } }
                }
            )
        }

        // ----- BUAT POST -----
        composable("create_post") {
            CreatePostScreen(
                onBack = { nav.popBackStack() },
                onPost = { nav.popBackStack() }
            )
        }

        // ----- DETAIL POST -----
        composable(
            route = "post/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            PostDetailScreen(
                postId = entry.arguments?.getInt("id") ?: 0,
                onBack = { nav.popBackStack() }
            )
        }
    }
}