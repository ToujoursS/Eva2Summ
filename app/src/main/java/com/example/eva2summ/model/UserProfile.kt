package com.example.eva2summ.model

/**
 * Representa el perfil de un usuario en Firestore.
 * Dejamos los campos como nulos por defecto para poder crear un objeto vacío
 * y que Firestore pueda mapearlo correctamente, incluso si faltan datos.
 */
data class UserProfile(
    val userId: String? = null, // ID de Firebase Auth
    val name: String? = null,
    val age: Int? = null
)
