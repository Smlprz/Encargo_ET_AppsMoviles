package com.example.ventasarriendos.data.model

data class Arriendo(
    val id: Int,
    val nombre: String,
    val precioPorDia: Double,
    val descripcion: String?,
    val disponible: Boolean
)