package com.example.ventasarriendos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servicios")
data class ServicioEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String?,
    val duracion: String // Cambiado
)