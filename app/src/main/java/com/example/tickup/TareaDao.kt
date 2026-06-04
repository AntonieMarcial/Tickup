package com.example.tickup

import androidx.room.*

@Dao
interface TareaDao {

    @Query("SELECT * FROM tabla_tareas")
    fun obtenerTodas(): List<Tarea>

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Si ya existe, la sobrescribe (actualiza)
    fun insertarOActualizar(tarea: Tarea)

    @Query("UPDATE tabla_tareas SET completada = :completada WHERE id = :id")
    fun actualizarEstado(id: String, completada: Boolean)

    @Query("DELETE FROM tabla_tareas WHERE id = :id")
    fun eliminarPorId(id: String)
}