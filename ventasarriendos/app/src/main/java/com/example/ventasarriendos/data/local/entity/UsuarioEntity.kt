package com.example.ventasarriendos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val id: Int,
    val email: String,
    val password: String,
    val nombre: String,
    val rol: String
)