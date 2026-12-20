package com.example.projectakhir.ui.main

// ===== IMPORT =====
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projectakhir.ui.home.HomeScreen
import com.example.projectakhir.ui.message.MessageScreen
import com.example.projectakhir.ui.profile.ProfileScreen
import com.example.projectakhir.ui.search.SearchScreen

// Data satu tab pada bottom navigation: nama rute, label, dan ikon
private data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

// Daftar empat tab utama sesuai desain (Beranda, Cari, Message, Profil)
private val tabs = listOf(
    TabItem("beranda", "Beranda", Icons.Default.Home),
    TabItem("cari", "Cari", Icons.Default.Search),
    TabItem("message", "Message", Icons.Default.Email),
    TabItem("profil", "Profil", Icons.Default.Person)
)

// ===== LAYAR UTAMA (kerangka dengan top bar + bottom navigation) =====
// onOpenNotifications: buka layar notifikasi (ikon lonceng kanan atas)
// onOpenSettings     : buka layar pengaturan (menu titik tiga kiri atas)
// onPostClick        : BARU, buka detail post saat sebuah post diketuk
// onCreateClick      : BARU, buka layar buat post saat tombol + diketuk
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onPostClick: (Int) -> Unit,   // BARU
    onCreateClick: () -> Unit     // BARU
) {
    // Pengendali navigasi khusus antar tab (terpisah dari navigasi utama aplikasi)
    val tabNav = rememberNavController()
    val backStack by tabNav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route // tab yang sedang aktif
    var menuOpen by remember { mutableStateOf(false) } // status menu titik tiga

    Scaffold(
        // ----- Bilah atas -----
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CamsGo") },
                // Kiri: titik tiga yang membuka menu Pengaturan
                navigationIcon = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Pengaturan") },
                                onClick = {
                                    menuOpen = false
                                    onOpenSettings()
                                }
                            )
                        }
                    }
                },
                // Kanan: ikon notifikasi
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifikasi")
                    }
                }
            )
        },
        // ----- Bilah bawah: empat tab -----
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route, // tab aktif disorot
                        onClick = {
                            tabNav.navigate(tab.route) {
                                // Kembali ke tab awal saat back, dan simpan state tiap tab
                                popUpTo(tabNav.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true // tidak membuat tab ganda
                                restoreState = true    // pulihkan state tab saat dibuka lagi
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // ----- Isi: layar sesuai tab yang dipilih -----
        NavHost(
            navController = tabNav,
            startDestination = "beranda",
            modifier = Modifier.padding(innerPadding)
        ) {
            // BARU: HomeScreen menerima dua lambda dari parameter MainScreen
            composable("beranda") {
                HomeScreen(
                    onPostClick = onPostClick,
                    onCreateClick = onCreateClick
                )
            }
            composable("cari") { SearchScreen() }
            composable("message") { MessageScreen() }
            composable("profil") { ProfileScreen() }
        }
    }
}