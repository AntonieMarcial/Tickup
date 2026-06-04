package com.example.tickup

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        const val CANAL_ID = "recordatorios_tareas"
        const val CANAL_NOMBRE = "Recordatorios de Tareas"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val tituloTarea = intent.getStringExtra("TAREA_TITULO") ?: "Tarea Pendiente"
        val idTarea = intent.getIntExtra("TAREA_ID", 0)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. Crear el canal obligatorio para Android 8.0+ (API 26+)
        // CORRECCIÓN: Cambiamos la coma por un punto en VERSION_CODES.O
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL_ID, CANAL_NOMBRE, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alertas cuando una tarea está por vencer"
            }
            notificationManager.createNotificationChannel(canal)
        }

        // 2. Intent para abrir la app al tocar la notificación
        val abrirAppIntent = Intent(context, MainActivity::class.java)

        // CORRECCIÓN: Aseguramos el flag correcto para los niveles de API modernos
        val pendingIntent = PendingIntent.getActivity(
            context,
            idTarea,
            abrirAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Construir la notificación
        val notificacioBuilder = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("¡Hora de cumplir tu meta!")
            .setContentText("Tu tarea '$tituloTarea' vence pronto. ¡No la dejes pasar!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        // 4. Lanzar la notificación
        notificationManager.notify(idTarea, notificacioBuilder.build())
    }
}