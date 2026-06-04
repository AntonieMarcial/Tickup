package com.example.tickup

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class AccionesWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Iteramos por si el usuario agregó el widget varias veces a su pantalla
        for (appWidgetId in appWidgetIds) {

            // 1. Cargamos el diseño XML
            val vistas = RemoteViews(context.packageName, R.layout.widget_acciones)

            // 2. Acción para el botón "Nueva Tarea"
            val intentAgregar = Intent(context, AgregarTareaActivity::class.java)
            val pendingIntentAgregar = PendingIntent.getActivity(
                context, 0, intentAgregar, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            vistas.setOnClickPendingIntent(R.id.btnWidgetAgregar, pendingIntentAgregar)

            // 3. Acción para el botón "Ver Rutas" (Abre la app principal)
            // 3. Acción para el botón "Ver Rutas" (Abre la app principal mandando una señal)
            val intentApp = Intent(context, MainActivity::class.java).apply {
                putExtra("pantalla_destino", "rutas") // <- Agregamos esta etiqueta
            }
            val pendingIntentApp = PendingIntent.getActivity(
                context, 1, intentApp, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            vistas.setOnClickPendingIntent(R.id.btnWidgetApp, pendingIntentApp)

            // 4. Actualizamos el widget en el sistema
            appWidgetManager.updateAppWidget(appWidgetId, vistas)
        }
    }
}