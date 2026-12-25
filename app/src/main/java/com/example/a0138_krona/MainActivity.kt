package com.example.a0138_krona

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a0138_krona.ui.navigation.KronaNavHost
import com.example.a0138_krona.ui.theme.KronaTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Header aplikasi berwarna biru, jadi ikon status bar dibuat putih.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
        )
        setContent {
            KronaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    KronaNavHost()
                }
            }
        }
    }
}