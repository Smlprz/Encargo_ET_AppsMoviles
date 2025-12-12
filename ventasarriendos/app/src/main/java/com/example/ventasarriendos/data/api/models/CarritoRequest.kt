package com.example.ventasarriendos.data.api.models

data class CarritoRequest(
    val usuarioId: Int,
    val productoId: Int,
    val cantidad: Int
)