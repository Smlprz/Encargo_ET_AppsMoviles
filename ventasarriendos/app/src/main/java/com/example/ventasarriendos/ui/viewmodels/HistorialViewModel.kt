package com.example.ventasarriendos.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.ventasarriendos.data.model.Pedido
import com.example.ventasarriendos.data.repository.PedidoRepository
import com.example.ventasarriendos.data.repository.UsuarioRepository

class HistorialViewModel(context: Context) : ViewModel() {

    private val pedidoRepository = PedidoRepository.getInstance(context)
    private val usuarioRepository = UsuarioRepository.getInstance(context)

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    init {
        cargarPedidos()
    }

    fun cargarPedidos() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val usuarioActual = usuarioRepository.getUsuarioActual()

                val listaPedidos = if (usuarioActual?.rol == com.example.ventasarriendos.data.model.RolUsuario.ADMINISTRADOR) {
                    pedidoRepository.obtenerPedidos()
                } else {
                    usuarioActual?.email?.let { email ->
                        pedidoRepository.obtenerPedidosPorUsuario(email)
                    } ?: emptyList()
                }
                _pedidos.value = listaPedidos
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error al cargar pedidos: ${e.message}"
                _pedidos.value = emptyList()
            } finally {
                _cargando.value = false
            }
        }
    }

    suspend fun crearPedido(usuarioEmail: String, productoIds: List<Int>, total: Double): Pedido? {
        return try {
            val pedido = pedidoRepository.crearPedido(usuarioEmail, productoIds, total)
            if (pedido != null) {
                cargarPedidos()
            }
            pedido
        } catch (e: Exception) {
            _error.value = "Error al crear pedido: ${e.message}"
            null
        }
    }

    fun limpiarError() {
        _error.value = null
    }
}