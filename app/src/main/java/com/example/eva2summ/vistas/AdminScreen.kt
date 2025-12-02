package com.example.eva2summ.vistas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.eva2summ.api.RobotIpManager
import com.example.eva2summ.api.RobotSocketManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(navController: NavController) {
    var ipAddress by remember { mutableStateOf(RobotIpManager.ipAddress) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isConnected by RobotSocketManager.isConnected.collectAsState()
    val distance by RobotSocketManager.distance.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Panel de Administrador") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("Configuración de Conexión", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
            item { OutlinedTextField(value = ipAddress, onValueChange = { ipAddress = it }, label = { Text("Dirección IP del Robot") }, modifier = Modifier.fillMaxWidth()) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Button(onClick = {
                        RobotIpManager.ipAddress = ipAddress
                        RobotSocketManager.connect(ipAddress)
                    }) { Text("Conectar") }

                    Button(onClick = { RobotSocketManager.disconnect() }) { Text("Desconectar") }
                }
            }

            item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

            val connectionStatusText = if (isConnected) "✅ Conectado" else "❌ Desconectado"
            val distanceText = if (distance != -1) "$distance cm" else "N/A"

            item { StatusCard("Estado de Conexión", connectionStatusText) }
            item { StatusCard("Sensor de Proximidad", distanceText) }
            item { ObstacleStatusCard(distance = distance) }

            item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

            item { MovementControlCard(enabled = isConnected) { command -> RobotSocketManager.sendCommand(command) } }
            item {
                SequenceControlCard(enabled = isConnected) {
                    coroutineScope.launch {
                        Toast.makeText(context, "Iniciando secuencia: Baño Piso 1", Toast.LENGTH_SHORT).show()
                        RobotSocketManager.sendCommand('F')
                        delay(3000L)
                        RobotSocketManager.sendCommand('R')
                        delay(1500L)
                        RobotSocketManager.sendCommand('F')
                        delay(2000L)
                        RobotSocketManager.sendCommand('S')
                        Toast.makeText(context, "Secuencia completada", Toast.LENGTH_LONG).show()
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver al Menú")
                }
            }
        }
    }
}

// El resto de las funciones auxiliares no necesitan cambios

@Composable
fun MovementControlCard(enabled: Boolean, onMove: (Char) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Control Manual", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            IconButton(onClick = { onMove('F') }, enabled = enabled) { Icon(Icons.Default.ArrowUpward, "Avanzar", Modifier.size(48.dp)) }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                IconButton(onClick = { onMove('L') }, enabled = enabled) { Icon(Icons.Default.ArrowBack, "Izquierda", Modifier.size(48.dp)) }
                Button(onClick = { onMove('S') }, enabled = enabled, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.Stop, "Detener", Modifier.size(36.dp))
                }
                IconButton(onClick = { onMove('R') }, enabled = enabled) { Icon(Icons.Default.ArrowForward, "Derecha", Modifier.size(48.dp)) }
            }
            Spacer(Modifier.height(8.dp))
            IconButton(onClick = { onMove('B') }, enabled = enabled) { Icon(Icons.Default.ArrowDownward, "Retroceder", Modifier.size(48.dp)) }
        }
    }
}

@Composable
fun SequenceControlCard(enabled: Boolean, onRunSequence: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            Text("Secuencias Programadas", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRunSequence, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text("Ejecutar: Ir al Baño Piso 1") }
        }
    }
}

@Composable
fun StatusCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ObstacleStatusCard(distance: Int) {
    val obstacleDetected = distance in 0..14
    val backgroundColor = if (obstacleDetected) Color(0xFFFFF0F0) else Color.Transparent
    val valueText = if (obstacleDetected) "¡SÍ!" else "No"
    val valueColor = if (obstacleDetected) Color.Red else Color.Unspecified

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = backgroundColor)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(text = "Obstáculo (<15cm)", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = valueText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}
