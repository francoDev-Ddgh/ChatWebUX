package com.francodev.chatwebux

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.francodev.chatwebux.ui.theme.ChatWebUXTheme
import com.francodev.chatwebux.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatWebUXTheme {
                HomeScreen()
            }
        }
    }
}
