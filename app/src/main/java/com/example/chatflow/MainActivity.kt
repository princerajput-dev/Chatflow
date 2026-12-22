package com.example.chatflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.chatflow.data.remote.FirebaseFirestoreDataSource
import com.example.chatflow.naviagation.ChatNavHost
import com.example.chatflow.presentation.auth.WelcomeScreen
import com.example.chatflow.ui.theme.ChatflowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install Android 12+ System Splash Screen
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatflowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChatNavHost()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // App opened / foregrounded -> Set Online
        FirebaseFirestoreDataSource().setUserOnlineStatus(true)
    }

    override fun onStop() {
        super.onStop()
        // App backgrounded / closed -> Set Offline & record last seen
        FirebaseFirestoreDataSource().setUserOnlineStatus(false)
    }
}


