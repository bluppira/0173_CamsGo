/*
 * File    : AppNavigation.kt
 * Package : com.example.projectakhir.navigation
 * Fungsi  : Mengatur perpindahan antar layar utama aplikasi (Navigation Compose).
 * Isi     : login, main (Beranda, To Do List, Message, Profil), notifications,
 *           settings, edit_profile, create_post, edit_post/{id}, post/{id},
 *           user/{id} (profil pengguna lain), todo/{id} (detail tugas),
 *           todo_form (tambah tugas), todo_form/{id} (update tugas).
 *           go()   -> buka layar tanpa dobel walau diketuk dua kali
 *           back() -> kembali hanya sekali walau tombol back diketuk berulang
 */
package com.example.projectakhir.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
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
import com.example.projectakhir.ui.profile.EditProfileScreen
import com.example.projectakhir.ui.profile.UserProfileScreen
import com.example.projectakhir.ui.settings.SettingsScreen
import com.example.projectakhir.ui.todo.TodoDetailScreen
import com.example.projectakhir.ui.todo.TodoFormScreen

@Composable
private fun AuthContainer(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding()) { content() }
}

// Layar sedang aktif (bukan sedang dalam animasi pindah)
private fun NavHostController.isReady() =
    currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

// Buka layar; diabaikan jika sedang berpindah, dan tidak membuat salinan ganda
private fun NavHostController.go(route: String) {
    if (isReady()) navigate(route) { launchSingleTop = true }
}

// Kembali satu layar; diabaikan jika sedang berpindah
private fun NavHostController.back() {
    if (isReady()) popBackStack()
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {

        // ----- LOGIN / AKTIVASI AKUN -----
        composable("login") {
            AuthContainer {
                LoginScreen(
                    onLoginSuccess = {
                        nav.navigate("main") { popUpTo("login") { inclusive = true } }
                    }
                )
            }
        }

        // ----- MAIN: Beranda, To Do List, Message, Profil -----
        composable("main") {
            MainScreen(
                onOpenNotifications = { nav.go("notifications") },
                onOpenSettings = { nav.go("settings") },
                onPostClick = { id -> nav.go("post/$id") },
                onCreateClick = { nav.go("create_post") },
                onEditClick = { id -> nav.go("edit_post/$id") },
                onAddTodo = { nav.go("todo_form") },
                onEditTodo = { id -> nav.go("todo/$id") },     // ketuk tugas -> Detail Tugas
                onEditProfile = { nav.go("edit_profile") }
            )
        }

        // ----- NOTIFIKASI -----
        composable("notifications") {
            NotificationScreen(
                onBack = { nav.back() },
                onOpenPost = { id -> nav.go("post/$id") }
            )
        }

        // ----- PENGATURAN -----
        composable("settings") {
            SettingsScreen(
                onBack = { nav.back() },
                onLogout = {
                    nav.navigate("login") { popUpTo("main") { inclusive = true } }
                }
            )
        }

        // ----- UBAH PROFIL -----
        composable("edit_profile") {
            EditProfileScreen(onBack = { nav.back() }, onDone = { nav.back() })
        }

        // ----- BUAT POST -----
        composable("create_post") {
            CreatePostScreen(postId = null, onBack = { nav.back() }, onDone = { nav.back() })
        }

        // ----- UBAH POST -----
        composable(
            route = "edit_post/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            CreatePostScreen(
                postId = entry.arguments?.getInt("id"),
                onBack = { nav.back() },
                onDone = { nav.back() }
            )
        }

        // ----- DETAIL POST -----
        composable(
            route = "post/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            PostDetailScreen(
                postId = entry.arguments?.getInt("id") ?: 0,
                onBack = { nav.back() },
                onUserClick = { userId -> nav.go("user/$userId") }
            )
        }

        // ----- PROFIL PENGGUNA LAIN (hanya lihat) -----
        composable(
            route = "user/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            UserProfileScreen(
                userId = entry.arguments?.getInt("id") ?: 0,
                onBack = { nav.back() },
                onPostClick = { id -> nav.go("post/$id") }
            )
        }

        // ----- DETAIL TUGAS (tombol Update dan Delete) -----
        composable(
            route = "todo/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            TodoDetailScreen(
                todoId = entry.arguments?.getInt("id") ?: 0,
                onBack = { nav.back() },
                onUpdate = { id -> nav.go("todo_form/$id") }
            )
        }

        // ----- TAMBAH TUGAS -----
        composable("todo_form") {
            TodoFormScreen(todoId = null, onBack = { nav.back() }, onDone = { nav.back() })
        }

        // ----- UPDATE TUGAS -----
        composable(
            route = "todo_form/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            TodoFormScreen(
                todoId = entry.arguments?.getInt("id"),
                onBack = { nav.back() },
                onDone = { nav.back() }
            )
        }
    }
}
// ===== AKHIR FILE =====