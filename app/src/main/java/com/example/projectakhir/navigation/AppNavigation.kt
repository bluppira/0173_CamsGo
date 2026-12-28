/*
 * File    : AppNavigation.kt
 * Package : com.example.projectakhir.navigation
 * Fungsi  : Mengatur perpindahan antar layar utama aplikasi (Navigation Compose).
 * Isi     : welcome, login, main (Beranda, Message, Post, Profile),
 *           notifications, settings, change_password, edit_profile, admin,
 *           channel/{id} (chat), channel/{id}/members, create_post, edit_post/{id}, post/{id},
 *           user/{id} (profil pengguna lain), todo/{id} (detail tugas),
 *           todo_form (tambah tugas), todo_form/{id} (update tugas).
 *           Aplikasi langsung ke main jika token masih tersimpan (REQ-AUTH-6),
 *           dan kembali ke login jika sesi berakhir.
 *           go()   -> buka layar tanpa dobel walau diketuk dua kali
 *           back() -> kembali hanya sekali walau tombol back diketuk berulang
 */
package com.example.projectakhir.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectakhir.data.local.SessionEvents
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.ui.admin.AdminScreen
import com.example.projectakhir.ui.admin.MembersScreen
import com.example.projectakhir.ui.auth.LoginScreen
import com.example.projectakhir.ui.home.CreatePostScreen
import com.example.projectakhir.ui.home.PostDetailScreen
import com.example.projectakhir.ui.main.MainScreen
import com.example.projectakhir.ui.message.ChatScreen
import com.example.projectakhir.ui.notification.NotificationScreen
import com.example.projectakhir.ui.profile.EditProfileScreen
import com.example.projectakhir.ui.profile.UserProfileScreen
import com.example.projectakhir.ui.settings.ChangePasswordScreen
import com.example.projectakhir.ui.settings.SettingsScreen
import com.example.projectakhir.ui.todo.TodoDetailScreen
import com.example.projectakhir.ui.todo.TodoFormScreen
import com.example.projectakhir.ui.welcome.WelcomeScreen
import kotlinx.coroutines.flow.first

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

// Pindah ke layar baru dan hapus semua layar sebelumnya (setelah login / logout)
private fun NavHostController.restart(route: String) {
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val context = LocalContext.current

    // Layar awal: main jika masih ada token, welcome jika belum login
    var start by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (start == null) {
            start = if (TokenStore(context).refreshToken.first() != null) "main" else "welcome"
        }
    }

    // Sesi berakhir (refresh token ditolak server) -> kembali ke Login
    LaunchedEffect(Unit) {
        SessionEvents.expired.collect {
            val route = nav.currentDestination?.route
            if (route != null && route != "login" && route != "welcome") {
                Toast.makeText(context, "Sesi berakhir, silakan login lagi", Toast.LENGTH_SHORT).show()
                nav.restart("login")
            }
        }
    }

    val startRoute = start ?: return   // tunggu sampai token selesai dibaca

    NavHost(navController = nav, startDestination = startRoute) {

        // ----- WELCOME SCREEN -----
        composable("welcome") {
            AuthContainer { WelcomeScreen(onLogin = { nav.go("login") }) }
        }

        // ----- LOGIN / AKTIVASI AKUN -----
        composable("login") {
            AuthContainer {
                LoginScreen(
                    onLoginSuccess = { nav.restart("main") }
                )
            }
        }

        // ----- MAIN: Beranda, Message, Post, Profile -----
        composable("main") {
            MainScreen(
                onOpenNotifications = { nav.go("notifications") },
                onOpenSettings = { nav.go("settings") },
                onPostClick = { id -> nav.go("post/$id") },
                onCreateClick = { nav.go("create_post") },
                onEditClick = { id -> nav.go("edit_post/$id") },
                onAddTodo = { nav.go("todo_form") },
                onEditTodo = { id -> nav.go("todo/$id") },     // ketuk tugas -> Detail Tugas
                onEditProfile = { nav.go("edit_profile") },
                onOpenChannel = { id -> nav.go("channel/$id") },
                onOpenAdmin = { nav.go("admin") }
            )
        }

        // ----- NOTIFIKASI -----
        composable("notifications") {
            NotificationScreen(
                onBack = { nav.back() },
                onOpenPost = { id -> nav.go("post/$id") },
                onOpenChannel = { id -> nav.go("channel/$id") }
            )
        }

        // ----- PENGATURAN -----
        composable("settings") {
            SettingsScreen(
                onBack = { nav.back() },
                onChangePassword = { nav.go("change_password") },
                onLogout = { nav.restart("login") }
            )
        }

        // ----- GANTI PASSWORD -----
        composable("change_password") {
            ChangePasswordScreen(onBack = { nav.back() })
        }

        // ----- PANEL ADMIN (menu hanya tampil untuk admin) -----
        composable("admin") {
            AdminScreen(
                onBack = { nav.back() },
                onOpenMembers = { id -> nav.go("channel/$id/members") }
            )
        }

        // ----- CHAT CHANNEL MATA KULIAH -----
        composable(
            route = "channel/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            ChatScreen(
                channelId = id,
                onBack = { nav.back() },
                onOpenMembers = { nav.go("channel/$id/members") }
            )
        }

        // ----- ANGGOTA CHANNEL -----
        composable(
            route = "channel/{id}/members",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            MembersScreen(channelId = entry.arguments?.getInt("id") ?: 0, onBack = { nav.back() })
        }

        // ----- EDIT PROFIL -----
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