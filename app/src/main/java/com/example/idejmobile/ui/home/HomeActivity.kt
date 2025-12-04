package com.example.idejmobile.ui.home

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.example.idejmobile.R
import com.example.idejmobile.databinding.ActivityHomeBinding
import com.example.idejmobile.ui.alumnos.AlumnosActivity
import com.example.idejmobile.ui.camara.CameraActivity
import com.example.idejmobile.ui.biometric.BiometricActivity
import com.example.idejmobile.ui.notifications.NotificationsActivity
import com.example.idejmobile.ui.login.LoginActivity
import com.example.idejmobile.ui.sensor.ProximitySensorActivity
import com.google.android.material.navigation.NavigationView
import android.widget.TextView
import com.example.idejmobile.ui.reportes.ReportesActivity


class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        // Obtener el header del NavigationView
        val headerView = binding.navView.getHeaderView(0)

// Buscar los TextViews dentro del header
        val tvNombre = headerView.findViewById<TextView>(R.id.tvHeaderNombre)
        val tvCorreo = headerView.findViewById<TextView>(R.id.tvHeaderCorreo)

// Leer SharedPreferences
        val prefs = getSharedPreferences("idej_user", MODE_PRIVATE)



        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.nav_open,
            R.string.nav_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Cargar HomeFragment por defecto
        supportFragmentManager.beginTransaction()
            .replace(R.id.home_container, HomeFragment())
            .commit()

        binding.navView.setNavigationItemSelectedListener(navigationListener)
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "idej_alumnos_channel",
                "Nuevos alumnos IDEJ",
                NotificationManager.IMPORTANCE_HIGH
            )

            channel.description = "Notificaciones cuando se registra un nuevo alumno."

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }


    private val navigationListener =
        NavigationView.OnNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.home_container, HomeFragment())
                        .commit()
                }

                R.id.nav_alumnos -> {
                    startActivity(Intent(this, AlumnosActivity::class.java))
                }

                R.id.nav_reportes -> {
                    startActivity(Intent(this, ReportesActivity::class.java))
                }

                R.id.nav_camera -> {
                    startActivity(Intent(this, CameraActivity::class.java))
                }

                R.id.nav_biometric -> {
                    startActivity(Intent(this, BiometricActivity::class.java))
                }

                R.id.nav_logout -> {
                    val prefs = getSharedPreferences("idej_prefs", MODE_PRIVATE)
                    prefs.edit().clear().apply()

                    Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }

            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
}
