package com.example.ventasarriendos.data.local.dao

import androidx.room.*
import com.example.ventasarriendos.data.local.entity.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos")
    fun getAll(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos")
    suspend fun getAllList(): List<ProductoEntity>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun getById(id: Int): ProductoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(producto: ProductoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(productos: List<ProductoEntity>)

    @Update
    suspend fun update(producto: ProductoEntity)

    @Query("DELETE FROM productos WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM productos")
    suspend fun deleteAll()
}
