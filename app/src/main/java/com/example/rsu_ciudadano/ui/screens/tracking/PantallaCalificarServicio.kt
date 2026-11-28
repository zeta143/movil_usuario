package com.example.rsu_ciudadano.ui.screens.tracking

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.sp
import com.example.rsu_ciudadano.data.model.SeguimientoRecorrido
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.FilaDatoIcono
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PantallaCalificarServicio(
    token: String,
    recorrido: SeguimientoRecorrido,
    alVolver: () -> Unit,
    alCalificacionEnviada: () -> Unit
) {
    var estrellas by remember { mutableIntStateOf(5) }
    var comentario by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = alVolver, enabled = !enviando) { Text("‹ Volver", color = Color.White) }
                    Text("Calificar Servicio", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("✅", fontSize = 54.sp)
                Spacer(Modifier.height(8.dp))
                Text("¡Recorrido finalizado!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Gracias por tu colaboración", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(Modifier.height(18.dp))

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F1FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        FilaDatoIcono("📅 Fecha", recorrido.fecha)
                        FilaDatoIcono("🕒 Turno", recorrido.turno)
                        FilaDatoIcono("🚛 Vehículo", recorrido.vehiculo)
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text("¿Cómo calificas el servicio de hoy?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { indice ->
                        Text(
                            text = if (indice <= estrellas) "★" else "☆",
                            fontSize = 42.sp,
                            color = if (indice <= estrellas) Color(0xFFFFB300) else Color.Gray,
                            modifier = Modifier.clickable { estrellas = indice }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = comentario,
                    onValueChange = { if (it.length <= 500) comentario = it },
                    placeholder = { Text("Escribe tu comentario (opcional)...") },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !enviando,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = {
                        enviando = true
                        error = ""
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    ApiCiudadano.calificarRecorrido(token, recorrido.id, estrellas, comentario)
                                }
                                alCalificacionEnviada()
                            } catch (ex: Exception) {
                                error = ApiCiudadano.mensajeDeError(ex)
                            } finally {
                                enviando = false
                            }
                        }
                    },
                    enabled = !enviando && estrellas in 1..5,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D6EFD))
                ) {
                    if (enviando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Enviar Valoración", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}