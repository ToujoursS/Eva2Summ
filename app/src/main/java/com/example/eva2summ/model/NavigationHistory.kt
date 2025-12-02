package com.example.eva2summ.model

import com.google.firebase.Timestamp

/**
 * Representa una entrada en el historial de navegación en Firestore.
 */
data class NavigationHistory(
    val userId: String? = null,      // ID del usuario que envió el comando
    val destination: String? = null, // El destino (ej: "Baños Piso 1")
    val timestamp: Timestamp? = null // La fecha y hora del evento
)
