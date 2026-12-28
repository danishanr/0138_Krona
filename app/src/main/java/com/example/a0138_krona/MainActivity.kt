package com.example.a0138_krona

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.a0138_krona.ui.components.KronaBackground
import com.example.a0138_krona.ui.navigation.KronaNavHost
import com.example.a0138_krona.ui.theme.KronaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Latar aplikasi terang, jadi ikon status bar dibuat gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
        )
        setContent {
            KronaTheme {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    KronaBackground {
                        KronaNavHost()
                    }
                }
            }
        }
    }
}