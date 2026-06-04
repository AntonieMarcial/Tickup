package com.example.tickup

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class AgregarTareaActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var etNombreTarea: EditText
    private lateinit var togglePrioridad: MaterialButtonToggleGroup
    private lateinit var btnSeleccionarFecha: MaterialButton
    private lateinit var btnSeleccionarHora: MaterialButton
    private lateinit var btnSeleccionarUbicacion: MaterialButton
    private lateinit var tvFechaSeleccionada: TextView
    private lateinit var tvHoraSeleccionada: TextView
    private lateinit var tvUbicacionSeleccionada: TextView
    private lateinit var btnCancelar: MaterialButton
    private lateinit var btnGuardar: MaterialButton

    // Variables para almacenar las coordenadas seleccionadas
    private var latitudSeleccionada: Double? = null
    private var longitudSeleccionada: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_tarea)

        // Inicializar vistas
        toolbar = findViewById(R.id.toolbarAgregar)
        etNombreTarea = findViewById(R.id.etNombreTarea)
        togglePrioridad = findViewById(R.id.togglePrioridad)
        btnSeleccionarFecha = findViewById(R.id.btnSeleccionarFecha)
        btnSeleccionarHora = findViewById(R.id.btnSeleccionarHora)
        btnSeleccionarUbicacion = findViewById(R.id.btnSeleccionarUbicacion)
        tvFechaSeleccionada = findViewById(R.id.tvFechaSeleccionada)
        tvHoraSeleccionada = findViewById(R.id.tvHoraSeleccionada)
        tvUbicacionSeleccionada = findViewById(R.id.tvUbicacionSeleccionada)
        btnCancelar = findViewById(R.id.btnCancelar)
        btnGuardar = findViewById(R.id.btnGuardar)

        // Configurar toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Configurar ToggleGroup de prioridad
        val btnBaja = findViewById<MaterialButton>(R.id.btnPrioridadBaja)
        btnBaja.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1FAE5"))

        togglePrioridad.addOnButtonCheckedListener { _, checkedId, isChecked ->
            val button = findViewById<MaterialButton>(checkedId)
            if (isChecked) {
                when (checkedId) {
                    R.id.btnPrioridadBaja -> button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                    R.id.btnPrioridadMedia -> button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                    R.id.btnPrioridadAlta -> button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                }
            } else {
                button.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            }
        }

        // Configurar DatePicker
        btnSeleccionarFecha.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                tvFechaSeleccionada.text = "$day/${month + 1}/$year"
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Configurar TimePicker
        btnSeleccionarHora.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, hourOfDay, minute ->
                val minuteString = if (minute < 10) "0$minute" else "$minute"
                tvHoraSeleccionada.text = "$hourOfDay:$minuteString"
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }

        // =============================================
        // DIÁLOGO DE UBICACIONES (MOCK DE COORDENADAS)
        // =============================================
        btnSeleccionarUbicacion.setOnClickListener {
            val lugares = arrayOf(
                "ESCOM - Aulas",
                "UPIITA",
                "Biblioteca Central",
                "Plaza Lindavista",
                "Metro Politécnico"
            )

            // Coordenadas reales
            val coordenadas = arrayOf(
                Pair(19.5045, -99.1469), // ESCOM
                Pair(19.5109, -99.1257), // UPIITA
                Pair(19.5008, -99.1354), // Biblioteca
                Pair(19.4862, -99.1335), // Lindavista
                Pair(19.4884, -99.1492)  // Metro
            )

            MaterialAlertDialogBuilder(this)
                .setTitle("Seleccionar Punto de Interés")
                .setItems(lugares) { _, which ->
                    tvUbicacionSeleccionada.text = lugares[which]
                    latitudSeleccionada = coordenadas[which].first
                    longitudSeleccionada = coordenadas[which].second
                    tvUbicacionSeleccionada.setTextColor(Color.parseColor("#10B981")) // Pintar verde al seleccionar
                }
                .show()
        }

        btnCancelar.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnGuardar.setOnClickListener {
            guardarTarea()
        }
    }

    private fun guardarTarea() {
        val nombre = etNombreTarea.text.toString().trim()

        if (nombre.isEmpty()) {
            Snackbar.make(etNombreTarea, "⚠️ Escribe un nombre para la tarea", Snackbar.LENGTH_SHORT).show()
            etNombreTarea.requestFocus()
            return
        }

        val nivelPrioridad = when (togglePrioridad.checkedButtonId) {
            R.id.btnPrioridadBaja -> 0
            R.id.btnPrioridadMedia -> 1
            R.id.btnPrioridadAlta -> 2
            else -> 0
        }

        // Crear la tarea incluyendo las coordenadas
        val nuevaTarea = Tarea(
            nombre = nombre,
            prioridad = nivelPrioridad,
            fechaLimite = tvFechaSeleccionada.text.toString(),
            horaLimite = tvHoraSeleccionada.text.toString(),
            latitud = latitudSeleccionada,
            longitud = longitudSeleccionada,
            nombreUbicacion = tvUbicacionSeleccionada.text.toString()
        )
        TareaRepository.agregar(nuevaTarea)

        // =========================================================
        // MOTOR DE NOTIFICACIONES: Programar alarma en Android
        // =========================================================
        val fechaString = nuevaTarea.fechaLimite
        val horaString = nuevaTarea.horaLimite

        // Validamos que el usuario no haya dejado los textos por defecto o vacíos
        if (fechaString.isNotEmpty() && !fechaString.contains("fecha", ignoreCase = true) &&
            horaString.isNotEmpty() && !horaString.contains("hora", ignoreCase = true)) {
            try {
                val fechaHoraUnida = "$fechaString $horaString"
                val formato = java.text.SimpleDateFormat("d/M/yyyy HH:mm", java.util.Locale.getDefault())
                val fechaDate = formato.parse(fechaHoraUnida)

                if (fechaDate != null) {
                    val tiempoEnMilisegundos = fechaDate.time
                    val tiempoActual = System.currentTimeMillis()

                    // Solo agendamos si la alarma es para el futuro
                    if (tiempoEnMilisegundos > tiempoActual) {
                        NotificationManagerHelper.programarRecordatorio(
                            context = this,
                            tarea = nuevaTarea,
                            tiempoMilisegundos = tiempoEnMilisegundos
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace() // Captura errores si el formato no coincide
            }
        }

        // Aviso local inmediato (El que ya tenías programado)
        NotificacionHelper.notificarTareaNueva(this, nombre)

        val resultIntent = Intent()
        resultIntent.putExtra("nombre_tarea", nombre)
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}