package com.example.ventasarriendos.data.local.dao

import androidx.room.*
import com.example.ventasarriendos.data.local.entity.PedidoEntity

@Dao
interface PedidoDao {


    @Query("SELECT * FROM pedidos")
    suspend fun getAll(): List<PedidoEntity>

    @Query("SELECT * FROM pedidos WHERE id = :id")
    suspend fun getById(id: Int): PedidoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pedido: PedidoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pedidos: List<PedidoEntity>)

    @Update
    suspend fun update(pedido: PedidoEntity)

    @Query("DELETE FROM pedidos WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM pedidos")
    suspend fun deleteAll()
    @Query("SELECT * FROM pedidos WHERE usuarioEmail = :email")
    suspend fun getByUsuario(email: String): List<PedidoEntity>
}