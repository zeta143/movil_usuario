package com.example.rsu_ciudadano.ui.screens.home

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.ProgramacionCiudadano
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.*
import com.example.rsu_ciudadano.util.fechaLegible
import com.example.rsu_ciudadano.util.horasCortas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PantallaDetalleProgramacionCiudadano(
    token: String,
    programacionId: Long,
    alVolver: () -> Unit,
    alVerSeguimiento: (Long) -> Unit
) {
    var detalle by remember(token, programacionId) { mutableStateOf<ProgramacionCiudadano?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(token, programacionId) {
        cargando = true
        error = ""
        try {
            detalle = withContext(Dispatchers.IO) {
                ApiCiudadano.consultarDetalleProgramacion(token, programacionId)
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
                    Text(
                        "Detalle de Programación",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when {
                cargando -> EstadoCentrado("Cargando detalle...", mostrandoCarga = true)
                error.isNotBlank() -> EstadoCentrado(error, mostrandoCarga = false)
                detalle != null -> {
                    val p = detalle!!
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CajaFechaAzul(p.fecha)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(fechaLegible(p.fecha), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                BadgeEstado(p.estado)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                FilaDatoIcono("Zona", p.zona)
                                FilaDatoIcono("Vehículo", p.vehiculo)
                                FilaDatoIcono("Conductor", p.conductor)
                                FilaDatoIcono(
                                    "Ayudantes",
                                    p.ayudantes.joinToString(", ").ifBlank { "Sin ayudantes asignados" }
                                )
                                FilaDatoIcono("Turno", "${p.turno} ${horasCortas(p.horaInicio, p.horaFin)}")
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("Mapa de la Zona", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))

                        Card(shape = RoundedCornerShape(14.dp)) {
                            MapaCiudadanoOsm(
                                poligonoZona = p.poligonoZona,
                                modifier = Modifier.fillMaxWidth().height(230.dp)
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        val tieneRecorrido = p.recorridoId != null
                        Button(
                            onClick = { p.recorridoId?.let(alVerSeguimiento) },
                            enabled = tieneRecorrido,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D6EFD))
                        ) {
                            Text("Ver recorrido en mapa", fontWeight = FontWeight.Bold)
                        }

                        if (!tieneRecorrido) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "El recorrido aún no ha sido iniciado por el conductor.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}