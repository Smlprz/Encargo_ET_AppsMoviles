package com.example.ventasarriendos.data.repository

import android.content.Context
import android.util.Log
import com.example.ventasarriendos.data.api.ApiClient
import com.example.ventasarriendos.data.api.models.LoginRequest
import com.example.ventasarriendos.data.api.models.RegistroRequest
import com.example.ventasarriendos.data.local.database.AppDatabase
import com.example.ventasarriendos.data.local.entity.UsuarioEntity
import com.example.ventasarriendos.data.model.RolUsuario
import com.example.ventasarriendos.data.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UsuarioRepository private constructor(context: Context) {

    private val usuarioDao = AppDatabase.getInstance(context).usuarioDao()
    private val apiService = ApiClient.apiService

    suspend fun login(email: String, password: String): Usuario? {
        return try {
            Log.d("UsuarioRepository", "Iniciando login para: $email")

            val request = LoginRequest(email, password)
            val response = apiService.login(request)

            Log.d("UsuarioRepository", "Response code: ${response.code()}")
            Log.d("UsuarioRepository", "Response message: ${response.message()}")

            if (response.isSuccessful) {
                val authResponse = response.body()
                Log.d("UsuarioRepository", "AuthResponse: $authResponse")

                if (authResponse?.success == true && authResponse.usuario != null) {
                    val usuarioResponse = authResponse.usuario
                    Log.d("UsuarioRepository", "Usuario recibido: ${usuarioResponse.email}, Rol: ${usuarioResponse.rol}")

                    val usuario = usuarioResponse.toDomain()
                    Log.d("UsuarioRepository", "Usuario convertido: ${usuario.nombre}, Rol: ${usuario.rol}")

                    usuarioDao.deleteAll()
                    usuarioDao.insert(usuario.toEntity())
                    Log.d("UsuarioRepository", "Usuario guardado en BD local")

                    usuario
                } else {
                    Log.d("UsuarioRepository", "Login fallido: ${authResponse?.message ?: "Sin mensaje"}")
                    null
                }
            } else {
                try {
                    val errorBody = response.errorBody()?.string()
                    Log.e("UsuarioRepository", "Error response: $errorBody")
                } catch (e: Exception) {
                    Log.e("UsuarioRepository", "Error parsing error body")
                }
                Log.e("UsuarioRepository", "HTTP Error: ${response.code()} - ${response.message()}")
                null
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Exception en login: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    suspend fun registrarUsuario(
        email: String,
        password: String,
        nombre: String,
        rol: String = "CLIENTE"
    ): Usuario? {
        return try {
            val request = RegistroRequest(email, password, nombre, rol)
            val response = apiService.registrarUsuario(request)

            if (response.isSuccessful) {
                val authResponse = response.body()
                if (authResponse?.success == true && authResponse.usuario != null) {
                    val usuarioResponse = authResponse.usuario
                    val usuario = usuarioResponse.toDomain()

                    usuarioDao.deleteAll()
                    usuarioDao.insert(usuario.toEntity())

                    usuario
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun obtenerUsuario(id: Int): Usuario? {
        return try {
            usuarioDao.getById(id)?.toDomain()
        } catch (e: Exception) {
            usuarioDao.getById(id)?.toDomain()
        }
    }

    suspend fun obtenerUsuarioPorEmail(email: String): Usuario? {
        return try {
            val usuarios = usuarioDao.getAllList()
            usuarios.find { it.email == email }?.toDomain()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUsuarioActual(): Usuario? {
        return try {
            val usuarios = usuarioDao.getAllList()
            usuarios.firstOrNull()?.toDomain()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun esAdministrador(): Boolean {
        return try {
            val usuario = getUsuarioActual()
            usuario?.rol == RolUsuario.ADMINISTRADOR
        } catch (e: Exception) {
            false
        }
    }

    fun getUsuarioLogueado(): Usuario? {
        return try {
            null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun cerrarSesion() {
        usuarioDao.deleteAll()
    }

    fun getUsuarioFlow(): Flow<Usuario?> =
        usuarioDao.getAll().map { entities ->
            entities.firstOrNull()?.toDomain()
        }

    companion object {
        @Volatile
        private var INSTANCE: UsuarioRepository? = null

        fun getInstance(context: Context): UsuarioRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UsuarioRepository(context).also { INSTANCE = it }
            }
        }
    }
}

fun Usuario.toEntity(): UsuarioEntity = UsuarioEntity(
    id = id,
    email = email,
    password = password,
    nombre = nombre,
    rol = when (rol) {
        RolUsuario.CLIENTE -> "CLIENTE"
        RolUsuario.ADMINISTRADOR -> "ADMINISTRADOR"
    }
)

fun UsuarioEntity.toDomain(): Usuario = Usuario(
    id = id,
    email = email,
    password = password,
    nombre = nombre,
    rol = when (rol.uppercase()) {
        "ADMINISTRADOR" -> RolUsuario.ADMINISTRADOR
        else -> RolUsuario.CLIENTE
    }
)

fun com.example.ventasarriendos.data.api.models.UsuarioResponse.toDomain(): Usuario = Usuario(
    id = id,
    email = email,
    password = password,
    nombre = nombre,
    rol = when (rol.uppercase()) {
        "ADMINISTRADOR" -> RolUsuario.ADMINISTRADOR
        else -> RolUsuario.CLIENTE
    }
)