package com.example.ventasarriendos.data.api.models

data class CarritoItemResponse(
    val id: Int,
    val usuarioId: Int,
    val productoId: Int,
    val productoNombre: String,
    val productoPrecio: Double,
    val cantidad: Int,
    val subtotal: Double
)