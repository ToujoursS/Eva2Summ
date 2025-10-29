package com.example.eva2summ.vistas

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eva2summ.api.NavigationRequest
import com.example.eva2summ.api.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController) {
    var selectedFloor by rememberSaveable { mutableStateOf<Int?>(null) }
    var navigationInProgress by rememberSaveable { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (showAdminDialog) {
        AdminPasswordDialog(
            onDismissRequest = { showAdminDialog = false },
            onConfirmation = { password ->
                if (password == "admin") {
                    showAdminDialog = false
                    navController.navigate("admin")
                } else {
                    Toast.makeText(context, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Menú Principal") },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Perfil de usuario"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (!navigationInProgress) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExtendedFloatingActionButton(
                        onClick = { showAdminDialog = true },
                        icon = { Icon(imageVector = Icons.Filled.AdminPanelSettings, contentDescription = "Admin Panel") },
                        text = { Text(text = "Robot_Admin") },
                    )
                    ExtendedFloatingActionButton(
                        onClick = { Toast.makeText(context, "Abriendo scanner QR...", Toast.LENGTH_SHORT).show() },
                        icon = { Icon(imageVector = Icons.Filled.QrCodeScanner, contentDescription = "Scanner QR") },
                        text = { Text(text = "Leer QR") },
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                navigationInProgress -> {
                    NavigationInProgressScreen(onBack = {
                        navigationInProgress = false
                        selectedFloor = null
                    })
                }
                selectedFloor == null -> {
                    FloorSelection(onFloorSelected = { floor -> selectedFloor = floor })
                }
                else -> {
                    LocationSelection(
                        floor = selectedFloor!!,
                        onBack = { selectedFloor = null },
                        onLocationSelected = { destination ->
                            coroutineScope.launch {
                                try {
                                    RetrofitClient.getInstance().sendNavigationCommand(
                                        NavigationRequest(destination = destination)
                                    )
                                    navigationInProgress = true
                                } catch (e: Exception) {
                                    Log.e("MenuScreen", "Error al enviar el comando", e)
                                    Toast.makeText(context, "Error: No se pudo conectar con el robot", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )
                }
            }

            if (!navigationInProgress) {
                // Botón para cerrar sesión y volver a autenticar
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Cerrando sesión...", Toast.LENGTH_SHORT).show()
                            navController.navigate("login") {
                                popUpTo("menu") { inclusive = true }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBC02D))
                    ) {
                        Text("Cerrar Sesión")
                    }
                    Spacer(modifier = Modifier.height(80.dp)) // Espacio para el FAB
                }
            }
        }
    }
}

@Composable
fun FloorSelection(onFloorSelected: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Selecciona un piso",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        val gradient = Brush.horizontalGradient(
            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
        )
        (1..4).forEach { floor ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(gradient)
                    .clickable { onFloorSelected(floor) }
            ) {
                Text(
                    text = "Piso $floor",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun LocationSelection(floor: Int, onBack: () -> Unit, onLocationSelected: (String) -> Unit) {
    val locations = when (floor) {
        1 -> listOf("Recepción", "Baños Piso 1", "Sala de espera")
        2 -> listOf("Laboratorio A", "Laboratorio B", "Exámenes")
        3 -> listOf("Biblioteca", "Auditorio", "Baños Piso 3")
        4 -> listOf("Oficinas Administrativas", "Sala de reuniones")
        else -> emptyList()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Piso $floor: Selecciona tu destino",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        val gradient = Brush.horizontalGradient(
            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
        )
        locations.forEach { location ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(gradient)
                    .clickable { onLocationSelected(location) }
            ) {
                Text(
                    text = location,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("Volver a seleccionar piso")
        }
    }
}

@Composable
fun NavigationInProgressScreen(onBack: () -> Unit) {
    var scale by remember { mutableFloatStateOf(0.5f) }
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ), label = "scaleAnimation"
    )

    LaunchedEffect(Unit) {
        scale = 1.2f
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🎉",
            fontSize = 100.sp,
            modifier = Modifier.scale(animatedScale)
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = "¡Unidad de robot en camino!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Siga las instrucciones en la pantalla del robot.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("Volver al menú")
        }
    }
}
