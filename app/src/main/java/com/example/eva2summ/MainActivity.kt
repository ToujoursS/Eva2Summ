package com.example.eva2summ

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eva2summ.ui.theme.Eva2SummTheme
import com.example.eva2summ.vistas.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        auth = Firebase.auth

        setContent {
            Eva2SummTheme {
                AppNavigation(auth)
            }
        }
    }
}

enum class BottomBarDestination(val route: String, val label: String, val icon: ImageVector) {
    MENU("menu", "Menú", Icons.Filled.Home),
    PROFILE("profile", "Perfil", Icons.Filled.AccountCircle),
    QR_SCANNER("qr_scanner", "Escanear", Icons.Filled.QrCodeScanner),
    ADMIN("admin", "Admin", Icons.Filled.AdminPanelSettings)
}

@Composable
fun AppNavigation(auth: FirebaseAuth) {
    val navController = rememberNavController()

    val bottomBarScreens = BottomBarDestination.values().map { it.route }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomBarScreens

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomBarDestination.values().forEach { dest ->
                        val isSelected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController = navController, startDestination = "login", modifier = Modifier.padding(padding)) {
            // Pantallas sin barra de navegación
            composable("login") { LoginScreen(navController, auth) }
            composable("register") { RegisterScreen(navController, auth) }

            // Pantallas CON barra de navegación
            composable(BottomBarDestination.MENU.route) { MenuScreen(navController) }
            composable(BottomBarDestination.PROFILE.route) { ProfileScreen(navController) }
            composable(BottomBarDestination.QR_SCANNER.route) { QrScannerScreen() }
            
            // El destino "admin" ahora es la pantalla de autenticación
            composable(BottomBarDestination.ADMIN.route) { AdminAuthScreen(navController) }
            // La pantalla de control real tiene una ruta separada
            composable("admin_control") { AdminScreen(navController) }
        }
    }
}
