package com.example.projectakhir

// ===== IMPORT =====
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.projectakhir.navigation.AppNavigation
import com.example.projectakhir.ui.theme.ProjectAkhirTheme

// Satu-satunya Activity aplikasi; semua layar berupa Compose di dalamnya
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // tampilan sampai tepi layar (di bawah status bar)
        setContent {
            ProjectAkhirTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation() // mulai dari sistem navigasi
                }
            }
        }
    }
}