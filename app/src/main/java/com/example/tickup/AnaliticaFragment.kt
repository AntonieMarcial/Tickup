package com.example.tickup

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragmento encargado del Dashboard Analítico (Fase 2 - Ciencia de Datos).
 * Recupera información en tiempo real, calcula métricas, historiales y tendencias.
 */
class AnaliticaFragment : Fragment() {

    private lateinit var pieChartEstado: PieChart
    private lateinit var barChartPrioridad: BarChart
    private lateinit var lineChartTendencia: LineChart
    private lateinit var rvHistorial: RecyclerView
    private lateinit var adapter: TareaAdapter
    private lateinit var chipGroupFiltros: ChipGroup

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_analitica, container, false)

        // Vincular TODOS los gráficos y componentes del XML
        pieChartEstado = vista.findViewById(R.id.pieChartEstado)
        barChartPrioridad = vista.findViewById(R.id.barChartPrioridad)
        lineChartTendencia = vista.findViewById(R.id.lineChartTendencia)
        rvHistorial = vista.findViewById(R.id.rvHistorial)
        chipGroupFiltros = vista.findViewById(R.id.chipGroupFiltros)

        // 1. Configurar estética base de los 3 gráficos
        configurarGraficosEstilos()

        // 2. Inicializamos el adaptador
        adapter = TareaAdapter(
            tareas = mutableListOf<Tarea>(),
            onTareaClick = { _ -> },
            onTareaCheck = { tarea, isChecked, _ ->
                TareaRepository.actualizar(tarea.id, isChecked)
                aplicarFiltroActual()
            },
            onTareaEliminar = { tarea, _ ->
                TareaRepository.eliminar(tarea.id)
                aplicarFiltroActual()
            }
        )

        rvHistorial.layoutManager = LinearLayoutManager(requireContext())
        rvHistorial.adapter = adapter

        // 3. Escuchar filtros de tiempo
        chipGroupFiltros.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                aplicarFiltroActual()
            }
        }

        return vista
    }

    // ==========================================
    // 1. ESTILOS DE LOS GRÁFICOS
    // ==========================================
    private fun configurarGraficosEstilos() {
        // --- Estilo Pastel (Tu diseño) ---
        pieChartEstado.description.isEnabled = false
        pieChartEstado.isDrawHoleEnabled = true
        pieChartEstado.holeRadius = 70f
        pieChartEstado.transparentCircleRadius = 75f
        pieChartEstado.setHoleColor(Color.WHITE)
        pieChartEstado.setCenterTextSize(14f)
        pieChartEstado.setCenterTextColor(Color.parseColor("#1A1A1A"))
        pieChartEstado.setNoDataText("No hay tareas en este periodo.")
        pieChartEstado.legend.isEnabled = true

        // --- Estilo Barras ---
        barChartPrioridad.description.isEnabled = false
        barChartPrioridad.axisRight.isEnabled = false // Quitar eje Y derecho
        barChartPrioridad.xAxis.position = XAxis.XAxisPosition.BOTTOM
        barChartPrioridad.xAxis.setDrawGridLines(false)
        barChartPrioridad.axisLeft.axisMinimum = 0f
        barChartPrioridad.setNoDataText("Sin datos de prioridad.")

        // --- Estilo Líneas ---
        lineChartTendencia.description.isEnabled = false
        lineChartTendencia.axisRight.isEnabled = false
        lineChartTendencia.xAxis.position = XAxis.XAxisPosition.BOTTOM
        lineChartTendencia.xAxis.setDrawGridLines(false)
        lineChartTendencia.axisLeft.axisMinimum = 0f
        lineChartTendencia.setNoDataText("Sin historial de fechas para analizar tendencia.")
    }

    // ==========================================
    // 2. ORQUESTADOR CENTRAL
    // ==========================================
    private fun aplicarFiltroActual() {
        val filtroTexto = when (chipGroupFiltros.checkedChipId) {
            R.id.chipDia -> "Día Pasado"
            R.id.chipSemana -> "Semana Pasada"
            R.id.chipMes -> "Mes Pasado"
            else -> "Todo el Historial"
        }

        val listaFiltrada = TareaRepository.obtenerHistorialFiltrado(filtroTexto)

        // Usamos tu función personalizada para actualizar la lista
        adapter.actualizarLista(listaFiltrada)

        // Alimentar los 3 gráficos
        actualizarEstadisticasPastel(listaFiltrada)
        actualizarBarrasPrioridad(listaFiltrada)
        actualizarLineasTendencia(listaFiltrada)
    }

    // ==========================================
    // 3. MATEMÁTICAS: PASTEL (Eficiencia)
    // ==========================================
    private fun actualizarEstadisticasPastel(listaFiltrada: List<Tarea>) {
        if (listaFiltrada.isEmpty()) {
            pieChartEstado.clear()
            pieChartEstado.invalidate()
            return
        }

        val completadas = listaFiltrada.count { it.completada }
        val pendientes = listaFiltrada.size - completadas

        val entradas = ArrayList<PieEntry>()
        if (completadas > 0) entradas.add(PieEntry(completadas.toFloat(), "Completadas"))
        if (pendientes > 0) entradas.add(PieEntry(pendientes.toFloat(), "Pendientes"))

        val dataSet = PieDataSet(entradas, "")
        dataSet.colors = arrayListOf(Color.parseColor("#10B981"), Color.parseColor("#9CA3AF"))

        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String = value.toInt().toString()
        }
        dataSet.setDrawValues(false)
        pieChartEstado.setDrawEntryLabels(false)
        dataSet.valueTextSize = 16f
        dataSet.valueTextColor = Color.WHITE

        pieChartEstado.data = PieData(dataSet)
        val porcentaje = ((completadas.toFloat() / listaFiltrada.size) * 100).toInt()
        pieChartEstado.centerText = "Rendimiento\n${porcentaje}%"
        pieChartEstado.invalidate()
    }

    // ==========================================
    // 4. MATEMÁTICAS: BARRAS (Carga por Prioridad)
    // ==========================================
    private fun actualizarBarrasPrioridad(lista: List<Tarea>) {
        if (lista.isEmpty()) {
            barChartPrioridad.clear()
            barChartPrioridad.invalidate()
            return
        }

        // Agrupamos la carga de trabajo evaluando el nivel (0=Baja, 1=Media, 2=Alta)
        val altas = lista.count { it.prioridad == 2 }.toFloat()
        val medias = lista.count { it.prioridad == 1 }.toFloat()
        val bajas = lista.count { it.prioridad == 0 }.toFloat()

        val entradas = ArrayList<BarEntry>()
        entradas.add(BarEntry(0f, bajas))
        entradas.add(BarEntry(1f, medias))
        entradas.add(BarEntry(2f, altas))

        val dataSet = BarDataSet(entradas, "Volumen de Tareas")
        dataSet.colors = listOf(
            Color.parseColor("#10B981"), // Verde para Baja
            Color.parseColor("#F59E0B"), // Naranja para Media
            Color.parseColor("#EF4444")  // Rojo para Alta
        )

        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String = value.toInt().toString()
        }
        dataSet.valueTextSize = 12f

        barChartPrioridad.data = BarData(dataSet)
        // Colocar las etiquetas en el eje X
        barChartPrioridad.xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Baja", "Media", "Alta"))
        barChartPrioridad.xAxis.granularity = 1f
        barChartPrioridad.invalidate()
    }

    // ==========================================
    // 5. MATEMÁTICAS: LÍNEAS (Tendencia Temporal)
    // ==========================================
    private fun actualizarLineasTendencia(lista: List<Tarea>) {
        // Extraemos solo las tareas que tengan una fecha válida para poder mapearlas en el tiempo
        val tareasConFecha = lista.filter { it.fechaLimite.isNotEmpty() && it.fechaLimite != "Sin fecha" }

        if (tareasConFecha.isEmpty()) {
            lineChartTendencia.clear()
            lineChartTendencia.invalidate()
            return
        }

        val formato = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        // TreeMap ordena automáticamente las fechas de más antigua a más reciente
        val conteoPorDia = TreeMap<Long, Int>()

        for (tarea in tareasConFecha) {
            try {
                val fechaVigencia = formato.parse(tarea.fechaLimite)?.time ?: continue
                conteoPorDia[fechaVigencia] = conteoPorDia.getOrDefault(fechaVigencia, 0) + 1
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val entradas = ArrayList<Entry>()
        val etiquetas = ArrayList<String>()
        val formatoEtiqueta = SimpleDateFormat("dd MMM", Locale.getDefault())

        var indiceX = 0f
        for ((timestamp, cantidad) in conteoPorDia) {
            entradas.add(Entry(indiceX, cantidad.toFloat()))
            etiquetas.add(formatoEtiqueta.format(Date(timestamp)))
            indiceX++
        }

        val dataSet = LineDataSet(entradas, "Flujo de Tareas")
        dataSet.color = Color.parseColor("#3B82F6") // Azul
        dataSet.lineWidth = 3f
        dataSet.setCircleColor(Color.parseColor("#1E3A8A")) // Azul oscuro para los puntos
        dataSet.circleRadius = 5f
        dataSet.setDrawValues(false) // Ocultar números para limpieza visual
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER // Líneas curvas en lugar de picos rectos

        lineChartTendencia.data = LineData(dataSet)
        lineChartTendencia.xAxis.valueFormatter = IndexAxisValueFormatter(etiquetas)
        lineChartTendencia.xAxis.granularity = 1f
        lineChartTendencia.invalidate()
    }

    override fun onResume() {
        super.onResume()
        aplicarFiltroActual()
    }
}
