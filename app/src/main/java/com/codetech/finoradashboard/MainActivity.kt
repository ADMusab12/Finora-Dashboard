package com.codetech.finoradashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.codetech.finoradashboard.ui.theme.FinoraDashboardTheme
import com.codetech.finoradashboard.screens.FinoraDashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinoraDashboardTheme {
                FinoraDashboardScreen()
            }
        }
    }
}
