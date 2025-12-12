package com.example.ventasarriendos.data.repository

import android.content.Context
import com.example.ventasarriendos.data.api.ApiClient
import com.example.ventasarriendos.data.api.models.ArriendoRequest
import com.example.ventasarriendos.data.local.database.AppDatabase
import com.example.ventasarriendos.data.local.entity.ArriendoEntity
import com.example.ventasarriendos.data.model.Arriendo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArriendoRepository private constructor(context: Context) {

    private val arriendoDao = AppDatabase.getInstance(context).arriendoDao()
    private val apiService = ApiClient.apiService

    suspend fun obtenerArriendos(): List<Arriendo> {
        return try {
            val response = apiService.obtenerArriendos()
            if (response.isSuccessful) {
                val arriendosAPI = response.body() ?: emptyList()
                arriendosAPI.map { it.toDomain() }
            } else {
                val arriendosLocal = arriendoDao.getAllList()
                arriendosLocal.map { it.toDomain() }
            }
        } catch (e: Exception) {
            val arriendosLocal = arriendoDao.getAllList()
            arriendosLocal.map { it.toDomain() }
        }
    }

    suspend fun obtenerArriendo(id: Int): Arriendo? {
        return try {
            val response = apiService.obtenerArriendo(id)
            if (response.isSuccessful) {
                response.body()?.toDomain()
            } else {
                arriendoDao.getById(id)?.toDomain()
            }
        } catch (e: Exception) {
            arriendoDao.getById(id)?.toDomain()
        }
    }

    suspend fun crearArriendo(arriendo: Arriendo): Boolean {
        return try {
            val request = ArriendoRequest(
                nombre = arriendo.nombre,
                precioPorDia = arriendo.precioPorDia,
                descripcion = arriendo.descripcion,
                disponible = arriendo.disponible
            )
            val response = apiService.crearArriendo(request)
            if (response.isSuccessful) {
                val arriendoAPI = response.body()
                arriendoAPI?.let {
                    arriendoDao.insert(it.toEntity())
                }
                true
            } else {
                arriendoDao.insert(arriendo.toEntity())
                true
            }
        } catch (e: Exception) {
            arriendoDao.insert(arriendo.toEntity())
            true
        }
    }

    suspend fun actualizarArriendo(arriendo: Arriendo): Boolean {
        return try {
            val request = ArriendoRequest(
                nombre = arriendo.nombre,
                precioPorDia = arriendo.precioPorDia,
                descripcion = arriendo.descripcion,
                disponible = arriendo.disponible
            )
            val response = apiService.actualizarArriendo(arriendo.id, request)
            if (response.isSuccessful) {
                val arriendoAPI = response.body()
                arriendoAPI?.let {
                    arriendoDao.update(it.toEntity())
                }
                true
            } else {
                arriendoDao.update(arriendo.toEntity())
                true
            }
        } catch (e: Exception) {
            arriendoDao.update(arriendo.toEntity())
            true
        }
    }

    suspend fun eliminarArriendo(id: Int): Boolean {
        return try {
            val response = apiService.eliminarArriendo(id)
            if (response.isSuccessful) {
                arriendoDao.delete(id)
                true
            } else {
                arriendoDao.delete(id)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun getArriendosFlow(): Flow<List<Arriendo>> =
        arriendoDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun syncArriendosDesdeAPI() {
        try {
            val response = apiService.obtenerArriendos()
            if (response.isSuccessful) {
                val arriendosAPI = response.body() ?: emptyList()
                val arriendosEntity = arriendosAPI.map { it.toEntity() }
                arriendoDao.deleteAll()
                arriendoDao.insertAll(arriendosEntity)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ArriendoRepository? = null

        fun getInstance(context: Context): ArriendoRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ArriendoRepository(context).also { INSTANCE = it }
            }
        }
    }
}

fun ArriendoEntity.toDomain(): Arriendo = Arriendo(
    id = id,
    nombre = nombre,
    precioPorDia = precioPorDia,
    descripcion = descripcion,
    disponible = disponible
)

fun Arriendo.toEntity(): ArriendoEntity = ArriendoEntity(
    id = id,
    nombre = nombre,
    precioPorDia = precioPorDia,
    descripcion = descripcion,
    disponible = disponible
)

fun com.example.ventasarriendos.data.api.models.ArriendoResponse.toDomain(): Arriendo = Arriendo(
    id = id,
    nombre = nombre,
    precioPorDia = precioPorDia,
    descripcion = descripcion,
    disponible = disponible
)

fun com.example.ventasarriendos.data.api.models.ArriendoResponse.toEntity(): ArriendoEntity = ArriendoEntity(
    id = id,
    nombre = nombre,
    precioPorDia = precioPorDia,
    descripcion = descripcion,
    disponible = disponible
)