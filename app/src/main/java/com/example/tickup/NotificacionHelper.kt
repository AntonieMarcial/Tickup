package com.example.tickup

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Helper para crear y mostrar notificaciones.
 * Crea el canal de notificación (requerido en Android 8+)
 * y envía notificaciones cuando se crea una tarea nueva.
 */
object NotificacionHelper {

    private const val CANAL_ID = "tickup_tareas"
    private const val CANAL_NOMBRE = "Tareas TickUp"
    private const val CANAL_DESCRIPCION = "Notificaciones de tareas nuevas"

    /**
     * Crea el canal de notificación. Llamar al iniciar la app.
     */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                CANAL_NOMBRE,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CANAL_DESCRIPCION
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    /**
     * Muestra una notificación indicando que se creó una tarea nueva.
     */
    fun notificarTareaNueva(context: Context, nombreTarea: String) {
        dispararNotificacion(context, "Nueva tarea creada", nombreTarea)
    }

    /**
     * Muestra una notificación genérica con título y contenido.
     */
    fun dispararNotificacion(context: Context, titulo: String, contenido: String) {
        // Intent para abrir la app al tocar la notificación
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(System.currentTimeMillis().toInt(), notificacion)
        } catch (e: SecurityException) {
            // El usuario no ha dado permiso de notificaciones
            e.printStackTrace()
        }
    }
}
