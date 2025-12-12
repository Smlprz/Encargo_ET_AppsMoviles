package com.example.ventasarriendos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "arriendos")
data class ArriendoEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val precioPorDia: Double,
    val descripcion: String?,
    val disponible: Boolean
)