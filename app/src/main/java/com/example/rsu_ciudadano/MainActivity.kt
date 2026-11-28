package com.example.rsu_ciudadano

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.rsu_ciudadano.data.model.SeguimientoRecorrido
import com.example.rsu_ciudadano.data.model.SesionCiudadano
import com.example.rsu_ciudadano.data.model.ZonaMovil
import com.example.rsu_ciudadano.data.network.ApiCiudadano
import com.example.rsu_ciudadano.ui.screens.auth.PantallaLoginCiudadano
import com.example.rsu_ciudadano.ui.screens.auth.PantallaRegistroCiudadano
import com.example.rsu_ciudadano.ui.screens.auth.PantallaSeleccionarZona
import com.example.rsu_ciudadano.ui.screens.history.PantallaDetalleRecorridoCiudadano
import com.example.rsu_ciudadano.ui.screens.history.PantallaHistorialCiudadano
import com.example.rsu_ciudadano.ui.screens.home.PantallaDetalleProgramacionCiudadano
import com.example.rsu_ciudadano.ui.screens.home.PantallaProgramacionesCiudadano
import com.example.rsu_ciudadano.ui.screens.profile.PantallaPerfilCiudadano
import com.example.rsu_ciudadano.ui.screens.tracking.PantallaCalificarServicio
import com.example.rsu_ciudadano.ui.screens.tracking.PantallaSeguimientoRecorrido
import com.example.rsu_ciudadano.ui.theme.RSU_CiudadanoTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RSU_CiudadanoTheme {
                var sesion by remember { mutableStateOf<SesionCiudadano?>(null) }
                var pantallaAuth by remember { mutableStateOf("login") } // login | register | pick_zone
                var pantallaApp by remember { mutableStateOf("home") } // home | detail | tracking | rate | history | history_detail | profile

                var zonas by remember { mutableStateOf<List<ZonaMovil>>(emptyList()) }
                var zonaRegistro by remember { mutableStateOf<ZonaMovil?>(null) }

                var programacionId by remember { mutableStateOf<Long?>(null) }
                var recorridoSeguimientoId by remember { mutableStateOf<Long?>(null) }
                var recorridoACalificar by remember { mutableStateOf<SeguimientoRecorrido?>(null) }
                var recorridoHistorialId by remember { mutableStateOf<Long?>(null) }

                // Cargar zonas públicas al iniciar la app
                LaunchedEffect(Unit) {
                    runCatching {
                        zonas = withContext(Dispatchers.IO) { ApiCiudadano.obtenerZonas() }
                    }
                }

                val actual = sesion
                if (actual == null) {
                    when (pantallaAuth) {
                        "register" -> PantallaRegistroCiudadano(
                            zonas = zonas,
                            zonaSeleccionada = zonaRegistro,
                            alSeleccionarZona = { zonaRegistro = it },
                            alAbrirSelectorMapaZona = { pantallaAuth = "pick_zone" },
                            onRegistroCorrecto = { nueva ->
                                sesion = nueva
                                pantallaApp = "home"
                            },
                            alVolverLogin = { pantallaAuth = "login" }
                        )
                        "pick_zone" -> PantallaSeleccionarZona(
                            zonaInicial = zonaRegistro,
                            alVolver = { pantallaAuth = "register" },
                            alConfirmarZona = { elegida ->
                                zonaRegistro = elegida
                                pantallaAuth = "register"
                            }
                        )
                        else -> PantallaLoginCiudadano(
                            onLoginCorrecto = { nueva ->
                                sesion = nueva
                                pantallaApp = "home"
                            },
                            onIrARegistro = { pantallaAuth = "register" }
                        )
                    }
                } else {
                    when (pantallaApp) {
                        "detail" -> PantallaDetalleProgramacionCiudadano(
                            token = actual.token,
                            programacionId = programacionId!!,
                            alVolver = { pantallaApp = "home" },
                            alVerSeguimiento = { recId ->
                                recorridoSeguimientoId = recId
                                pantallaApp = "tracking"
                            }
                        )
                        "tracking" -> PantallaSeguimientoRecorrido(
                            token = actual.token,
                            recorridoId = recorridoSeguimientoId!!,
                            alVolver = { pantallaApp = "detail" },
                            alIrACalificar = { seg ->
                                recorridoACalificar = seg
                                pantallaApp = "rate"
                            }
                        )
                        "rate" -> PantallaCalificarServicio(
                            token = actual.token,
                            recorrido = recorridoACalificar!!,
                            alVolver = { pantallaApp = "tracking" },
                            alCalificacionEnviada = {
                                recorridoACalificar = null
                                pantallaApp = "history"
                            }
                        )
                        "history" -> PantallaHistorialCiudadano(
                            token = actual.token,
                            alAbrirDetalleRecorrido = { recId ->
                                recorridoHistorialId = recId
                                pantallaApp = "history_detail"
                            },
                            alCambiarTab = { pantallaApp = it }
                        )
                        "history_detail" -> PantallaDetalleRecorridoCiudadano(
                            token = actual.token,
                            recorridoId = recorridoHistorialId!!,
                            alVolver = { pantallaApp = "history" }
                        )
                        "profile" -> PantallaPerfilCiudadano(
                            sesion = actual,
                            zonas = zonas,
                            alActualizarSesion = { sesion = it },
                            alCambiarTab = { pantallaApp = it },
                            alCerrarSesion = {
                                sesion = null
                                pantallaAuth = "login"
                            }
                        )
                        else -> PantallaProgramacionesCiudadano(
                            sesion = actual,
                            alAbrirDetalle = { id ->
                                programacionId = id
                                pantallaApp = "detail"
                            },
                            alCambiarTab = { pantallaApp = it }
                        )
                    }
                }
            }
        }
    }
}