package com.example.ventasarriendos.data.api.models

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("usuario")
    val usuario: UsuarioResponse?,

    @SerializedName("message")
    val message: String? = null
)