package com.example.ventasarriendos.data.api.models

import com.google.gson.annotations.SerializedName

data class UsuarioResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("rol")
    val rol: String
)