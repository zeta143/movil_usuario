package com.example.rsu_ciudadano.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rsu_ciudadano.util.partesFechaCaja

@Composable
fun EstadoCentrado(mensaje: String, mostrandoCarga: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (mostrandoCarga) {
            CircularProgressIndicator()
            Spacer(Modifier.height(14.dp))
        }
        Text(mensaje, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun BadgeEstado(estado: String) {
    val (texto, fondo, colorTexto) = when (estado.lowercase()) {
        "en_curso" -> Triple("● En curso", Color(0xFFD1E7DD), Color(0xFF0F5132))
        "realizado", "completado", "finalizado" -> Triple("Finalizado", Color(0xFFD1E7DD), Color(0xFF0F5132))
        else -> Triple("Programado", Color(0xFFE7F1FF), Color(0xFF0D6EFD))
    }
    Surface(shape = RoundedCornerShape(20.dp), color = fondo) {
        Text(
            text = texto,
            color = colorTexto,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CajaFechaAzul(fechaIso: String) {
    val (dia, mes, anio) = partesFechaCaja(fechaIso)
    Column(
        modifier = Modifier
            .width(64.dp)
            .background(Color(0xFF0D6EFD), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(dia, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(mes, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Text(anio, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun FilaDatoIcono(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("$etiqueta: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}