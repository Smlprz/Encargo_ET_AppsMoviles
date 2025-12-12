package com.example.ventasarriendos.data.repository

import android.content.Context
import com.example.ventasarriendos.data.api.ApiClient
import com.example.ventasarriendos.data.api.models.ServicioRequest
import com.example.ventasarriendos.data.local.database.AppDatabase
import com.example.ventasarriendos.data.local.entity.ServicioEntity
import com.example.ventasarriendos.data.model.Servicio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ServicioRepository private constructor(context: Context) {

    private val servicioDao = AppDatabase.getInstance(context).servicioDao()
    private val apiService = ApiClient.apiService

    suspend fun obtenerServicios(): List<Servicio> {
        return try {
            val response = apiService.obtenerServicios()
            if (response.isSuccessful) {
                val serviciosAPI = response.body() ?: emptyList()
                serviciosAPI.map { it.toDomain() }
            } else {
                val serviciosLocal = servicioDao.getAllList()
                serviciosLocal.map { it.toDomain() }
            }
        } catch (e: Exception) {
            val serviciosLocal = servicioDao.getAllList()
            serviciosLocal.map { it.toDomain() }
        }
    }

    suspend fun obtenerServicio(id: Int): Servicio? {
        return try {
            val response = apiService.obtenerServicio(id)
            if (response.isSuccessful) {
                response.body()?.toDomain()
            } else {
                servicioDao.getById(id)?.toDomain()
            }
        } catch (e: Exception) {
            servicioDao.getById(id)?.toDomain()
        }
    }

    suspend fun crearServicio(servicio: Servicio): Boolean {
        return try {
            val request = ServicioRequest(
                nombre = servicio.nombre,
                precio = servicio.precio,
                descripcion = servicio.descripcion,
                duracion = servicio.duracion
            )
            val response = apiService.crearServicio(request)
            if (response.isSuccessful) {
                val servicioAPI = response.body()
                servicioAPI?.let {
                    servicioDao.insert(it.toEntity())
                }
                true
            } else {
                servicioDao.insert(servicio.toEntity())
                true
            }
        } catch (e: Exception) {
            servicioDao.insert(servicio.toEntity())
            true
        }
    }

    suspend fun actualizarServicio(servicio: Servicio): Boolean {
        return try {
            val request = ServicioRequest(
                nombre = servicio.nombre,
                precio = servicio.precio,
                descripcion = servicio.descripcion,
                duracion = servicio.duracion
            )
            val response = apiService.actualizarServicio(servicio.id, request)
            if (response.isSuccessful) {
                val servicioAPI = response.body()
                servicioAPI?.let {
                    servicioDao.update(it.toEntity())
                }
                true
            } else {
                servicioDao.update(servicio.toEntity())
                true
            }
        } catch (e: Exception) {
            servicioDao.update(servicio.toEntity())
            true
        }
    }

    suspend fun eliminarServicio(id: Int): Boolean {
        return try {
            val response = apiService.eliminarServicio(id)
            if (response.isSuccessful) {
                servicioDao.delete(id)
                true
            } else {
                servicioDao.delete(id)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun getServiciosFlow(): Flow<List<Servicio>> =
        servicioDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun syncServiciosDesdeAPI() {
        try {
            val response = apiService.obtenerServicios()
            if (response.isSuccessful) {
                val serviciosAPI = response.body() ?: emptyList()
                val serviciosEntity = serviciosAPI.map { it.toEntity() }
                servicioDao.deleteAll()
                servicioDao.insertAll(serviciosEntity)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ServicioRepository? = null

        fun getInstance(context: Context): ServicioRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ServicioRepository(context).also { INSTANCE = it }
            }
        }
    }
}

fun ServicioEntity.toDomain(): Servicio = Servicio(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    duracion = duracion
)

fun Servicio.toEntity(): ServicioEntity = ServicioEntity(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    duracion = duracion
)

fun com.example.ventasarriendos.data.api.models.ServicioResponse.toDomain(): Servicio = Servicio(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    duracion = duracion
)

fun com.example.ventasarriendos.data.api.models.ServicioResponse.toEntity(): ServicioEntity = ServicioEntity(
    id = id,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    duracion = duracion
)