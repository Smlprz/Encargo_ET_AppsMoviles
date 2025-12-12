package com.example.ventasarriendos.data.api.models

data class ServicioRequest(
    val nombre: String,
    val precio: Double,
    val descripcion: String?,
    val duracion: String
)