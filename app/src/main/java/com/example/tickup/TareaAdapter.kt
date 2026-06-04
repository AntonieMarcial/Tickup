package com.example.tickup

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adaptador para mostrar la lista de tareas en el RecyclerView.
 * Ahora incluye lógica inteligente de colores y ordenamiento por prioridad.
 */
class TareaAdapter(
    private var tareas: MutableList<Tarea>,
    private val onTareaClick: (Tarea) -> Unit,
    private val onTareaCheck: (Tarea, Boolean, Int) -> Unit,
    private val onTareaEliminar: (Tarea, Int) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    inner class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompletada: CheckBox = itemView.findViewById(R.id.cbTareaCompletada)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreTarea)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminarTarea)

        // Referencias a los nuevos componentes de detalles
        val tvPrioridad: TextView = itemView.findViewById(R.id.tvPrioridadLabel)
        val ivPrioridad: ImageView = itemView.findViewById(R.id.ivPrioridadIcono)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFechaItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = tareas[position]

        // Asignar el nombre principal
        holder.tvNombre.text = tarea.nombre

        // ==========================================
        // 1. LÓGICA DE NEGOCIO: ¿Está vencida?
        // ==========================================
        var esVencida = false
        val fechaTexto = tarea.fechaLimite

        // Solo evaluamos si la tarea NO está completada y tiene una fecha
        if (!tarea.completada && fechaTexto.isNotEmpty() && fechaTexto != "Sin fecha") {
            try {
                val formato = java.text.SimpleDateFormat("d/M/yyyy", java.util.Locale.getDefault())
                val fechaVencimiento = formato.parse(fechaTexto)

                // Sacamos la fecha actual (ej. hoy) limpiando horas/minutos
                val hoyStr = formato.format(java.util.Date())
                val fechaHoy = formato.parse(hoyStr)

                // Si la fecha límite es estrictamente anterior a hoy, activamos la alerta
                if (fechaVencimiento != null && fechaHoy != null && fechaVencimiento.before(fechaHoy)) {
                    esVencida = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // ==========================================
        // 2. Textos de Fecha y Ubicación
        // ==========================================
        val ubicacion =
            if (tarea.nombreUbicacion != null && tarea.nombreUbicacion != "Sin asignar") "📍 ${tarea.nombreUbicacion}" else ""
        val fechaNormal = if (fechaTexto.isNotEmpty()) fechaTexto else "Sin fecha"

        // ==========================================
        // 3. Configurar Color de Prioridad
        // ==========================================
        var colorPrioridad = Color.parseColor("#10B981") // Verde por defecto
        var textoPrioridad = "Baja"

        when (tarea.prioridad) {
            0 -> {
                textoPrioridad = "Baja"
                colorPrioridad = Color.parseColor("#10B981")
            }

            1 -> {
                textoPrioridad = "Media"
                colorPrioridad = Color.parseColor("#F59E0B")
            }

            2 -> {
                textoPrioridad = "Alta"
                colorPrioridad = Color.parseColor("#EF4444")
            }
        }
        holder.tvPrioridad.text = textoPrioridad

        // Desvincular listener temporalmente
        holder.cbCompletada.setOnCheckedChangeListener(null)
        holder.cbCompletada.isChecked = tarea.completada

        // CAMBIA LA LÍNEA DE CASTEO DIRECTO POR ESTA BÚSQUEDA POR ID:
        val cardView =
            holder.itemView.findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardTarea)

        // ==========================================
        // 4. ESTILO VISUAL: Completada vs Pendiente vs Vencida
        // ==========================================
        if (tarea.completada) {
            // --- TAREA TERMINADA ---
            holder.tvNombre.paintFlags = holder.tvNombre.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvNombre.setTextColor(Color.parseColor("#9CA3AF"))
            holder.tvPrioridad.setTextColor(Color.parseColor("#9CA3AF"))
            holder.ivPrioridad.setColorFilter(Color.parseColor("#9CA3AF"))

            holder.tvFecha.text = "$fechaNormal $ubicacion"
            holder.tvFecha.setTextColor(Color.parseColor("#9CA3AF"))

            // Tarjeta gris/neutra
            cardView.setCardBackgroundColor(Color.WHITE)
            cardView.strokeColor = Color.parseColor("#E5E7EB")
            cardView.strokeWidth = 2
        } else {
            // --- TAREA PENDIENTE ---
            holder.tvNombre.paintFlags =
                holder.tvNombre.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvNombre.setTextColor(Color.parseColor("#1A1A1A"))
            holder.tvPrioridad.setTextColor(colorPrioridad)
            holder.ivPrioridad.setColorFilter(colorPrioridad)

            // Forzamos el color de fondo para arreglar el bug de la tablet
            when (tarea.prioridad) {
                0 -> cardView.setCardBackgroundColor(Color.parseColor("#D1FAE5"))
                1 -> cardView.setCardBackgroundColor(Color.parseColor("#FEF3C7"))
                2 -> cardView.setCardBackgroundColor(Color.parseColor("#FEE2E2"))
            }

            // ¿Está en tiempo o ya se nos olvidó?
            if (esVencida) {
                // ALERTA ROJA
                holder.tvFecha.text = "⚠️ VENCIDA ($fechaNormal) $ubicacion"
                holder.tvFecha.setTextColor(Color.parseColor("#DC2626")) // Rojo intenso
                cardView.strokeColor = Color.parseColor("#DC2626") // Borde rojo
                cardView.strokeWidth = 3
            } else {
                // EN TIEMPO
                holder.tvFecha.text = "$fechaNormal $ubicacion"
                holder.tvFecha.setTextColor(Color.parseColor("#6B7280"))
                cardView.strokeColor = Color.TRANSPARENT // Sin borde
                cardView.strokeWidth = 0
            }
        }

        // ==========================================
        // 5. Reconectar Listeners
        // ==========================================
        holder.cbCompletada.setOnCheckedChangeListener { _, isChecked ->
            // Le pasamos "holder.adapterPosition" para que el fragmento sepa cuál fue
            onTareaCheck(tarea, isChecked, holder.adapterPosition)
        }

        holder.itemView.setOnClickListener { onTareaClick(tarea) }
        holder.btnEliminar.setOnClickListener { onTareaEliminar(tarea, holder.adapterPosition) }
    }

    override fun getItemCount(): Int = tareas.size

    /**
     * Actualiza la lista de tareas y refresca el RecyclerView
     * aplicando el ordenamiento automático.
     */
    fun actualizarLista(nuevasTareas: List<Tarea>) {
        tareas.clear()

        // ORDENAMIENTO INTELIGENTE:
        // Primero agrupa por 'completada' (false va primero, así que pendientes arriba).
        // Luego ordena por 'prioridad' descendente (-it.prioridad pone el 2 hasta arriba, luego 1, luego 0).
        val tareasOrdenadas =
            nuevasTareas.sortedWith(compareBy({ it.completada }, { -it.prioridad }))

        tareas.addAll(tareasOrdenadas)
        notifyDataSetChanged()
    }
}
