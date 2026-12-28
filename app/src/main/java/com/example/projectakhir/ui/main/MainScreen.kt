/*
 * File    : MainScreen.kt
 * Package : com.example.projectakhir.ui.main
 * Fungsi  : Kerangka layar utama: bilah atas (judul CamsGo + notifikasi)
 *           dan bottom navigation empat menu sesuai SRS.
 * Isi     : Beranda (tab Post dan To Do List), Message, Post (membuka form
 *           buat post), dan Profile.
 *           Ikon lonceng menampilkan lencana jumlah notifikasi belum dibaca
 *           (REQ-NOTIF-1), diperbarui setiap 15 detik; tidak tampil jika
 *           notifikasi dimatikan di Pengaturan.
 *           Menu Pengaturan ada di titik tiga pada Profile (sesuai SRS).
 */
package com.example.projectakhir.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projectakhir.ui.home.HomeScreen
import com.example.projectakhir.ui.message.MessageScreen
import com.example.projectakhir.ui.notification.NotificationViewModel
import com.example.projectakhir.ui.profile.ProfileScreen
import com.example.projectakhir.ui.settings.SettingsViewModel
import kotlinx.coroutines.delay

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("beranda", "Beranda", Icons.Filled.Home),
    TabItem("message", "Message", Icons.Filled.Email),
    TabItem("post", "Post", Icons.Filled.AddBox),        // membuka form buat post
    TabItem("profil", "Profile", Icons.Filled.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onPostClick: (Int) -> Unit,
    onCreateClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onAddTodo: () -> Unit,          // buka form tambah tugas
    onEditTodo: (Int) -> Unit,      // buka Detail Tugas
    onEditProfile: () -> Unit,      // buka halaman Edit Profil
    onOpenChannel: (Int) -> Unit,   // buka chat channel mata kuliah
    onOpenAdmin: () -> Unit,        // buka Panel Admin
    notifVm: NotificationViewModel = viewModel(),
    settingsVm: SettingsViewModel = viewModel()
) {
    val tabNav = rememberNavController()
    val backStack by tabNav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val notif by notifVm.state.collectAsStateWithLifecycle()
    val notifEnabled by settingsVm.notifEnabled.collectAsStateWithLifecycle()

    // Perbarui jumlah notifikasi belum dibaca saat layar tampil, lalu tiap 15 detik
    LaunchedEffect(notifEnabled) {
        while (notifEnabled) {
            notifVm.loadUnread()
            delay(15_000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("CamsGo", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                },
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        BadgedBox(
                            badge = {
                                if (notifEnabled && notif.unread > 0) {
                                    Badge { Text(if (notif.unread > 99) "99+" else "${notif.unread}") }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (tab.route == "post") onCreateClick()
                            else tabNav.navigate(tab.route) {
                                popUpTo(tabNav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNav,
            startDestination = "beranda",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("beranda") {
                HomeScreen(
                    onPostClick = onPostClick,
                    onEditClick = onEditClick,
                    onAddTodo = onAddTodo,
                    onOpenTodo = onEditTodo
                )
            }
            composable("message") { MessageScreen(onOpenChannel = onOpenChannel) }
            composable("profil") {
                ProfileScreen(
                    onOpenSettings = onOpenSettings,
                    onPostClick = onPostClick,
                    onEditClick = onEditClick,
                    onEditProfile = onEditProfile,
                    onOpenAdmin = onOpenAdmin
                )
            }
        }
    }
}
// ===== AKHIR FILE =====