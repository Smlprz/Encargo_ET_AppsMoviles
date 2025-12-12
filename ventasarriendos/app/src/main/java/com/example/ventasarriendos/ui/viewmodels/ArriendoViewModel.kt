package com.example.ventasarriendos.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.ventasarriendos.data.model.Arriendo
import com.example.ventasarriendos.data.repository.ArriendoRepository

class ArriendoViewModel(context: Context) : ViewModel() {
    private val arriendoRepository = ArriendoRepository.getInstance(context)

    private val _arriendos = MutableStateFlow<List<Arriendo>>(emptyList())
    val arriendos: StateFlow<List<Arriendo>> = _arriendos

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarArriendos()
    }

    fun cargarArriendos() {
        viewModelScope.launch {
            try {
                val listaArriendos = arriendoRepository.obtenerArriendos()
                _arriendos.value = listaArriendos
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al cargar arriendos: ${e.message}"
                _arriendos.value = emptyList()
            }
        }
    }

    suspend fun agregarArriendo(arriendo: Arriendo): Boolean {
        return try {
            val exito = arriendoRepository.crearArriendo(arriendo)
            if (exito) {
                cargarArriendos()
            }
            exito
        } catch (e: Exception) {
            _error.value = "Error al agregar arriendo: ${e.message}"
            false
        }
    }

    suspend fun actualizarArriendo(arriendo: Arriendo): Boolean {
        return try {
            val exito = arriendoRepository.actualizarArriendo(arriendo)
            if (exito) {
                cargarArriendos()
            }
            exito
        } catch (e: Exception) {
            _error.value = "Error al actualizar arriendo: ${e.message}"
            false
        }
    }

    suspend fun eliminarArriendo(id: Int): Boolean {
        return try {
            val exito = arriendoRepository.eliminarArriendo(id)
            if (exito) {
                cargarArriendos()
            }
            exito
        } catch (e: Exception) {
            _error.value = "Error al eliminar arriendo: ${e.message}"
            false
        }
    }
}