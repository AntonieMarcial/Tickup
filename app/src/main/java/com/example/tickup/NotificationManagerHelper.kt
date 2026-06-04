package com.example.tickup

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object NotificationManagerHelper {

    @SuppressLint("ScheduleExactAlarm")
    fun programarRecordatorio(context: Context, tarea: Tarea, tiempoMilisegundos: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("TAREA_TITULO", tarea.nombre)
            putExtra("TAREA_ID", tarea.id.hashCode()) // Convierte el String ID a Int único
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            tarea.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Programar de forma exacta en el reloj del sistema operativo
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            tiempoMilisegundos,
            pendingIntent
        )
    }
}
