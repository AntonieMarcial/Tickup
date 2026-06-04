package com.example.tickup

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

/**
 * Pantalla principal de la app (Fase 1 - Arquitectura Moderna).
 * Se elmina la Toolbar rígida para dar paso al diseño Premium de pantalla completa.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var btnAgregarTarea: FloatingActionButton
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var toolbar: Toolbar

    // Launcher para el resultado de agregar/editar tarea
    private val agregarTareaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {

            val nombre = result.data?.getStringExtra("nombre_tarea") ?: "Nueva tarea"

            // 1. Buscamos el contenedor principal de la actividad para colgar el mensaje
            val contenedor = findViewById<View>(R.id.fragmentContainer)

            // 2. Creamos el Snackbar con el mensaje de éxito dinámico
            val snackbar = Snackbar.make(contenedor, "✅ Tarea \"$nombre\" guardada con éxito", Snackbar.LENGTH_SHORT)

            // 3. Extraemos los parámetros de diseño para alterar la gravedad de Material 3
            val snackbarView = snackbar.view
            val params = snackbarView.layoutParams

            // MODIFICACIÓN DE PARÁMETROS (Manteniendo tu estructura segura)
            if (params is android.widget.FrameLayout.LayoutParams) {
                // Sumamos el centrado horizontal usando el operador 'or'
                params.gravity = android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL
                params.topMargin = 180
                // Forzamos a que mida solo lo necesario y no se estire a la izquierda
                params.width = android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
                snackbarView.layoutParams = params
            } else if (params is androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams) {
                params.gravity = android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL
                params.topMargin = 180
                params.width = androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams.WRAP_CONTENT
                snackbarView.layoutParams = params
            }

            // 4. Mostramos el resultado flotando arriba y centrado
            snackbar.show()
        }
    }

    private val configuracionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        actualizarLista()
    }

    // Permiso de notificaciones
    private val permisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TareaRepository.inicializar(this)

        // Inflamos el diseño corregido (Cascarón de la App)
        setContentView(R.layout.activity_main)

        // Crear canal de notificaciones y pedir permisos
        NotificacionHelper.crearCanal(this)
        pedirPermisoNotificaciones()

        // Inicializar vistas
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "TickUp"

        // Configurar clic del FAB
        btnAgregarTarea.setOnClickListener {
            val intent = Intent(this, AgregarTareaActivity::class.java)
            agregarTareaLauncher.launch(intent)
        }

        // =============================================
        // 1. CONFIGURAR ESCUCHA DE LA BARRA INFERIOR PRIMERO
        // =============================================
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tareas -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TareasFragment())
                        .commit()
                    btnAgregarTarea.visibility = View.VISIBLE
                    true
                }
                R.id.nav_mapa -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, RutasFragment())
                        .commit()
                    btnAgregarTarea.visibility = View.GONE
                    true
                }
                R.id.nav_analitica -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, AnaliticaFragment())
                        .commit()
                    btnAgregarTarea.visibility = View.GONE
                    true
                }
                else -> false
            }
        }

        // =============================================
        // 2. EVALUAR SEÑALES DE ARRANQUE (CORREGIDO)
        // =============================================
        if (savedInstanceState == null) {
            val destino = intent.getStringExtra("pantalla_destino")
            if (destino == "rutas") {
                // Al estar ya configurado el listener arriba, esto llamará correctamente a RutasFragment
                bottomNavigation.selectedItemId = R.id.nav_mapa
            } else {
                // Si no viene del widget, cargamos la lista normal por defecto
                bottomNavigation.selectedItemId = R.id.nav_tareas
            }
        }

        val solicitudPeriodica = androidx.work.PeriodicWorkRequestBuilder<RecordatorioWorker>(
            12, java.util.concurrent.TimeUnit.HOURS
        ).build()

        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "RecordatorioInteligente",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            solicitudPeriodica
        )
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()

        val fragmentActual = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        when (fragmentActual) {
            is TareasFragment -> bottomNavigation.menu.findItem(R.id.nav_tareas)?.isChecked = true
            is AnaliticaFragment -> bottomNavigation.menu.findItem(R.id.nav_analitica)?.isChecked = true
            is RutasFragment -> bottomNavigation.menu.findItem(R.id.nav_mapa)?.isChecked = true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        return true
    }

    fun actualizarLista() {
        val fragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (fragment is TareasFragment) {
            fragment.actualizarLista()
        }
    }

    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        val destino = intent.getStringExtra("pantalla_destino")
        if (destino == "rutas") {
            bottomNavigation.selectedItemId = R.id.nav_mapa
        }
    }
}
