package com.example.ventasarriendos.data.model

data class Pedido(
    val id: Int,
    val usuarioEmail: String,
    val total: Double,
    val fecha: String?
)