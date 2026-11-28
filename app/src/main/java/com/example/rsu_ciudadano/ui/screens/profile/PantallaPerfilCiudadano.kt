package com.example.rsu_ciudadano.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.SesionCiudadano
import com.example.rsu_ciudadano.data.model.ZonaMovil
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.components.FilaDatoIcono
import com.example.rsu_ciudadano.ui.screens.home.BarraInferiorCiudadano
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfilCiudadano(
    sesion: SesionCiudadano,
    zonas: List<ZonaMovil>,
    alActualizarSesion: (SesionCiudadano) -> Unit,
    alCambiarTab: (String) -> Unit,
    alCerrarSesion: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    var actualizando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mi Perfil", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            BarraInferiorCiudadano(tabActual = "profile", alSeleccionarTab = alCambiarTab)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(sesion.nombreCompleto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    FilaDatoIcono("DNI", sesion.dni)
                    FilaDatoIcono("Correo", sesion.email)
                    FilaDatoIcono("Zona actual", sesion.zonaNombre)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Cambiar zona asignada", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = menuAbierto,
                onExpandedChange = { if (!actualizando) menuAbierto = !menuAbierto }
            ) {
                OutlinedTextField(
                    value = sesion.zonaNombre,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAbierto) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false }
                ) {
                    zonas.forEach { zona ->
                        DropdownMenuItem(
                            text = { Text(zona.nombre) },
                            onClick = {
                                menuAbierto = false
                                if (zona.id != sesion.zonaId) {
                                    actualizando = true
                                    scope.launch {
                                        try {
                                            val nueva = withContext(Dispatchers.IO) {
                                                ApiCiudadano.actualizarZona(sesion.token, zona.id)
                                            }
                                            alActualizarSesion(nueva)
                                            mensaje = "Zona cambiada a ${zona.nombre}"
                                        } catch (ex: Exception) {
                                            mensaje = ApiCiudadano.mensajeDeError(ex)
                                        } finally {
                                            actualizando = false
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (mensaje.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(mensaje, color = Color(0xFF0D6EFD), style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) { ApiCiudadano.logout(sesion.token) }
                        alCerrarSesion()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cerrar Sesión", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}