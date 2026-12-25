package com.example.ecorent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ecorent.ui.theme.EcoRentTheme
import com.example.ecorent.uicontroller.EcoRentApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoRentTheme {
                EcoRentApp()
            }
        }
    }
}