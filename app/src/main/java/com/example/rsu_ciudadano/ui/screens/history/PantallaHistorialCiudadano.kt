package com.example.rsu_ciudadano.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.RecorridoHistorialCiudadano
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.BadgeEstado
import com.example.rsu_ciudadano.ui.components.EstadoCentrado
import com.example.rsu_ciudadano.ui.screens.home.BarraInferiorCiudadano
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PantallaHistorialCiudadano(
    token: String,
    alAbrirDetalleRecorrido: (Long) -> Unit,
    alCambiarTab: (String) -> Unit
) {
    var lista by remember { mutableStateOf<List<RecorridoHistorialCiudadano>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(token) {
        cargando = true
        error = ""
        try {
            lista = withContext(Dispatchers.IO) { ApiCiudadano.consultarHistorial(token) }
        } catch (ex: Exception) {
            error = ApiCiudadano.mensajeDeError(ex)
        } finally {
            cargando = false
        }
    }

    Scaffold(
        topBar = {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Historial de Recorridos",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            BarraInferiorCiudadano(tabActual = "history", alSeleccionarTab = alCambiarTab)
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                cargando -> EstadoCentrado("Cargando historial de recorridos...", mostrandoCarga = true)
                error.isNotBlank() -> EstadoCentrado(error, mostrandoCarga = false)
                lista.isEmpty() -> EstadoCentrado("Aún no hay recorridos finalizados en tu zona.", mostrandoCarga = false)
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(lista, key = { it.id }) { item ->
                            Card(
                                onClick = { alAbrirDetalleRecorrido(item.id) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("📅 ${item.fecha}", fontWeight = FontWeight.Bold)
                                        BadgeEstado("Finalizado")
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("Zona: ${item.zona}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Turno: ${item.turno}", style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "⭐ ${item.promedioEstrellas} (${item.totalCalificaciones})",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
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