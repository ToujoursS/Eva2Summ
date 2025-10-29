package com.example.eva2summ.vistas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eva2summ.api.RobotIpManager
import kotlinx.coroutines.delay
import kotlin.random.Random

// la idea es que admin te muestre todos los sensores del robot
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(navController: NavController) {
    var distance by remember { mutableStateOf(0) }
    var ipAddress by remember { mutableStateOf(RobotIpManager.ipAddress) }
    val context = LocalContext.current

    // Simularemos que un sensor esta haciendo algo
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            distance = Random.nextInt(5, 200) // cambio a cm
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Administrador") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Configuración y Estado",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = ipAddress,
                onValueChange = { ipAddress = it },
                label = { Text("Dirección IP del Robot") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    RobotIpManager.ipAddress = ipAddress
                    Toast.makeText(context, "IP guardada: $ipAddress", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("Guardar IP")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Status del robot para admin
            StatusCard("ID del Robot Asistente", "Robot-002")
            StatusCard("Sensor de Proximidad 001", "$distance cm")
            StatusCard("Estado General del dispositivo", "✅ OK")
            ObstacleStatusCard(distance = distance)

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = { navController.popBackStack() }) {
                Text("Volver al Menú")
            }
        }
    }
}

@Composable
fun StatusCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ObstacleStatusCard(distance: Int) {
    val obstacleDetected = distance < 10
    val backgroundColor = if (obstacleDetected) Color(0xFFFFF0F0) else Color.Transparent
    val valueText = if (obstacleDetected) "¡SÍ!" else "No"
    val valueColor = if (obstacleDetected) Color.Red else Color.Unspecified

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Obstáculo (<10cm)",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
fun AdminPasswordDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        title = { Text(text = "Acceso para Administrador") },
        text = {
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = { onConfirmation(password) }
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text("Cancelar")
            }
        }
    )
}
