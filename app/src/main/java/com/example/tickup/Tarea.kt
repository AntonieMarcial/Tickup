package com.example.tickup

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Modelo de datos para una Tarea.
 * Implementa Serializable para poder pasarse entre Activities via Intent.
 * Adaptada con @Entity para persistencia en base de datos local (Room).
 */
@Entity(tableName = "tabla_tareas")
data class Tarea(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    var nombre: String,
    var completada: Boolean = false,

    // TRUCO ROOM: Guardamos la fecha como Long (milisegundos) en lugar de objeto Date
    var fechaCreacion: Long = System.currentTimeMillis(),

    var prioridad: Int = 0,
    var fechaLimite: String = "",
    var horaLimite: String = "",
    var latitud: Double? = null,
    var longitud: Double? = null,
    var nombreUbicacion: String? = null
) : Serializable {

    /**
     * Retorna la fecha de creación formateada. Ej: "27 mayo 2026"
     */
    fun fechaFormateada(): String {
        val formato = SimpleDateFormat("dd MMMM yyyy", Locale("es", "MX"))
        // Transformamos el Long de vuelta a Date solo para imprimir el texto
        return formato.format(Date(fechaCreacion))
    }

    /**
     * Retorna el texto de prioridad adaptado a los nuevos botones (0=Baja, 1=Media, 2=Alta)
     */
    fun prioridadTexto(): String {
        val niveles = listOf("Baja", "Media", "Alta")
        return if (prioridad in niveles.indices) niveles[prioridad] else "Baja"
    }
}