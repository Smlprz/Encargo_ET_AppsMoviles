package com.example.ventasarriendos.data.api.models

import java.time.LocalDateTime

data class PedidoResponse(
    val id: Int,
    val usuarioEmail: String,
    val total: Double,
    val fecha: String? // LocalDateTime convertido a String
)