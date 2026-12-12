package com.example.lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lab1.presentation.main.MainScreen
import com.example.lab1.presentation.theme.SafeBoxTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single Activity: only hosts the Compose UI. Hilt injects the ViewModels through hiltViewModel(). */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeBoxTheme { MainScreen() }
        }
    }
}
