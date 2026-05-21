package com.example.s9maps.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun MapScreen(mostrarMiUbicacionAlInicio: Boolean, onBack: () -> Unit) {
    // Si el usuario presiona el botón "Atrás" del sistema, ejecutamos onBack
    BackHandler {
        onBack()
    }

    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    // Coordenadas de la Plaza de Armas de Cajamarca
    val plazaCajamarca = LatLng(-7.159187, -78.517042)
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(plazaCajamarca, 15f)
    }

    // Estado para guardar la ubicación actual y poner el marcador rojo
    var miUbicacionActual by remember { mutableStateOf<LatLng?>(null) }

    // Estado para habilitar la capa de ubicación en el mapa (punto azul)
    var locationPermissionGranted by remember { 
        mutableStateOf(checkPermission(context)) 
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        locationPermissionGranted = isGranted
        if (isGranted) {
            centrarEnUbicacionReal(fusedLocationClient, cameraPositionState) { latLng ->
                miUbicacionActual = latLng
            }
        }
    }

    // Al entrar, si se pidió "Mi Ubicación", verificamos permiso o lo solicitamos
    LaunchedEffect(Unit) {
        if (mostrarMiUbicacionAlInicio) {
            if (checkPermission(context)) {
                centrarEnUbicacionReal(fusedLocationClient, cameraPositionState) { latLng ->
                    miUbicacionActual = latLng
                }
            } else {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = locationPermissionGranted
            ),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = true
            )
        ) {
            if (!mostrarMiUbicacionAlInicio) {
                // Si seleccionamos "Plaza", mostramos solo el marcador de la Plaza
                Marker(
                    state = rememberMarkerState(position = plazaCajamarca),
                    title = "Plaza de Armas - Cajamarca",
                    snippet = "Punto céntrico"
                )
            } else {
                // Si seleccionamos "Mi Ubicación", mostramos solo el marcador de nuestra posición
                miUbicacionActual?.let { ubicacion ->
                    Marker(
                        state = rememberMarkerState(position = ubicacion),
                        title = "Mi Ubicación Actual",
                        snippet = "Aquí me encuentro ahora"
                    )
                }
            }
        }
    }
}

// Función para verificar si ya tenemos el permiso
private fun checkPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

// Función para obtener la ubicación exacta en tiempo real y mover la cámara
@SuppressLint("MissingPermission")
private fun centrarEnUbicacionReal(
    fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient,
    cameraPositionState: CameraPositionState,
    onLocationFound: (LatLng) -> Unit // Agregamos callback para guardar la posición
) {
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                val miPosicion = LatLng(location.latitude, location.longitude)
                // Notificamos la posición encontrada
                onLocationFound(miPosicion)
                // Movemos la cámara
                cameraPositionState.position = CameraPosition.fromLatLngZoom(miPosicion, 16f)
            }
        }
}
