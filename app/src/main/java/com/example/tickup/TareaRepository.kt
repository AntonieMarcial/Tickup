package com.example.tickup

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Singleton que administra los datos de las tareas.
 * AHORA CONECTADO A ROOM (Base de Datos Local Permanente).
 */
object TareaRepository {

    private lateinit var dao: TareaDao

    // 1. NUEVO: Función para conectar el repositorio con la base de datos física
    fun inicializar(context: Context) {
        val db = AppDatabase.obtenerBaseDatos(context)
        dao = db.tareaDao()
    }

    // 2. Operaciones de Lectura (Read)
    fun obtenerTodas(): List<Tarea> {
        return dao.obtenerTodas()
    }

    fun obtenerCompletadas(): List<Tarea> {
        return dao.obtenerTodas().filter { it.completada }
    }

    fun obtenerPendientes(): List<Tarea> {
        return dao.obtenerTodas().filter { !it.completada }
    }

    fun obtenerPorId(id: String): Tarea? {
        // Buscamos en la base de datos la que coincida
        return dao.obtenerTodas().find { it.id == id }
    }

    // 3. Operaciones de Escritura (Create / Update / Delete)
    fun agregar(tarea: Tarea) {
        dao.insertarOActualizar(tarea)
    }

    fun eliminar(id: String): Tarea? {
        val tarea = obtenerPorId(id)
        dao.eliminarPorId(id)
        return tarea // Retornamos la tarea borrada tal como lo hacías antes
    }

    fun actualizar(id: String, completada: Boolean) {
        dao.actualizarEstado(id, completada)
    }

    fun eliminarTodas() {
        // Borramos iterando sobre la base de datos
        val todas = dao.obtenerTodas()
        for (tarea in todas) {
            dao.eliminarPorId(tarea.id)
        }
    }

    fun restaurar(tarea: Tarea, posicion: Int) {
        // En bases de datos relacionales, el orden lo da la consulta (Query),
        // por lo que ignoramos la "posición" visual y solo la volvemos a insertar en la tabla.
        dao.insertarOActualizar(tarea)
    }

    // 4. Lógica Matemática Compleja (Se queda exactamente igual)
    fun obtenerHistorialFiltrado(rango: String): List<Tarea> {
        val todas = obtenerTodas() // Ahora esto lee de la Base de Datos
        val formato = SimpleDateFormat("d/M/yyyy", Locale.getDefault())

        val calendario = Calendar.getInstance()
        val hoy = calendario.time // Fecha actual

        return todas.filter { tarea ->
            if (tarea.fechaLimite.isEmpty() || tarea.fechaLimite == "Sin fecha") return@filter false

            try {
                val fechaTarea = formato.parse(tarea.fechaLimite) ?: return@filter false

                // Evaluamos según el filtro seleccionado
                when (rango) {
                    "Día Pasado" -> {
                        calendario.time = Date()
                        calendario.add(Calendar.DAY_OF_YEAR, -1)
                        val ayer = calendario.time
                        fechaTarea.compareTo(ayer) >= 0 && fechaTarea.compareTo(hoy) <= 0
                    }
                    "Semana Pasada" -> {
                        calendario.time = Date()
                        calendario.add(Calendar.DAY_OF_YEAR, -7)
                        val semanaAtras = calendario.time
                        fechaTarea.compareTo(semanaAtras) >= 0 && fechaTarea.compareTo(hoy) <= 0
                    }
                    "Mes Pasado" -> {
                        calendario.time = Date()
                        calendario.add(Calendar.MONTH, -1)
                        val mesAtras = calendario.time
                        fechaTarea.compareTo(mesAtras) >= 0 && fechaTarea.compareTo(hoy) <= 0
                    }
                    "Todo el Historial" -> true
                    else -> true
                }
            } catch (e: Exception) {
                false
            }
        }
    }
}
