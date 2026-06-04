package com.example.tickup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.*

class RecordatorioWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // 1. Obtener todas las tareas del repositorio
        val todasLasTareas = TareaRepository.obtenerTodas()
        val formato = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        val hoyStr = formato.format(Date())
        val hoy = formato.parse(hoyStr)

        var tareasCriticasContador = 0

        for (tarea in todasLasTareas) {
            // Regla de Negocio: No completada Y (Prioridad Alta O Vencida)
            if (!tarea.completada && tarea.fechaLimite.isNotEmpty() && tarea.fechaLimite != "Sin fecha") {
                try {
                    val fechaLimite = formato.parse(tarea.fechaLimite)
                    if (tarea.prioridad == 2 || (fechaLimite != null && hoy != null && fechaLimite.before(hoy))) {
                        tareasCriticasContador++
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // 2. Si hay tareas de riesgo, disparar la notificación a través de tu helper
        if (tareasCriticasContador > 0) {
            NotificacionHelper.dispararNotificacion(
                applicationContext,
                "Pendientes Críticos ⚠️",
                "Tienes $tareasCriticasContador tareas urgentes o vencidas por resolver en tu mapa."
            )
        }

        return Result.success()
    }
}