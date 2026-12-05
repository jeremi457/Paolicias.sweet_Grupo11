package com.example.myappnavigation.ui.screen

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myappnavigation.data.remote.AgendaDto
import com.example.myappnavigation.data.session.SesionActual
import com.example.myappnavigation.ui.viewmodel.StaffAgendaViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun StaffAgendaScreen(
    onBackClick: (() -> Unit)? = null,
    onCerrarSesionClick: () -> Unit = {},
    viewModel: StaffAgendaViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarAgenda()
    }

    Scaffold(containerColor = Color(0xFFF5F6FA)) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Encabezado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF4C5BF5),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(vertical = 20.dp, horizontal = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBackClick != null) {
                        Text(
                            text = "<",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .clickable { onBackClick() }
                                .padding(end = 16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Agenda de eventos",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Hola, ${SesionActual.nombre ?: "equipo"}",
                            fontSize = 14.sp,
                            color = Color(0xFFDDE1FF)
                        )
                    }
                }
            }

            // Lista de eventos agrupados por día
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (viewModel.cargando) {
                    Text(text = "Cargando agenda...", color = Color.Gray)
                }
                viewModel.errorMessage?.let { mensaje ->
                    Text(text = mensaje, color = Color.Red)
                }
                if (viewModel.eventos.isEmpty() && !viewModel.cargando && viewModel.errorMessage == null) {
                    Text(text = "No hay eventos confirmados próximos.", color = Color.Gray)
                }
                viewModel.eventos.groupBy { it.fecha }.forEach { (fecha, delDia) ->
                    Text(
                        text = fechaLegible(fecha),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2A6B)
                    )
                    delDia.forEach { evento -> TarjetaEvento(evento) }
                }
            }

            // Acciones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.cargarAgenda() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C5BF5)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(text = "Actualizar", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { compartirAgenda(context, viewModel.eventos) },
                    enabled = viewModel.eventos.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEEF0FE)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(text = "Compartir", color = Color(0xFF4C5BF5), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onCerrarSesionClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE9EE)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(text = "Salir", color = Color(0xFFE5566F), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TarjetaEvento(evento: AgendaDto) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = evento.productoNombre,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2A6B),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = evento.horario,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4C5BF5)
            )
        }
        Text(text = "${evento.asistentes} asistentes", fontSize = 15.sp, color = Color.DarkGray)

        val observaciones = evento.observaciones
        if (!observaciones.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF3DD), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Observaciones: $observaciones",
                    fontSize = 14.sp,
                    color = Color(0xFF6B4A0A)
                )
            }
        } else {
            Text(text = "Sin observaciones", fontSize = 13.sp, color = Color.Gray)
        }
    }
}

// "2026-12-20" -> "Domingo 20 de diciembre" (SimpleDateFormat funciona desde la API 23)
private fun fechaLegible(iso: String): String {
    return try {
        val origen = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
        val destino = SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es-CL"))
        destino.format(origen!!).replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        iso
    }
}

// Recurso nativo: selector de Android para compartir la agenda (WhatsApp, correo, etc.)
private fun compartirAgenda(context: Context, eventos: List<AgendaDto>) {
    val texto = eventos.joinToString(separator = "\n\n") { e ->
        val obs = e.observaciones?.takeIf { it.isNotBlank() } ?: "ninguna"
        "${fechaLegible(e.fecha)} · ${e.horario}\n" +
                "${e.productoNombre} · ${e.asistentes} asistentes\n" +
                "Observaciones: $obs"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Agenda Paolicias.Sweet")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir agenda"))
}