package com.example.eva2summ.api

import retrofit2.http.Body
import retrofit2.http.POST

// --- Peticiones ---
data class NavigationRequest(val destination: String)
data class MoveRequest(val direction: String) // "forward", "backward", "left", "right", "stop"


// --- Interfaz de la API ---
interface RobotApiService {

    /**
     * Envía un destino de alto nivel para la navegación (ej: "Recepción").
     */
    @POST("/navigate")
    suspend fun sendNavigationCommand(@Body request: NavigationRequest)

    /**
     * Envía un comando de movimiento directo al robot.
     */
    @POST("/move")
    suspend fun sendMoveCommand(@Body request: MoveRequest)
}
