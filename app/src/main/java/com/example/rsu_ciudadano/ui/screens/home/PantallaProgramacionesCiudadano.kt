package com.example.rsu_ciudadano.ui.screens.home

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.ProgramacionCiudadano
import com.example.rsu_ciudadano.data.model.SesionCiudadano
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.BadgeEstado
import com.example.rsu_ciudadano.ui.components.CajaFechaAzul
import com.example.rsu_ciudadano.ui.components.EstadoCentrado
import com.example.rsu_ciudadano.util.fechaLegible
import com.example.rsu_ciudadano.util.horasCortas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProgramacionesCiudadano(
    sesion: SesionCiudadano,
    alAbrirDetalle: (Long) -> Unit,
    alCambiarTab: (String) -> Unit
) {
    val hoy = remember { LocalDate.now() }
    var filtrarPorMes by remember { mutableStateOf(false) }
    var mesSeleccionado by remember { mutableIntStateOf(hoy.monthValue) }
    var anioSeleccionado by remember { mutableIntStateOf(hoy.year) }
    var menuMesAbierto by remember { mutableStateOf(false) }

    var programaciones by remember { mutableStateOf<List<ProgramacionCiudadano>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var recarga by remember { mutableIntStateOf(0) }

    val meses = listOf(
        1 to "Enero", 2 to "Febrero", 3 to "Marzo", 4 to "Abril",
        5 to "Mayo", 6 to "Junio", 7 to "Julio", 8 to "Agosto",
        9 to "Septiembre", 10 to "Octubre", 11 to "Noviembre", 12 to "Diciembre"
    )

    LaunchedEffect(sesion.token, sesion.zonaId, filtrarPorMes, mesSeleccionado, anioSeleccionado, recarga) {
        cargando = true
        error = ""
        try {
            programaciones = withContext(Dispatchers.IO) {
                if (filtrarPorMes) {
                    ApiCiudadano.consultarProgramaciones(sesion.token, mesSeleccionado, anioSeleccionado)
                } else {
                    ApiCiudadano.consultarProgramaciones(sesion.token)
                }
            }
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Mis Programaciones",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            sesion.zonaNombre,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    TextButton(onClick = { recarga++ }) {
                        Text("Actualizar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        bottomBar = {
            BarraInferiorCiudadano(tabActual = "home", alSeleccionarTab = alCambiarTab)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Selector de filtro por mes
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedButton(
                    onClick = { menuMesAbierto = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    val etiquetaFiltro = if (filtrarPorMes) {
                        val nombreMes = meses.firstOrNull { it.first == mesSeleccionado }?.second ?: ""
                        "📅 $nombreMes $anioSeleccionado"
                    } else {
                        "📅 Próximas programaciones (Todas)"
                    }
                    Text(etiquetaFiltro, fontWeight = FontWeight.SemiBold)
                }

                DropdownMenu(
                    expanded = menuMesAbierto,
                    onDismissRequest = { menuMesAbierto = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Próximas programaciones (Todas)") },
                        onClick = {
                            filtrarPorMes = false
                            menuMesAbierto = false
                        }
                    )
                    meses.forEach { (numMes, nombreMes) ->
                        DropdownMenuItem(
                            text = { Text("$nombreMes $anioSeleccionado") },
                            onClick = {
                                mesSeleccionado = numMes
                                filtrarPorMes = true
                                menuMesAbierto = false
                            }
                        )
                    }
                }
            }

            when {
                cargando -> EstadoCentrado("Cargando programaciones de ${sesion.zonaNombre}...", mostrandoCarga = true)
                error.isNotBlank() -> {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { recarga++ }) { Text("Reintentar") }
                    }
                }
                programaciones.isEmpty() -> EstadoCentrado(
                    "No hay programaciones registradas para tu zona en este período.",
                    mostrandoCarga = false
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(programaciones, key = { it.id }) { item ->
                            Card(
                                onClick = { alAbrirDetalle(item.id) },
                                shape = RoundedCornerShape(14.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CajaFechaAzul(item.fecha)
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            fechaLegible(item.fecha),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        BadgeEstado(item.estado)
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            "🕒 Turno: ${item.turno} ${horasCortas(item.horaInicio, item.horaFin)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text("›", style = MaterialTheme.typography.headlineSmall, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarraInferiorCiudadano(tabActual: String, alSeleccionarTab: (String) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = tabActual == "home",
            onClick = { alSeleccionarTab("home") },
            icon = { Text("🏠") },
            label = { Text("Inicio") }
        )
        NavigationBarItem(
            selected = tabActual == "history",
            onClick = { alSeleccionarTab("history") },
            icon = { Text("🕒") },
            label = { Text("Historial") }
        )
        NavigationBarItem(
            selected = tabActual == "profile",
            onClick = { alSeleccionarTab("profile") },
            icon = { Text("👤") },
            label = { Text("Perfil") }
        )
    }
}