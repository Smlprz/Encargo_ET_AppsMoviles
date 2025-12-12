package com.example.ventasarriendos.data.api.models

data class ArriendoResponse(
    val id: Int,
    val nombre: String,
    val precioPorDia: Double,
    val descripcion: String?,
    val disponible: Boolean
)