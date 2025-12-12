package com.example.ventasarriendos.data.api.models

data class ArriendoRequest(
    val nombre: String,
    val precioPorDia: Double,
    val descripcion: String?,
    val disponible: Boolean
)