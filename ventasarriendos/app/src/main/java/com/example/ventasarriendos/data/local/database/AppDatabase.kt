package com.example.ventasarriendos.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.ventasarriendos.data.local.dao.*
import com.example.ventasarriendos.data.local.entity.*

@Database(
    entities = [
        ProductoEntity::class,
        UsuarioEntity::class,
        PedidoEntity::class,
        ServicioEntity::class,
        ArriendoEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun servicioDao(): ServicioDao
    abstract fun arriendoDao(): ArriendoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ventas_arriendos_db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}