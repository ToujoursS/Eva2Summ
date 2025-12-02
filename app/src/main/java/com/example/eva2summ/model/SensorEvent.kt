package com.example.eva2summ.model

import com.google.firebase.Timestamp

/**
 * Representa un evento significativo del sensor, como la detección de un obstáculo.
 */
data class SensorEvent(
    val userId: String? = null,       // ID del usuario que controlaba el robot
    val eventType: String? = null,    // Ej: "OBSTACLE_DETECTED"
    val distance: Int? = null,        // La distancia que disparó el evento
    val timestamp: Timestamp? = null  // La fecha y hora del evento
)
