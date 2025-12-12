package com.example.ventasarriendos.data.api.models

data class RegistroRequest(
    val email: String,
    val password: String,
    val nombre: String,
    val rol: String
)