package com.example.tickup

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * Pantalla de detalles de una tarea optimizada.
 * Se eliminaron las redundancias del RatingBar y CheckBox duplicado.
 * Implementa Badges dinámicos de color para la prioridad.
 */
class DetalleTareaActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var tvTitulo: TextView
    private lateinit var tvFecha: TextView
    private lateinit var tvPrioridad: TextView
    private lateinit var tvFechaLimite: TextView
    private lateinit var tvHoraLimite: TextView
    private lateinit var btnMarcarCompletada: MaterialButton
    private lateinit var btnBorrarTarea: MaterialButton
    private lateinit var btnEditarTarea: MaterialButton
    private lateinit var tareaActual: Tarea

    private var tareaId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_tarea)

        // Obtener el ID de la tarea desde el Intent
        tareaId = intent.getStringExtra("tarea_id") ?: ""

        // Inicializar vistas (Solo las que conservamos en el XML)
        toolbar = findViewById(R.id.toolbarDetalle)
        tvTitulo = findViewById(R.id.tvDetalleTitulo)
        tvFecha = findViewById(R.id.tvDetalleFecha)
        tvPrioridad = findViewById(R.id.tvDetallePrioridad)
        tvFechaLimite = findViewById(R.id.tvDetalleFechaLimite)
        tvHoraLimite = findViewById(R.id.tvDetalleHoraLimite)
        btnMarcarCompletada = findViewById(R.id.btnMarcarCompletada)
        btnBorrarTarea = findViewById(R.id.btnBorrarTarea)

        // Configurar toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Cargar datos de la tarea y aplicar estilos
        cargarDatos()

        // Botón Marcar como Completada / Pendiente
        btnMarcarCompletada.setOnClickListener {
            val tarea = TareaRepository.obtenerPorId(tareaId) ?: return@setOnClickListener
            val nuevoEstado = !tarea.completada

            // Actualizar en el repositorio
            TareaRepository.actualizar(tareaId, nuevoEstado)
            actualizarBotonMarcar(nuevoEstado)

            val mensaje = if (nuevoEstado) "✅ Tarea completada" else "↩ Tarea revertida a pendiente"
            Snackbar.make(tvTitulo, mensaje, Snackbar.LENGTH_SHORT).show()
        }

        // Botón Borrar Tarea
        btnBorrarTarea.setOnClickListener {
            mostrarAlertBorrar()
        }

        // 1. Vincular el botón con el XML
        btnEditarTarea = findViewById(R.id.btnEditarTarea)

        // 2. Recuperar el objeto o ID de la tarea que esta pantalla está mostrando actualmente
        val tareaId = intent.getStringExtra("tarea_id") ?: ""
        tareaActual = TareaRepository.obtenerTodas().find { it.id == tareaId } ?: return

        // 3. Programar la acción de clic
        btnEditarTarea.setOnClickListener {
            // Creamos un Intent para abrir la pantalla de agregar, reutilizándola
            val intentEditar = Intent(this, AgregarTareaActivity::class.java)

            // Le inyectamos como "Extra" el ID de la tarea actual.
            // Esto le avisa a AgregarTareaActivity que no debe crear una tarea nueva, sino modificar una existente.
            intentEditar.putExtra("ID_TAREA_EDITAR", tareaActual.id)

            // Lanzamos la actividad
            startActivity(intentEditar)

            // Cerramos la pantalla de detalle para que cuando el usuario guarde los cambios,
            // regrese directamente a la lista principal actualizada.
            finish()
        }
    }

    /**
     * Carga los datos de la tarea en las vistas y procesa los colores del Badge.
     */
    private fun cargarDatos() {
        val tarea = TareaRepository.obtenerPorId(tareaId)

        if (tarea == null) {
            Snackbar.make(tvTitulo, "⚠️ Tarea no encontrada", Snackbar.LENGTH_SHORT).show()
            finish()
            return
        }

        // Datos básicos
        tvTitulo.text = tarea.nombre
        tvFecha.text = getString(R.string.creada_el, tarea.fechaFormateada())
        actualizarBotonMarcar(tarea.completada)

        // Tiempos límite
        tvFechaLimite.text = if (tarea.fechaLimite.isNotEmpty()) tarea.fechaLimite else "No asignada"
        tvHoraLimite.text = if (tarea.horaLimite.isNotEmpty()) tarea.horaLimite else "No asignada"

        // Asignar texto de prioridad y pintar el Badge dinámicamente
        tvPrioridad.text = tarea.prioridadTexto()
        pintarBadgePrioridad(tarea.prioridad)
    }

    /**
     * Cambia el color de fondo y de texto del TextView de prioridad según su nivel.
     */
    private fun pintarBadgePrioridad(prioridad: Int) {
        val colorTexto: Int
        val colorFondo: Int

        when (prioridad) {
            0 -> { // Baja
                colorTexto = Color.parseColor("#10B981") // Verde Esmeralda
                colorFondo = Color.parseColor("#D1FAE5") // Verde pastel
            }
            1 -> { // Media
                colorTexto = Color.parseColor("#D97706") // Naranja oscuro para lectura
                colorFondo = Color.parseColor("#FEF3C7") // Amarillo/Naranja pastel
            }
            2 -> { // Alta
                colorTexto = Color.parseColor("#EF4444") // Rojo Alerta
                colorFondo = Color.parseColor("#FEE2E2") // Rojo pastel
            }
            else -> {
                colorTexto = Color.parseColor("#10B981")
                colorFondo = Color.parseColor("#D1FAE5")
            }
        }

        // Aplicar los colores al componente de forma segura
        tvPrioridad.setTextColor(colorTexto)
        tvPrioridad.backgroundTintList = ColorStateList.valueOf(colorFondo)
    }

    private fun actualizarBotonMarcar(completada: Boolean) {
        if (completada) {
            btnMarcarCompletada.text = "↩ Marcar como Pendiente"
            // Opcional: Cambiar el color del botón cuando ya está completada a un tono gris neutro
            btnMarcarCompletada.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
        } else {
            btnMarcarCompletada.text = getString(R.string.marcar_como_completada)
            btnMarcarCompletada.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#10B981"))
        }
    }

    private fun mostrarAlertBorrar() {
        val tarea = TareaRepository.obtenerPorId(tareaId) ?: return

        MaterialAlertDialogBuilder(this)
            .setTitle("Borrar tarea")
            .setMessage("¿Estás seguro de que deseas borrar \"${tarea.nombre}\"?\n\nEsta acción no se puede deshacer.")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Borrar") { _, _ ->
                TareaRepository.eliminar(tareaId)
                val resultIntent = Intent()
                resultIntent.putExtra("accion", "eliminada")
                setResult(RESULT_OK, resultIntent)
                finish()
            }
            .show()
    }
}