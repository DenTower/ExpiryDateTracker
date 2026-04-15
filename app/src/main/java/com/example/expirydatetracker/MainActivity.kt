package com.example.expirydatetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.expirydatetracker.presentation.nav.Navigation
import com.example.expirydatetracker.presentation.screens.MainScreen
import com.example.expirydatetracker.ui.theme.ExpiryDateTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpiryDateTrackerTheme {
                Navigation()
            }
        }
    }
}