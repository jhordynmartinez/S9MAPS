package com.example.s9maps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.s9maps.ui.screens.HomeScreen
import com.example.s9maps.ui.screens.MapScreen
import com.example.s9maps.ui.theme.S9MAPSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S9MAPSTheme {
                // Controlamos qué pantalla se muestra mediante este estado
                var currentScreen by remember { mutableStateOf("home") }
                // Controlamos si el mapa debe buscar mi ubicación al cargar
                var startAtMyLocation by remember { mutableStateOf(false) }

                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            "home" -> HomeScreen(
                                onNavigateToPlaza = {
                                    startAtMyLocation = false
                                    currentScreen = "map"
                                },
                                onNavigateToUbicacion = {
                                    startAtMyLocation = true
                                    currentScreen = "map"
                                }
                            )
                            "map" -> MapScreen(
                                mostrarMiUbicacionAlInicio = startAtMyLocation,
                                onBack = { currentScreen = "home" }
                            )
                        }
                    }
                }
            }
        }
    }
}
