package com.example.rsu_ciudadano.ui.screens.tracking

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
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
import com.example.rsu_ciudadano.data.model.SeguimientoRecorrido
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.BadgeEstado
import com.example.rsu_ciudadano.ui.components.EstadoCentrado
import com.example.rsu_ciudadano.ui.components.MapaCiudadanoOsm
import com.example.rsu_ciudadano.util.formatearCronometro
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Composable
fun PantallaSeguimientoRecorrido(
    token: String,
    recorridoId: Long,
    alVolver: () -> Unit,
    alIrACalificar: (SeguimientoRecorrido) -> Unit
) {
    val contexto = LocalContext.current
    var seguimiento by remember { mutableStateOf<SeguimientoRecorrido?>(null) }
    var ubicacionCiudadano by remember { mutableStateOf<PuntoCoordenada?>(null) }
    var segundos by remember { mutableLongStateOf(0L) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    // Obtener ubicación puntual del ciudadano si tiene permiso
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            ubicacionCiudadano = obtenerUltimaUbicacion(contexto)
        }
    }

    // Polling cada 5 segundos para actualizar posición del camión
    LaunchedEffect(token, recorridoId) {
        while (true) {
            try {
                val datos = withContext(Dispatchers.IO) {
                    ApiCiudadano.consultarSeguimiento(token, recorridoId)
                }
                seguimiento = datos
                segundos = datos.segundosTranscurridos
                cargando = false
                error = ""
                if (datos.estado == "completado") break
            } catch (ex: Exception) {
                error = ApiCiudadano.mensajeDeError(ex)
                cargando = false
            }
            delay(5000L)
        }
    }

    // Cronómetro local cada 1 segundo mientras está en curso
    LaunchedEffect(seguimiento?.estado) {
        if (seguimiento?.estado == "en_curso") {
            while (true) {
                delay(1000L)
                segundos++
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = alVolver) { Text("‹ Volver", color = Color.White) }
                    Text(
                        "Seguimiento del Recorrido",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when {
                cargando -> EstadoCentrado("Conectando con el camión recolector...", mostrandoCarga = true)
                error.isNotBlank() && seguimiento == null -> EstadoCentrado(error, mostrandoCarga = false)
                seguimiento != null -> {
                    val seg = seguimiento!!
                    Column(Modifier.fillMaxSize()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BadgeEstado(seg.estado)
                                    Text("🕒 ${formatearCronometro(segundos)}", fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("📍 Zona: ${seg.zona}", fontWeight = FontWeight.SemiBold)
                                Text("🚛 Vehículo: ${seg.vehiculo}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        MapaCiudadanoOsm(
                            poligonoZona = seg.poligonoZona,
                            rutaRecorrido = seg.coordenadas,
                            ubicacionCiudadano = ubicacionCiudadano,
                            ubicacionCamion = seg.ubicacionCamion,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )

                        Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
                            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                Text("🔵 Tu ubicación   |   🚛 Camión recolector   |   ━ Recorrido", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(10.dp))

                                if (seg.estado == "completado") {
                                    Button(
                                        onClick = { alIrACalificar(seg) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF198754))
                                    ) {
                                        Text(
                                            if (seg.yaCalificado) "Actualizar mi calificación" else "Recorrido finalizado — Calificar servicio",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        "📊 Recorrido en tiempo real (actualizando cada 5s)",
                                        color = Color(0xFF0D6EFD),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun obtenerUltimaUbicacion(contexto: Context): PuntoCoordenada? = runCatching {
    val loc = LocationServices.getFusedLocationProviderClient(contexto).lastLocation.await()
    if (loc != null) PuntoCoordenada(loc.latitude, loc.longitude) else null
}.getOrNull()