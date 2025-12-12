package com.example.ventasarriendos.data.local.dao

import androidx.room.*
import com.example.ventasarriendos.data.local.entity.ServicioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServicioDao {

    @Query("SELECT * FROM servicios")
    fun getAll(): Flow<List<ServicioEntity>>

    @Query("SELECT * FROM servicios")
    suspend fun getAllList(): List<ServicioEntity>

    @Query("SELECT * FROM servicios WHERE id = :id")
    suspend fun getById(id: Int): ServicioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(servicio: ServicioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(servicios: List<ServicioEntity>)

    @Update
    suspend fun update(servicio: ServicioEntity)

    @Query("DELETE FROM servicios WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM servicios")
    suspend fun deleteAll()
}