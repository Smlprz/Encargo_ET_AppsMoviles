package com.example.ventasarriendos.data.model

data class Servicio(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String?,
    val duracion: String
)