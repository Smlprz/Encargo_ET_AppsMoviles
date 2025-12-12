package com.example.ventasarriendos.data.repository

import android.content.Context
import com.example.ventasarriendos.data.api.ApiClient
import com.example.ventasarriendos.data.api.models.ProductoRequest
import com.example.ventasarriendos.data.local.database.AppDatabase
import com.example.ventasarriendos.data.local.entity.ProductoEntity
import com.example.ventasarriendos.data.model.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductoRepository private constructor(context: Context) {

    private val productoDao = AppDatabase.getInstance(context).productoDao()
    private val apiService = ApiClient.apiService

    private val carrito = mutableListOf<Producto>()

    fun getProductosFlow(): Flow<List<Producto>> =
        productoDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun syncProductosDesdeAPI() {
        try {
            val response = apiService.obtenerProductos()
            if (response.isSuccessful) {
                val productosAPI = response.body() ?: emptyList()
                val productosEntity = productosAPI.map { it.toEntity() }
                productoDao.deleteAll()
                productoDao.insertAll(productosEntity)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getProductos(): List<Producto> {
        return try {
            val response = apiService.obtenerProductos()
            if (response.isSuccessful) {
                val productosAPI = response.body() ?: emptyList()
                productosAPI.map { it.toDomain() }
            } else {
                val roomProducts = productoDao.getAllList()
                roomProducts.map { it.toDomain() }
            }
        } catch (e: Exception) {
            val roomProducts = productoDao.getAllList()
            roomProducts.map { it.toDomain() }
        }
    }

    suspend fun getProductosConStock(): List<Producto> {
        return try {
            val response = apiService.obtenerProductosConStock()
            if (response.isSuccessful) {
                val productosAPI = response.body() ?: emptyList()
                productosAPI.map { it.toDomain() }
            } else {
                getProductos().filter { it.stock > 0 }
            }
        } catch (e: Exception) {
            getProductos().filter { it.stock > 0 }
        }
    }

    suspend fun getProducto(id: Int): Producto? {
        return try {
            val response = apiService.obtenerProducto(id)
            if (response.isSuccessful) {
                response.body()?.toDomain()
            } else {
                productoDao.getById(id)?.toDomain()
            }
        } catch (e: Exception) {
            productoDao.getById(id)?.toDomain()
        }
    }

    suspend fun addProducto(producto: Producto): Boolean {
        return try {
            val request = ProductoRequest(
                nombre = producto.nombre,
                precio = producto.precio,
                descripcion = producto.descripcion,
                stock = producto.stock
            )
            val response = apiService.crearProducto(request)
            if (response.isSuccessful) {
                val productoAPI = response.body()
                productoAPI?.let {
                    productoDao.insert(it.toEntity())
                }
                true
            } else {
                productoDao.insert(producto.toEntity())
                true
            }
        } catch (e: Exception) {
            productoDao.insert(producto.toEntity())
            true
        }
    }

    suspend fun updateProducto(producto: Producto): Boolean {
        return try {
            val request = ProductoRequest(
                nombre = producto.nombre,
                precio = producto.precio,
                descripcion = producto.descripcion,
                stock = producto.stock
            )
            val response = apiService.actualizarProducto(producto.id, request)
            if (response.isSuccessful) {
                val productoAPI = response.body()
                productoAPI?.let {
                    productoDao.update(it.toEntity())
                }
                true
            } else {
                productoDao.update(producto.toEntity())
                true
            }
        } catch (e: Exception) {
            productoDao.update(producto.toEntity())
            true
        }
    }

    suspend fun removeProducto(producto: Producto): Boolean {
        return try {
            val response = apiService.eliminarProducto(producto.id)
            if (response.isSuccessful) {
                productoDao.delete(producto.id)
                true
            } else {
                productoDao.delete(producto.id)
                true
            }
        } catch (e: Exception) {
            productoDao.delete(producto.id)
            true
        }
    }

    suspend fun reducirStock(productoId: Int): Boolean {
        return try {
            val response = apiService.reducirStock(productoId)
            if (response.isSuccessful) {
                val productoEntity = productoDao.getById(productoId)
                productoEntity?.let {
                    if (it.stock > 0) {
                        val updated = it.copy(stock = it.stock - 1)
                        productoDao.update(updated)
                        true
                    } else {
                        false
                    }
                } ?: false
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getNextId(): Int {
        val entities = productoDao.getAllList()
        val maxId = entities.maxOfOrNull { it.id } ?: 0
        return maxId + 1
    }

    fun getCarrito(): List<Producto> = carrito.toList()
    fun addToCarrito(producto: Producto) = carrito.add(producto)
    fun removeFromCarrito(producto: Producto) = carrito.remove(producto)
    fun clearCarrito() = carrito.clear()
    fun getTotalCarrito(): Double = carrito.sumOf { it.precio }

    companion object {
        @Volatile
        private var INSTANCE: ProductoRepository? = null

        fun getInstance(context: Context): ProductoRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ProductoRepository(context).also { INSTANCE = it }
            }
        }
    }
}

fun ProductoEntity.toDomain(): Producto = Producto(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    stock = stock
)

fun Producto.toEntity(): ProductoEntity = ProductoEntity(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    stock = stock
)

fun com.example.ventasarriendos.data.api.models.ProductoResponse.toDomain(): Producto = Producto(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    stock = stock
)

fun com.example.ventasarriendos.data.api.models.ProductoResponse.toEntity(): ProductoEntity = ProductoEntity(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    stock = stock
)