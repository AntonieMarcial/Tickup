package com.example.tickup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import android.view.Gravity
import androidx.coordinatorlayout.widget.CoordinatorLayout

class TareasFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var lyEmptyState: View
    private lateinit var adapter: TareaAdapter

    private var tvContadorCriticas: TextView? = null
    private var tvContadorCompletadas: TextView? = null

    private val detalleTareaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == AppCompatActivity.RESULT_OK) {
            actualizarLista()
            val accion = result.data?.getStringExtra("accion") ?: ""
            if (accion == "eliminada") {
                view?.let { vista ->
                    mostrarSnackbarSeguro(vista, "🗑 Tarea eliminada")
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_tareas_lista, container, false)

        recyclerView = vista.findViewById(R.id.rvTareasPrincipal)
        lyEmptyState = vista.findViewById(R.id.lyEmptyState)

        tvContadorCriticas = vista.findViewById(R.id.tvContadorCriticas)
        tvContadorCompletadas = vista.findViewById(R.id.tvContadorCompletadas)

        adapter = TareaAdapter(
            tareas = mutableListOf(),
            onTareaClick = { tarea ->
                val intent = Intent(requireContext(), DetalleTareaActivity::class.java)
                intent.putExtra("tarea_id", tarea.id)
                detalleTareaLauncher.launch(intent)
            },
            // Mantenemos la posición por si la necesitas, pero ahora ejecutamos la actualización total ordenada
            onTareaCheck = { tarea, isChecked, posicion ->
                // 1. Guardamos el cambio en la base de datos/repositorio
                TareaRepository.actualizar(tarea.id, isChecked)
                tarea.completada = isChecked

                // 2. ¡EL TRUCO REORDENADOR! Forzamos a la lista a recalcular el orden de las prioridades inmediatamente
                actualizarLista()

                // 3. Mostramos el mensaje flotante seguro
                val mensaje = if (isChecked) "✅ Tarea completada" else "↩ Tarea pendiente"
                mostrarSnackbarSeguro(requireView(), mensaje)
            },
            onTareaEliminar = { tarea, posicion ->
                mostrarAlertEliminar(tarea, posicion)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        actualizarLista()
        return vista
    }

    fun actualizarLista() {
        if (!::adapter.isInitialized) return
        val prefs = requireActivity().getSharedPreferences("tickup_prefs", Context.MODE_PRIVATE)
        val mostrarCompletadas = prefs.getBoolean("mostrar_completadas", true)

        val todasLasTareas = TareaRepository.obtenerTodas()
        val tareasMostrar = if (mostrarCompletadas) todasLasTareas else todasLasTareas.filter { !it.completada }

        adapter.actualizarLista(tareasMostrar)

        if (tareasMostrar.isEmpty()) {
            lyEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            lyEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }

        actualizarContadores()
    }

    private fun actualizarContadores() {
        val todas = TareaRepository.obtenerTodas()
        val criticas = todas.count { !it.completada && it.prioridad == 2 }
        val completadas = todas.count { it.completada }

        tvContadorCriticas?.text = criticas.toString()
        tvContadorCompletadas?.text = completadas.toString()
    }

    private fun mostrarAlertEliminar(tarea: Tarea, posicion: Int) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar tarea")
            .setMessage("¿Estás seguro de que deseas eliminar \"${tarea.nombre}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                TareaRepository.eliminar(tarea.id)
                actualizarLista()
                mostrarSnackbarSeguro(requireView(), "🗑 \"${tarea.nombre}\" eliminada")
            }
            .show()
    }

    // ==============================================================
    // FUNCIÓN MAESTRA: Muestra el mensaje flotante sin romper la app
    // ==============================================================
    private fun mostrarSnackbarSeguro(vista: View, mensaje: String) {
        // Obtenemos la raíz absoluta de la tablet
        val rootView = requireActivity().findViewById<View>(android.R.id.content)

        val snackbar = Snackbar.make(rootView, mensaje, Snackbar.LENGTH_SHORT)
        val snackbarView = snackbar.view
        val params = snackbarView.layoutParams

        // Como rootView siempre es FrameLayout nativo, esto funcionará al 100%
        if (params is FrameLayout.LayoutParams) {
            params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            params.topMargin = 150
            snackbarView.layoutParams = params
        }

        snackbar.show()
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()
    }
}