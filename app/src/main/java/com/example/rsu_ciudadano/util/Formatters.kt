package com.example.rsu_ciudadano.util

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val localeEs = Locale.Builder().setLanguage("es").setRegion("PE").build()

fun fechaLegible(fechaIso: String): String = runCatching {
    val fecha = LocalDate.parse(fechaIso.take(10))
    val diaSemana = fecha.dayOfWeek.getDisplayName(TextStyle.FULL, localeEs)
        .replaceFirstChar { it.titlecase(localeEs) }
    String.format(localeEs, "%s, %02d/%02d/%04d", diaSemana, fecha.dayOfMonth, fecha.monthValue, fecha.year)
}.getOrDefault(fechaIso)

fun partesFechaCaja(fechaIso: String): Triple<String, String, String> = runCatching {
    val fecha = LocalDate.parse(fechaIso.take(10))
    val dia = String.format(Locale.US, "%02d", fecha.dayOfMonth)
    val mes = fecha.month.getDisplayName(TextStyle.SHORT, localeEs)
        .replace(".", "")
        .uppercase(localeEs)
    val anio = fecha.year.toString()
    Triple(dia, mes, anio)
}.getOrDefault(Triple("--", "---", "----"))

fun horasCortas(inicio: String, fin: String): String {
    val i = inicio.take(5)
    val f = fin.take(5)
    return if (i.isNotBlank() && f.isNotBlank()) "($i - $f)" else ""
}

fun formatearCronometro(segundos: Long): String {
    val h = segundos / 3600
    val m = (segundos % 3600) / 60
    val s = segundos % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}