package com.example.rsu_ciudadano.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.data.model.SesionCiudadano
import com.example.rsu_ciudadano.data.model.ZonaMovil
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistroCiudadano(
    zonas: List<ZonaMovil>,
    zonaSeleccionada: ZonaMovil?,
    alSeleccionarZona: (ZonaMovil) -> Unit,
    alAbrirSelectorMapaZona: () -> Unit,
    onRegistroCorrecto: (SesionCiudadano) -> Unit,
    alVolverLogin: () -> Unit
) {
    var dni by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var menuZonasAbierto by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Surface(color = Color(0xFF0D6EFD)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = alVolverLogin) {
                        Text("‹ Volver", color = Color.White)
                    }
                    Text(
                        "Registro de Ciudadano",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("RSU Ciudadano", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0D6EFD))
                Text("Juntos por una ciudad más limpia", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = dni,
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { dni = it; error = "" } },
                    label = { Text("DNI (8 dígitos)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = nombres,
                    onValueChange = { nombres = it; error = "" },
                    label = { Text("Nombres") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = apellidos,
                    onValueChange = { apellidos = it; error = "" },
                    label = { Text("Apellidos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = "" },
                    label = { Text("Correo Electrónico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = "" },
                    label = { Text("Contraseña (mín. 6 caracteres)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                ExposedDropdownMenuBox(
                    expanded = menuZonasAbierto,
                    onExpandedChange = { menuZonasAbierto = !menuZonasAbierto }
                ) {
                    OutlinedTextField(
                        value = zonaSeleccionada?.nombre ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Zona") },
                        placeholder = { Text("Seleccione su zona") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuZonasAbierto) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuZonasAbierto,
                        onDismissRequest = { menuZonasAbierto = false }
                    ) {
                        zonas.forEach { z ->
                            DropdownMenuItem(
                                text = { Text(z.nombre) },
                                onClick = {
                                    alSeleccionarZona(z)
                                    menuZonasAbierto = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = alAbrirSelectorMapaZona,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("📍 Encontrar mi zona por ubicación GPS")
                }

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        val zona = zonaSeleccionada ?: return@Button
                        cargando = true
                        error = ""
                        scope.launch {
                            try {
                                val sesion = withContext(Dispatchers.IO) {
                                    ApiCiudadano.registrar(dni, nombres, apellidos, email, password, zona.id)
                                }
                                onRegistroCorrecto(sesion)
                            } catch (ex: Exception) {
                                error = ApiCiudadano.mensajeDeError(ex)
                            } finally {
                                cargando = false
                            }
                        }
                    },
                    enabled = !cargando && dni.length == 8 && nombres.isNotBlank() && apellidos.isNotBlank() && email.isNotBlank() && password.length >= 6 && zonaSeleccionada != null,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D6EFD))
                ) {
                    if (cargando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Registrarse", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}