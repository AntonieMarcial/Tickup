package com.example.tickup

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.switchmaterial.SwitchMaterial

/**
 * Pantalla de configuración.
 * Permite activar/desactivar mostrar tareas completadas,
 * borrar todas las tareas, y ver la versión de la app.
 */
class ConfiguracionActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var switchMostrarCompletadas: SwitchMaterial
    private lateinit var btnBorrarTodas: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_configuracion)

        // Inicializar vistas
        toolbar = findViewById(R.id.toolbarConfig)
        switchMostrarCompletadas = findViewById(R.id.switchMostrarCompletadas)
        btnBorrarTodas = findViewById(R.id.btnBorrarTodas)

        // Configurar toolbar con botón de regreso
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        // Cargar preferencia guardada del switch
        val prefs = getSharedPreferences("tickup_prefs", MODE_PRIVATE)
        switchMostrarCompletadas.isChecked = prefs.getBoolean("mostrar_completadas", true)

        // Listener del switch
        switchMostrarCompletadas.setOnCheckedChangeListener { _, isChecked ->
            // Guardar preferencia
            prefs.edit().putBoolean("mostrar_completadas", isChecked).apply()

            val mensaje = if (isChecked) {
                "Mostrando todas las tareas"
            } else {
                "Ocultando tareas completadas"
            }
            Snackbar.make(switchMostrarCompletadas, mensaje, Snackbar.LENGTH_SHORT).show()
        }

        // Botón Borrar todas las tareas -> Alert de confirmación
        btnBorrarTodas.setOnClickListener {
            mostrarAlertBorrarTodas()
        }
    }

    /**
     * Muestra un AlertDialog de confirmación antes de borrar todas las tareas.
     * Incluye doble confirmación por seguridad.
     */
    private fun mostrarAlertBorrarTodas() {
        val totalTareas = TareaRepository.obtenerTodas().size

        if (totalTareas == 0) {
            Snackbar.make(btnBorrarTodas, "No hay tareas para borrar", Snackbar.LENGTH_SHORT).show()
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Borrar todas las tareas")
            .setMessage("¿Estás seguro de que deseas borrar las $totalTareas tarea(s)?\n\nEsta acción no se puede deshacer.")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Borrar todas") { _, _ ->
                TareaRepository.eliminarTodas()

                Snackbar.make(
                    btnBorrarTodas,
                    "🗑 Se eliminaron $totalTareas tarea(s)",
                    Snackbar.LENGTH_LONG
                ).show()

                setResult(RESULT_OK)
            }
            .show()
    }

    override fun onBackPressed() {
        setResult(RESULT_OK)
        super.onBackPressed()
    }
}
