package com.example.ventasarriendos.utils

import java.text.NumberFormat
import java.util.Locale

fun formatToCLP(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return format.format(value)
}