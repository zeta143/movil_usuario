package com.example.rsu_ciudadano.ui.screens.auth

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.rsu_ciudadano.data.model.PuntoCoordenada
import com.example.rsu_ciudadano.data.model.ZonaMovil
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.MapaCiudadanoOsm
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Composable
fun PantallaSeleccionarZona(
    zonaInicial: ZonaMovil?,
    alVolver: () -> Unit,
    alConfirmarZona: (ZonaMovil) -> Unit
) {
    val contexto = LocalContext.current
    var zonaActual by remember { mutableStateOf(zonaInicial) }
    var ubicacionUsuario by remember { mutableStateOf<PuntoCoordenada?>(null) }
    var buscando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun buscarPorGps() {
        buscando = true
        mensaje = ""
        scope.launch {
            try {
                val gps = obtenerGpsCiudadano(contexto)
                if (gps == null) {
                    mensaje = "No se pudo obtener la ubicación GPS del dispositivo."
                } else {
                    ubicacionUsuario = PuntoCoordenada(gps.first, gps.second)
                    val (_, zonaDetectada) = withContext(Dispatchers.IO) {
                        ApiCiudadano.detectarZona(gps.first, gps.second)
                    }
                    zonaActual = zonaDetectada
                }
            } catch (ex: Exception) {
                mensaje = ApiCiudadano.mensajeDeError(ex)
            } finally {
                buscando = false
            }
        }
    }

    val launcherPermisos = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val ok = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) buscarPorGps() else mensaje = "Permiso de ubicación denegado."
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = alVolver) { Text("‹ Volver", color = Color.White) }
                    Text("Seleccionar Zona", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    val tienePermiso = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (tienePermiso) buscarPorGps()
                    else launcherPermisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                },
                enabled = !buscando,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (buscando) "Buscando ubicación..." else "📍 Encontrar mi ubicación")
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 16.dp))
            }

            MapaCiudadanoOsm(
                poligonoZona = zonaActual?.coordenadas.orEmpty(),
                ubicacionCiudadano = ubicacionUsuario,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        zonaActual?.nombre ?: "Presiona 'Encontrar mi ubicación'",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D6EFD)
                    )
                    if (zonaActual != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(zonaActual!!.descripcion, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { zonaActual?.let(alConfirmarZona) },
                        enabled = zonaActual != null,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D6EFD))
                    ) {
                        Text("Seleccionar esta zona", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun obtenerGpsCiudadano(contexto: Context): Pair<Double, Double>? = runCatching {
    val cliente = LocationServices.getFusedLocationProviderClient(contexto)
    val loc = cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token).await()
        ?: cliente.lastLocation.await()
    if (loc != null) Pair(loc.latitude, loc.longitude) else null
}.getOrNull()