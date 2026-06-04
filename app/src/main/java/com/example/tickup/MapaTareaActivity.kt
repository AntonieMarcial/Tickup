package com.example.tickup

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Pantalla de Mapa - Adaptada del Lab 11.
 *
 * Conceptos del Lab 11 implementados:
 * - OnMapReadyCallback para saber cuando el mapa está listo
 * - FusedLocationProviderClient para obtener la ubicación GPS
 * - SupportMapFragment para el fragmento del mapa
 * - LatLng, MarkerOptions para el marcador de ubicación
 * - CameraUpdateFactory para hacer zoom al marcador
 * - Permisos ACCESS_FINE_LOCATION y ACCESS_COARSE_LOCATION
 * - onRequestPermissionsResult para manejar la respuesta del usuario
 */
class MapaTareaActivity : AppCompatActivity(), OnMapReadyCallback {

    // Variables del Lab 11
    var currentLocation: Location? = null
    var fusedLocationProviderClient: FusedLocationProviderClient? = null
    private val REQUEST_CODE = 101

    private lateinit var toolbar: Toolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mapa)

        // Configurar toolbar
        toolbar = findViewById(R.id.toolbarMapa)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Inicializar fused location (paso 19 del Lab 11)
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)

        // Llamar a la función que pide permisos y obtiene ubicación
        appUserMap()
    }

    /**
     * Función appUserMap() - Adaptada del Lab 11 (paso 22).
     * Verifica permisos de ubicación. Si no los tiene, los pide.
     * Si los tiene, obtiene la última ubicación y carga el mapa.
     */
    private fun appUserMap() {
        // Verificar permisos (igual que el Lab 11)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Pedir permisos al usuario (igual que el Lab 11)
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_CODE
            )
            return
        }

        // Obtener última ubicación (igual que el Lab 11)
        val task = fusedLocationProviderClient!!.lastLocation
        task.addOnSuccessListener { location ->
            if (location != null) {
                currentLocation = location
                // Obtener el fragmento del mapa y cargar el callback
                val supportMapFragment =
                    (supportFragmentManager.findFragmentById(R.id.myMap) as SupportMapFragment?)
                supportMapFragment!!.getMapAsync(this)
            }
        }
    }

    /**
     * onMapReady() - Callback del Lab 11 (paso 23).
     * Se ejecuta cuando el mapa está listo.
     * Coloca un marcador en la ubicación del usuario y hace zoom.
     */
    override fun onMapReady(mMap: GoogleMap) {
        // Crear LatLng con la ubicación actual (igual que el Lab 11)
        val myUserLocation = LatLng(currentLocation!!.latitude, currentLocation!!.longitude)

        // Crear marcador con título "Tu Ubicación" (como "Your Location" del Lab 11)
        val markerOptions = MarkerOptions().position(myUserLocation).title("Tu Ubicación")

        // Hacer zoom al marcador (igual que el Lab 11, zoom 15f)
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myUserLocation, 15f))

        // Agregar el marcador al mapa (igual que el Lab 11)
        mMap.addMarker(markerOptions)
    }

    /**
     * onRequestPermissionsResult() - Del Lab 11 (paso 23).
     * Si el usuario acepta los permisos, vuelve a llamar appUserMap().
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    appUserMap()
                }
            }
        }
    }
}
