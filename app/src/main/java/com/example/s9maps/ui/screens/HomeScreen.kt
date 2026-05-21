package com.example.s9maps.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Pantalla inicial con dos botones centrados.
 */
@Composable
fun HomeScreen(onNavigateToPlaza: () -> Unit, onNavigateToUbicacion: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center, // Centra verticalmente
        horizontalAlignment = Alignment.CenterHorizontally // Centra horizontalmente
    ) {
        Button(
            onClick = onNavigateToPlaza,
            modifier = Modifier.width(200.dp).padding(8.dp)
        ) {
            Text("Plaza")
        }

        Button(
            onClick = onNavigateToUbicacion,
            modifier = Modifier.width(200.dp).padding(8.dp)
        ) {
            Text("Mi Ubicación")
        }
    }
}
