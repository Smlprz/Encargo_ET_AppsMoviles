package com.example.ventasarriendos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey val id: Int,
    val usuarioEmail: String?,
    val total: Double,
    val fecha: String?
)