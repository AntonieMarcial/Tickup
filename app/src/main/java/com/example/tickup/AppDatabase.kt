package com.example.tickup

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Tarea::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tareaDao(): TareaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Patrón Singleton para evitar abrir múltiples conexiones a la vez
        fun obtenerBaseDatos(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tickup_database" // Nombre del archivo físico SQLite
                )
                    .allowMainThreadQueries() // Permite consultas rápidas para tu fase de pruebas
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}