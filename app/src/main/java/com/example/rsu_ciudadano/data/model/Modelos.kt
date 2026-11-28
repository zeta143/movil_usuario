package com.example.rsu_ciudadano.data.model

data class PuntoCoordenada(
    val latitud: Double,
    val longitud: Double,
    val hora: String = ""
)

data class ZonaMovil(
    val id: Long,
    val nombre: String,
    val distrito: String,
    val descripcion: String,
    val coordenadas: List<PuntoCoordenada> = emptyList()
)

data class SesionCiudadano(
    val token: String,
    val id: Long,
    val dni: String,
    val nombres: String,
    val apellidos: String,
    val nombreCompleto: String,
    val email: String,
    val zonaId: Long,
    val zonaNombre: String
)

data class ProgramacionCiudadano(
    val id: Long,
    val fecha: String,
    val estado: String,
    val zona: String,
    val turno: String,
    val horaInicio: String,
    val horaFin: String,
    val vehiculo: String,
    val conductor: String = "",
    val ayudantes: List<String> = emptyList(),
    val poligonoZona: List<PuntoCoordenada> = emptyList(),
    val recorridoId: Long? = null,
    val recorridoEstado: String? = null
)

data class SeguimientoRecorrido(
    val id: Long,
    val estado: String, // "en_curso" | "completado"
    val fecha: String,
    val horaInicio: String,
    val segundosTranscurridos: Long,
    val zona: String,
    val vehiculo: String,
    val turno: String,
    val poligonoZona: List<PuntoCoordenada>,
    val coordenadas: List<PuntoCoordenada>,
    val ubicacionCamion: PuntoCoordenada?,
    val yaCalificado: Boolean
)

data class RecorridoHistorialCiudadano(
    val id: Long,
    val fecha: String,
    val estado: String,
    val zona: String,
    val turno: String,
    val promedioEstrellas: Double,
    val totalCalificaciones: Int
)

data class CalificacionInfo(
    val estrellas: Int,
    val comentario: String?
)

data class DetalleRecorridoCiudadano(
    val id: Long,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val turno: String,
    val zona: String,
    val vehiculo: String,
    val conductor: String,
    val ayudantes: List<String>,
    val coordenadas: List<PuntoCoordenada>,
    val miCalificacion: CalificacionInfo?,
    val promedioEstrellas: Double
)