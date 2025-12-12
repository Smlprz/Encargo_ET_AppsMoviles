package com.example.ventasarriendos.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ArriendoViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArriendoViewModel::class.java)) {
            return ArriendoViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}