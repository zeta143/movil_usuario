package com.example.rsu_ciudadano.data.network

import com.example.rsu_ciudadano.data.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

object ApiCiudadano {
    private const val API_BASE = "http://10.0.2.2:8000/api/ciudadano"

    private class ErrorApi(val codigo: Int, mensaje: String) : Exception(mensaje)

    private fun pedirApi(
        ruta: String,
        metodo: String = "GET",
        token: String? = null,
        cuerpo: JSONObject? = null
    ): JSONObject {
        val conexion = URL("$API_BASE$ruta").openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000
            conexion.instanceFollowRedirects = false
            conexion.setRequestProperty("Accept", "application/json")
            if (token != null) {
                conexion.setRequestProperty("Authorization", "Bearer $token")
            }
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conexion.outputStream.use { it.write(cuerpo.toString().toByteArray(Charsets.UTF_8)) }
            }

            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = flujo?.bufferedReader()?.use { it.readText() }.orEmpty()

            val json = runCatching { JSONObject(texto) }.getOrElse {
                throw ErrorApi(codigo, "Respuesta inválida del servidor (HTTP $codigo).")
            }

            if (codigo !in 200..299) {
                // Extraer primer error de validación de Laravel si existe
                val errors = json.optJSONObject("errors")
                val primerError = errors?.keys()?.asSequence()?.firstOrNull()?.let { key ->
                    errors.optJSONArray(key)?.optString(0)
                }
                val msg = primerError ?: campo(json, "message", "Error en la solicitud (HTTP $codigo).")
                throw ErrorApi(codigo, msg)
            }
            return json
        } finally {
            conexion.disconnect()
        }
    }

    private fun campo(obj: JSONObject?, nombre: String, defecto: String = "-"): String {
        if (obj == null || !obj.has(nombre) || obj.isNull(nombre)) return defecto
        return obj.optString(nombre).takeIf { it.isNotBlank() && it != "null" } ?: defecto
    }

    private fun parsearPuntos(arr: JSONArray?): List<PuntoCoordenada> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { c ->
                PuntoCoordenada(
                    latitud = c.optDouble("latitud"),
                    longitud = c.optDouble("longitud"),
                    hora = campo(c, "hora", "")
                )
            }
        }
    }

    private fun parsearZona(z: JSONObject): ZonaMovil = ZonaMovil(
        id = z.optLong("id"),
        nombre = campo(z, "nombre"),
        distrito = campo(z, "distrito", ""),
        descripcion = campo(z, "descripcion", ""),
        coordenadas = parsearPuntos(z.optJSONArray("coordenadas"))
    )

    private fun parsearSesion(token: String, c: JSONObject): SesionCiudadano = SesionCiudadano(
        token = token,
        id = c.optLong("id"),
        dni = campo(c, "dni"),
        nombres = campo(c, "nombres"),
        apellidos = campo(c, "apellidos"),
        nombreCompleto = campo(c, "nombre_completo"),
        email = campo(c, "email"),
        zonaId = c.optLong("zona_id"),
        zonaNombre = campo(c, "zona_nombre")
    )

    fun obtenerZonas(): List<ZonaMovil> {
        val res = pedirApi("/zonas")
        val arr = res.optJSONArray("zonas") ?: JSONArray()
        return (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let(::parsearZona) }
    }

    fun detectarZona(lat: Double, lng: Double): Pair<Boolean, ZonaMovil> {
        val cuerpo = JSONObject().apply {
            put("latitud", lat)
            put("longitud", lng)
        }
        val res = pedirApi("/detectar-zona", metodo = "POST", cuerpo = cuerpo)
        val dentro = res.optBoolean("dentro_de_poligono", false)
        val zonaJson = res.optJSONObject("zona") ?: throw IllegalStateException("No se encontró zona.")
        return Pair(dentro, parsearZona(zonaJson))
    }

    fun registrar(
        dni: String,
        nombres: String,
        apellidos: String,
        email: String,
        password: String,
        zonaId: Long
    ): SesionCiudadano {
        val cuerpo = JSONObject().apply {
            put("dni", dni)
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("email", email)
            put("password", password)
            put("zona_id", zonaId)
            put("device_name", "RSU Ciudadano Android")
        }
        val res = pedirApi("/registro", metodo = "POST", cuerpo = cuerpo)
        val token = campo(res, "token", "")
        val c = res.optJSONObject("ciudadano") ?: throw IllegalStateException("Datos incompletos.")
        return parsearSesion(token, c)
    }

    fun login(email: String, password: String): SesionCiudadano {
        val cuerpo = JSONObject().apply {
            put("email", email)
            put("password", password)
            put("device_name", "RSU Ciudadano Android")
        }
        val res = pedirApi("/login", metodo = "POST", cuerpo = cuerpo)
        val token = campo(res, "token", "")
        val c = res.optJSONObject("ciudadano") ?: throw IllegalStateException("Datos incompletos.")
        return parsearSesion(token, c)
    }

    fun actualizarZona(token: String, nuevaZonaId: Long): SesionCiudadano {
        val cuerpo = JSONObject().apply { put("zona_id", nuevaZonaId) }
        val res = pedirApi("/zona", metodo = "PUT", token = token, cuerpo = cuerpo)
        val c = res.optJSONObject("ciudadano") ?: throw IllegalStateException("Error al actualizar zona.")
        return parsearSesion(token, c)
    }

    fun logout(token: String) {
        runCatching { pedirApi("/logout", metodo = "POST", token = token) }
    }

    fun consultarProgramaciones(token: String, mes: Int? = null, anio: Int? = null): List<ProgramacionCiudadano> {
        val query = if (mes != null && anio != null) "?mes=$mes&anio=$anio" else ""
        val res = pedirApi("/programaciones$query", token = token)
        val arr = res.optJSONArray("programaciones") ?: JSONArray()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { p ->
                ProgramacionCiudadano(
                    id = p.optLong("id"),
                    fecha = campo(p, "fecha"),
                    estado = campo(p, "estado"),
                    zona = campo(p, "zona"),
                    turno = campo(p, "turno"),
                    horaInicio = campo(p, "hora_inicio", ""),
                    horaFin = campo(p, "hora_fin", ""),
                    vehiculo = campo(p, "vehiculo"),
                    recorridoId = if (p.isNull("recorrido_id")) null else p.optLong("recorrido_id"),
                    recorridoEstado = p.optString("recorrido_estado").takeIf { it.isNotBlank() && it != "null" }
                )
            }
        }
    }

    fun consultarDetalleProgramacion(token: String, id: Long): ProgramacionCiudadano {
        val res = pedirApi("/programaciones/$id", token = token)
        val p = res.optJSONObject("programacion") ?: throw IllegalStateException("Programación no encontrada.")
        val ayudantesArr = p.optJSONArray("ayudantes") ?: JSONArray()
        val ayudantes = (0 until ayudantesArr.length()).mapNotNull { ayudantesArr.optString(it).takeIf { s -> s.isNotBlank() } }

        return ProgramacionCiudadano(
            id = p.optLong("id"),
            fecha = campo(p, "fecha"),
            estado = campo(p, "estado"),
            zona = campo(p, "zona"),
            turno = campo(p, "turno"),
            horaInicio = campo(p, "hora_inicio", ""),
            horaFin = campo(p, "hora_fin", ""),
            vehiculo = campo(p, "vehiculo"),
            conductor = campo(p, "conductor", "Por asignar"),
            ayudantes = ayudantes,
            poligonoZona = parsearPuntos(p.optJSONArray("poligono_zona")),
            recorridoId = if (p.isNull("recorrido_id")) null else p.optLong("recorrido_id"),
            recorridoEstado = p.optString("recorrido_estado").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    fun consultarSeguimiento(token: String, recorridoId: Long): SeguimientoRecorrido {
        val res = pedirApi("/recorridos/$recorridoId/seguimiento", token = token)
        val r = res.optJSONObject("recorrido") ?: throw IllegalStateException("Seguimiento no disponible.")
        val camionJson = r.optJSONObject("ubicacion_camion")
        val ubicacionCamion = if (camionJson != null) {
            PuntoCoordenada(camionJson.optDouble("latitud"), camionJson.optDouble("longitud"))
        } else null

        return SeguimientoRecorrido(
            id = r.optLong("id"),
            estado = campo(r, "estado"),
            fecha = campo(r, "fecha"),
            horaInicio = campo(r, "hora_inicio"),
            segundosTranscurridos = r.optLong("segundos_transcurridos", 0L),
            zona = campo(r, "zona"),
            vehiculo = campo(r, "vehiculo"),
            turno = campo(r, "turno"),
            poligonoZona = parsearPuntos(r.optJSONArray("poligono_zona")),
            coordenadas = parsearPuntos(r.optJSONArray("coordenadas")),
            ubicacionCamion = ubicacionCamion,
            yaCalificado = r.optBoolean("ya_calificado", false)
        )
    }

    fun calificarRecorrido(token: String, recorridoId: Long, estrellas: Int, comentario: String) {
        val cuerpo = JSONObject().apply {
            put("estrellas", estrellas)
            if (comentario.isNotBlank()) put("comentario", comentario)
        }
        pedirApi("/recorridos/$recorridoId/calificar", metodo = "POST", token = token, cuerpo = cuerpo)
    }

    fun consultarHistorial(token: String): List<RecorridoHistorialCiudadano> {
        val res = pedirApi("/recorridos", token = token)
        val arr = res.optJSONArray("recorridos") ?: JSONArray()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { r ->
                RecorridoHistorialCiudadano(
                    id = r.optLong("id"),
                    fecha = campo(r, "fecha"),
                    estado = campo(r, "estado"),
                    zona = campo(r, "zona"),
                    turno = campo(r, "turno"),
                    promedioEstrellas = r.optDouble("promedio_estrellas", 0.0),
                    totalCalificaciones = r.optInt("total_calificaciones", 0)
                )
            }
        }
    }

    fun consultarDetalleRecorrido(token: String, recorridoId: Long): DetalleRecorridoCiudadano {
        val res = pedirApi("/recorridos/$recorridoId", token = token)
        val r = res.optJSONObject("recorrido") ?: throw IllegalStateException("Recorrido no encontrado.")
        val ayudantesArr = r.optJSONArray("ayudantes") ?: JSONArray()
        val ayudantes = (0 until ayudantesArr.length()).mapNotNull { ayudantesArr.optString(it).takeIf { s -> s.isNotBlank() } }

        val calJson = r.optJSONObject("mi_calificacion")
        val miCalificacion = if (calJson != null) {
            CalificacionInfo(
                estrellas = calJson.optInt("estrellas"),
                comentario = calJson.optString("comentario").takeIf { it.isNotBlank() && it != "null" }
            )
        } else null

        return DetalleRecorridoCiudadano(
            id = r.optLong("id"),
            fecha = campo(r, "fecha"),
            horaInicio = campo(r, "hora_inicio"),
            horaFin = campo(r, "hora_fin"),
            turno = campo(r, "turno"),
            zona = campo(r, "zona"),
            vehiculo = campo(r, "vehiculo"),
            conductor = campo(r, "conductor"),
            ayudantes = ayudantes,
            coordenadas = parsearPuntos(r.optJSONArray("coordenadas")),
            miCalificacion = miCalificacion,
            promedioEstrellas = r.optDouble("promedio_estrellas", 0.0)
        )
    }

    fun mensajeDeError(error: Exception): String = when (error) {
        is ErrorApi -> error.message ?: "Error del servidor."
        is SocketTimeoutException -> "La conexión tardó demasiado. Verifica que Laravel esté activo."
        else -> "No se pudo conectar con el servidor."
    }
}