package com.example.ventasarriendos.data.api.models

data class PedidoRequest(
    val usuarioEmail: String,
    val productoIds: List<Int>,
    val total: Double
)