package com.example.ventasarriendos.data.api.models

data class ProductoResponse(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String,
    val stock: Int
)