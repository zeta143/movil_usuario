package com.example.rsu_ciudadano.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.DetalleRecorridoCiudadano
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.BadgeEstado
import com.example.rsu_ciudadano.ui.components.EstadoCentrado
import com.example.rsu_ciudadano.ui.components.FilaDatoIcono
import com.example.rsu_ciudadano.ui.components.MapaCiudadanoOsm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PantallaDetalleRecorridoCiudadano(
    token: String,
    recorridoId: Long,
    alVolver: () -> Unit
) {
    var detalle by remember(token, recorridoId) { mutableStateOf<DetalleRecorridoCiudadano?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(token, recorridoId) {
        cargando = true
        try {
            detalle = withContext(Dispatchers.IO) {
                ApiCiudadano.consultarDetalleRecorrido(token, recorridoId)
            }
        } catch (ex: Exception) {
            error = ApiCiudadano.mensajeDeError(ex)
        } finally {
            cargando = false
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
                    Text("Detalle del Recorrido", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            when {
                cargando -> EstadoCentrado("Cargando recorrido...", mostrandoCarga = true)
                error.isNotBlank() -> EstadoCentrado(error, mostrandoCarga = false)
                detalle != null -> {
                    val d = detalle!!
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("📅 Fecha: ${d.fecha}", fontWeight = FontWeight.Bold)
                                    BadgeEstado("Finalizado")
                                }
                                Spacer(Modifier.height(6.dp))
                                FilaDatoIcono("Turno", d.turno)
                                FilaDatoIcono("Zona", d.zona)
                                FilaDatoIcono("Vehículo", d.vehiculo)
                                FilaDatoIcono("Conductor", d.conductor)
                                FilaDatoIcono("Ayudantes", d.ayudantes.joinToString(", ").ifBlank { "Sin ayudantes" })
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Card(shape = RoundedCornerShape(14.dp)) {
                            MapaCiudadanoOsm(
                                rutaRecorrido = d.coordenadas,
                                mostrarMarcadoresInicioFin = true,
                                modifier = Modifier.fillMaxWidth().height(280.dp)
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F1FF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                val nota = d.miCalificacion?.estrellas?.toString() ?: d.promedioEstrellas.toString()
                                Text("⭐ Calificación: $nota / 5", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Comentario: ${d.miCalificacion?.comentario ?: "Sin comentario registrado."}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}