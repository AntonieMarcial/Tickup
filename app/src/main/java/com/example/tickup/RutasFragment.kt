package com.example.tickup

import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.button.MaterialButton

/**
 * Fragmento encargado del Mapa y la Optimización de Logística (Fase 3).
 * Implementa el algoritmo de enrutamiento del Vecino Más Cercano.
 */
class RutasFragment : Fragment(), OnMapReadyCallback {

    private var mMap: GoogleMap? = null
    private lateinit var btnOptimizarRuta: MaterialButton

    // Punto de partida fijo: ESCOM IPN
    private val puntoPartida = LatLng(19.5045, -99.1469)
    private var rutaCalculadaPreviamente = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_mapa, container, false)

        btnOptimizarRuta = vista.findViewById(R.id.btnOptimizarRuta)

        val mapFragment = childFragmentManager.findFragmentById(R.id.googleMap) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        btnOptimizarRuta.setOnClickListener {
            Toast.makeText(requireContext(), "Iniciando algoritmo de optimización...", Toast.LENGTH_SHORT).show()
            ejecutarAlgoritmoRutas()
        }

        return vista
    }

    override fun onMapReady(mapa: GoogleMap) {
        mMap = mapa

        mMap?.uiSettings?.isZoomControlsEnabled = true
        mMap?.uiSettings?.isCompassEnabled = true

        // ¡CORRECCIÓN! Disparamos el renderizado inicial tan pronto el mapa está listo
        if (rutaCalculadaPreviamente) {
            ejecutarAlgoritmoRutas()
        } else {
            refrescarMapa()
        }
    }

    /**
     * Dibuja los puntos en el mapa recuperando los datos de las tareas en tiempo real.
     */
    private fun refrescarMapa() {
        mMap?.clear()

        // 1. Marcador de inicio (ESCOM) pintado de Azul
        mMap?.addMarker(
            MarkerOptions()
                .position(puntoPartida)
                .title("ESCOM (Punto de Partida)")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )

        // 2. Pintar las tareas pendientes que tengan ubicación asignada
        val tareasConUbicacion = TareaRepository.obtenerPendientes().filter { it.latitud != null && it.longitud != null }

        for (tarea in tareasConUbicacion) {
            val posicion = LatLng(tarea.latitud!!, tarea.longitud!!)

            // Nota de seguridad: Asegúrate de que tu clase Tarea tenga la función prioridadTexto()
            // o cámbiala por una cadena estática si marca error.
            val textoPrioridad = when (tarea.prioridad) {
                0 -> "Baja"
                1 -> "Media"
                2 -> "Alta"
                else -> "Desconocida"
            }

            mMap?.addMarker(
                MarkerOptions()
                    .position(posicion)
                    .title(tarea.nombre)
                    .snippet("Prioridad: $textoPrioridad")
            )
        }

        // Enfocar la cámara en la zona general
        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(puntoPartida, 14f))
    }

    /**
     * LÓGICA ALGORÍTMICA: Implementación del Vecino Más Cercano.
     */
    private fun ejecutarAlgoritmoRutas() {
        val tareasDisponibles = TareaRepository.obtenerPendientes()
            .filter { it.latitud != null && it.longitud != null }
            .toMutableList()

        if (tareasDisponibles.isEmpty()) {
            Toast.makeText(requireContext(), "⚠️ Registra tareas con ubicación para poder optimizar.", Toast.LENGTH_LONG).show()
            return
        }

        refrescarMapa()

        val rutaOptima = ArrayList<LatLng>()
        rutaOptima.add(puntoPartida)

        var posicionActual = puntoPartida
        var paso = 1

        // Variable para guardar el resultado de la distancia nativa de Android
        val resultadosDistancia = FloatArray(1)

        while (tareasDisponibles.isNotEmpty()) {
            var indiceMasCercano = 0
            var distanciaMinima = Float.MAX_VALUE

            for (i in tareasDisponibles.indices) {
                val tarea = tareasDisponibles[i]

                // MEJORA MATEMÁTICA: Usamos la distancia esférica real en metros en lugar de Euclidiana plana
                Location.distanceBetween(
                    posicionActual.latitude, posicionActual.longitude,
                    tarea.latitud!!, tarea.longitud!!,
                    resultadosDistancia
                )

                val distancia = resultadosDistancia[0]

                if (distancia < distanciaMinima) {
                    distanciaMinima = distancia
                    indiceMasCercano = i
                }
            }

            val tareaSiguiente = tareasDisponibles.removeAt(indiceMasCercano)
            posicionActual = LatLng(tareaSiguiente.latitud!!, tareaSiguiente.longitud!!)
            rutaOptima.add(posicionActual)

            // DIBUJAR MARCADOR NUMERADO
            val marcador = mMap?.addMarker(
                MarkerOptions()
                    .position(posicionActual)
                    .title("Parada $paso: ${tareaSiguiente.nombre}")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
            )

            if (paso == 1) {
                marcador?.showInfoWindow()
            }
            paso++
        }

        val opcionesLinea = PolylineOptions().addAll(rutaOptima).width(10f).color(Color.parseColor("#10B981")).geodesic(true)
        mMap?.addPolyline(opcionesLinea)

        // ¡CORRECCIÓN! Eliminamos el bucle duplicado que dibujaba marcadores fantasma encima de los verdes

        Toast.makeText(requireContext(), "✅ Trayecto optimizado.", Toast.LENGTH_SHORT).show()
        rutaCalculadaPreviamente = true
    }

    override fun onResume() {
        super.onResume()

        mMap?.let {
            if (rutaCalculadaPreviamente) {
                ejecutarAlgoritmoRutas()
            } else {
                refrescarMapa()
            }
        }
    }
}