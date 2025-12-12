package com.example.ventasarriendos.data.local.dao

import androidx.room.*
import com.example.ventasarriendos.data.local.entity.ArriendoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArriendoDao {
    @Query("SELECT * FROM arriendos")
    fun getAll(): Flow<List<ArriendoEntity>>

    @Query("SELECT * FROM arriendos")
    suspend fun getAllList(): List<ArriendoEntity>

    @Query("SELECT * FROM arriendos WHERE id = :id")
    suspend fun getById(id: Int): ArriendoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(arriendo: ArriendoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(arriendos: List<ArriendoEntity>)

    @Update
    suspend fun update(arriendo: ArriendoEntity)

    @Query("DELETE FROM arriendos WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM arriendos")
    suspend fun deleteAll()
}