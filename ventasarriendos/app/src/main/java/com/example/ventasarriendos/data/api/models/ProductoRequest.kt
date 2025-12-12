package com.example.ventasarriendos.data.api.models

data class ProductoRequest(
    val nombre: String,
    val precio: Double,
    val descripcion: String,
    val stock: Int
)