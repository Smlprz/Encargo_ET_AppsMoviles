package com.example.ventasarriendos.data.repository

import android.content.Context
import com.example.ventasarriendos.data.api.ApiClient
import com.example.ventasarriendos.data.api.models.PedidoRequest
import com.example.ventasarriendos.data.local.database.AppDatabase
import com.example.ventasarriendos.data.local.entity.PedidoEntity
import com.example.ventasarriendos.data.model.Pedido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PedidoRepository private constructor(context: Context) {

    private val pedidoDao = AppDatabase.getInstance(context).pedidoDao()
    private val apiService = ApiClient.apiService
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // StateFlow para los pedidos en memoria
    private val _pedidosState = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidosState: StateFlow<List<Pedido>> = _pedidosState

    init {
        // Cargar pedidos iniciales en una corrutina
        repositoryScope.launch {
            cargarPedidosIniciales()
        }
    }

    private suspend fun cargarPedidosIniciales() {
        // Cargar de la base de datos local al iniciar
        try {
            val pedidos = pedidoDao.getAll().map { it.toDomain() }
            _pedidosState.value = pedidos
        } catch (e: Exception) {
            _pedidosState.value = emptyList()
        }
    }

    suspend fun crearPedido(usuarioEmail: String, productoIds: List<Int>, total: Double): Pedido? {
        return try {
            // Primero intentar con la API
            val request = PedidoRequest(usuarioEmail, productoIds, total)
            val response = apiService.crearPedido(request)

            if (response.isSuccessful) {
                val pedidoResponse = response.body()
                pedidoResponse?.let {
                    val pedido = it.toDomain()
                    // Guardar en base de datos local
                    pedidoDao.insert(pedido.toEntity())
                    // Actualizar estado
                    actualizarEstadoPedidos()
                    pedido
                }
            } else {
                // Fallback: crear localmente
                crearPedidoLocal(usuarioEmail, total)
            }
        } catch (e: Exception) {
            // Fallback: crear localmente
            crearPedidoLocal(usuarioEmail, total)
        }
    }

    private suspend fun crearPedidoLocal(usuarioEmail: String, total: Double): Pedido? {
        return try {
            val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val nuevoId = getNextId()

            val pedidoEntity = PedidoEntity(
                id = nuevoId,
                usuarioEmail = usuarioEmail,
                total = total,
                fecha = fecha
            )

            pedidoDao.insert(pedidoEntity)
            val pedido = pedidoEntity.toDomain()

            // Actualizar estado
            actualizarEstadoPedidos()

            pedido
        } catch (e: Exception) {
            null
        }
    }

    suspend fun obtenerPedidosPorUsuario(email: String): List<Pedido> {
        return try {
            // Primero intentar con la API
            val response = apiService.obtenerPedidosPorUsuario(email)
            if (response.isSuccessful) {
                val pedidosAPI = response.body() ?: emptyList()

                // Guardar en base de datos local para caché
                // Usamos insertAll para mejor rendimiento si existe, o insert individual
                pedidoDao.insertAll(pedidosAPI.map { it.toEntity() })
                
                // Actualizar el estado global también para reflejar los nuevos datos
                actualizarEstadoPedidos()

                pedidosAPI.map { it.toDomain() }
            } else {
                // Fallback: obtener de base de datos local
                pedidoDao.getByUsuario(email).map { it.toDomain() }
            }
        } catch (e: Exception) {
            // Fallback: obtener de base de datos local
            pedidoDao.getByUsuario(email).map { it.toDomain() }
        }
    }

    suspend fun obtenerPedidos(): List<Pedido> {
        return try {
            // Primero intentar con la API
            val response = apiService.obtenerPedidos()
            if (response.isSuccessful) {
                val pedidosAPI = response.body() ?: emptyList()

                // Sincronizar con base de datos local
                sincronizarPedidosLocal(pedidosAPI)

                pedidosAPI.map { it.toDomain() }
            } else {
                // Fallback: obtener de base de datos local
                pedidoDao.getAll().map { it.toDomain() }
            }
        } catch (e: Exception) {
            // Fallback: obtener de base de datos local
            pedidoDao.getAll().map { it.toDomain() }
        }
    }

    private suspend fun sincronizarPedidosLocal(pedidosAPI: List<com.example.ventasarriendos.data.api.models.PedidoResponse>) {
        try {
            // Limpiar y actualizar
            pedidoDao.deleteAll()
            pedidoDao.insertAll(pedidosAPI.map { it.toEntity() })
            actualizarEstadoPedidos()
        } catch (e: Exception) {
            // Ignorar error de sincronización
        }
    }

    suspend fun obtenerPedido(id: Int): Pedido? {
        return try {
            // Primero intentar con la API
            val response = apiService.obtenerPedido(id)
            if (response.isSuccessful) {
                response.body()?.toDomain()?.also { pedido ->
                    // Guardar en caché local
                    pedidoDao.insert(pedido.toEntity())
                    actualizarEstadoPedidos()
                }
            } else {
                // Fallback: obtener de base de datos local
                pedidoDao.getById(id)?.toDomain()
            }
        } catch (e: Exception) {
            // Fallback: obtener de base de datos local
            pedidoDao.getById(id)?.toDomain()
        }
    }

    suspend fun eliminarPedido(id: Int): Boolean {
        return try {
            // Primero intentar con la API
            val response = apiService.eliminarPedido(id)
            if (response.isSuccessful || response.code() == 404) {
                // Eliminar de base de datos local también
                pedidoDao.delete(id)
                actualizarEstadoPedidos()
                true
            } else {
                // Intentar eliminar localmente si falla la red (optimista)
                pedidoDao.delete(id)
                actualizarEstadoPedidos()
                true
            }
        } catch (e: Exception) {
            // Si hay error de conexión, eliminamos localmente
            pedidoDao.delete(id)
            actualizarEstadoPedidos()
            true
        }
    }

    // Método para obtener Flow de pedidos (para Compose/UI)
    fun getPedidosFlow(): Flow<List<Pedido>> {
        // Crear un Flow que emita cuando cambien los pedidos
        return _pedidosState
    }

    // Método para obtener Flow de pedidos por usuario
    fun getPedidosPorUsuarioFlow(email: String): Flow<List<Pedido>> {
        return _pedidosState.map { pedidos ->
            pedidos.filter { it.usuarioEmail == email }
        }
    }

    suspend fun syncPedidosDesdeAPI() {
        try {
            val response = apiService.obtenerPedidos()
            if (response.isSuccessful) {
                val pedidosAPI = response.body() ?: emptyList()
                sincronizarPedidosLocal(pedidosAPI)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun getNextId(): Int {
        return try {
            val pedidos = pedidoDao.getAll()
            val maxId = pedidos.maxOfOrNull { it.id } ?: 0
            maxId + 1
        } catch (e: Exception) {
            1
        }
    }

    private suspend fun actualizarEstadoPedidos() {
        try {
            val pedidos = pedidoDao.getAll().map { it.toDomain() }
            _pedidosState.value = pedidos
        } catch (e: Exception) {
            // Mantener el estado actual si hay error
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PedidoRepository? = null

        fun getInstance(context: Context): PedidoRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PedidoRepository(context).also { INSTANCE = it }
            }
        }
    }
}

// Funciones de extensión para conversiones
fun PedidoEntity.toDomain(): Pedido = Pedido(
    id = id,
    usuarioEmail = usuarioEmail ?: "",
    total = total,
    fecha = fecha
)

fun Pedido.toEntity(): PedidoEntity = PedidoEntity(
    id = id,
    usuarioEmail = usuarioEmail,
    total = total,
    fecha = fecha
)

fun com.example.ventasarriendos.data.api.models.PedidoResponse.toDomain(): Pedido = Pedido(
    id = id,
    usuarioEmail = usuarioEmail ?: "",
    total = total,
    fecha = fecha
)

fun com.example.ventasarriendos.data.api.models.PedidoResponse.toEntity(): PedidoEntity = PedidoEntity(
    id = id,
    usuarioEmail = usuarioEmail,
    total = total,
    fecha = fecha
)
