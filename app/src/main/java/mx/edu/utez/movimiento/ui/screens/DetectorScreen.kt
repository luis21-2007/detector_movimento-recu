package mx.edu.utez.movimiento.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utez.movimiento.data.local.entity.MovimientoEntity
import mx.edu.utez.movimiento.ui.viewmodels.DetectorViewModel
import java.util.Locale
import kotlin.collections.isNotEmpty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectorScreen(viewModel: DetectorViewModel) {
    val state by viewModel.uiState.collectAsState()
    val historial by viewModel.historial.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detector de Movimiento") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Indicador principal de Fuerza G
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.umbralSuperado) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Fuerza G",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f", state.fuerzaG),
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "m/s²",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (state.umbralSuperado) "¡UMBRAL SUPERADO!" else "En reposo / Normal",
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.umbralSuperado) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }

            // 2. Control de Sensibilidad (m/s²)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sensibilidad (Umbral): ${String.format(Locale.US, "%.1f", state.sensibilidad)} m/s²",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.sensibilidad,
                    onValueChange = { viewModel.actualizarSensibilidad(it) },
                    valueRange = 10.0f..35.0f,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("10.0 m/s² (Alta)", style = MaterialTheme.typography.bodySmall)
                    Text("35.0 m/s² (Baja)", style = MaterialTheme.typography.bodySmall)
                }
            }

            // 3. Banner de estado / Manejo de errores de conexión del POST
            state.mensajeEstadoApi?.let { mensaje ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.esErrorApi) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            Color(0xFFDFF6DD)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.esErrorApi) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (state.esErrorApi) MaterialTheme.colorScheme.error else Color(0xFF1E7E34)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                            color = Color.Black
                        )
                        TextButton(onClick = { viewModel.limpiarMensajeApi() }) {
                            Text("OK")
                        }
                    }
                }
            }

            // 4. Botón Historial (Room BD Local)
            Button(
                onClick = { viewModel.toggleHistorial(true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = "Historial")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Historial (${historial.size})")
            }
        }

        // Modal Bottom Sheet para mostrar el historial guardado en Room
        if (state.mostrarHistorial) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleHistorial(false) }
            ) {
                HistorialSheetContent(
                    historial = historial,
                    onLimpiar = { viewModel.limpiarHistorial() }
                )
            }
        }
    }
}

@Composable
private fun HistorialSheetContent(
    historial: List<MovimientoEntity>,
    onLimpiar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registros en Room",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (historial.isNotEmpty()) {
                IconButton(onClick = onLimpiar) {
                    Icon(Icons.Default.Delete, contentDescription = "Limpiar historial")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (historial.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no hay movimientos registrados.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historial) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Fuerza G: ${String.format(Locale.US, "%.2f", item.fuerzaG)} m/s²",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Umbral: ${String.format(Locale.US, "%.1f", item.sensibilidad)} m/s²",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Fecha: ${item.fecha}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = if (item.enviadoApi) "API OK" else "Solo Local",
                                color = if (item.enviadoApi) Color(0xFF1E7E34) else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}