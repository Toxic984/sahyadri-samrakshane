package com.sahyadri.samrakshaneapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sahyadri.samrakshaneapp.ui.SahyadriApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SahyadriApplication).container
        setContent {
            SahyadriApp(container)
        }
    }
}
