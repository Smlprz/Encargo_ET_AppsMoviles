package com.example.ventasarriendos.data.api.models

data class ServicioResponse(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String?,
    val duracion: String // Cambiado de duracionHoras a duracion
)