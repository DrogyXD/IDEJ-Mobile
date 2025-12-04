package com.example.idejmobile.ui.alumnos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.idejmobile.R
import com.example.idejmobile.data.api.AlumnoApiService
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.databinding.ActivityAlumnoCreateBinding
import kotlinx.coroutines.*

class AlumnoCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlumnoCreateBinding
    private lateinit var api: AlumnoApiService

    private val grupos = listOf("1", "2", "3", "4")
    private val estatusAcademico = listOf("Activo", "Baja", "Suspendido")
    private val estatusFinanciero = listOf("Al Corriente", "Con Adeudo", "Becado")
    private val condiciones = listOf("Normal", "Becado")
    private val becas = listOf("0", "10", "20", "30", "40", "50")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAlumnoCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(AlumnoApiService::class.java)

        inicializarSpinners()
        crearCanalNotificaciones()

        binding.btnGuardar.setOnClickListener {
            crearAlumno()
        }
    }

    private fun inicializarSpinners() {
        binding.spGrupo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, grupos)
        binding.spEstatusAcademico.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estatusAcademico)
        binding.spEstatusFinanciero.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estatusFinanciero)
        binding.spCondicion.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, condiciones)
        binding.spBeca.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, becas)
    }

    // ------------------------------------------------------------
    //  CANAL DE NOTIFICACIONES
    // ------------------------------------------------------------
    private fun crearCanalNotificaciones() {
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

    // ------------------------------------------------------------
    //  NOTIFICACIÓN DE NUEVO ALUMNO
    // ------------------------------------------------------------
    private fun notificarNuevoAlumno(nombreAlumno: String) {
        val builder = NotificationCompat.Builder(this, "idej_alumnos_channel")
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle("Nuevo alumno registrado")
            .setContentText("Se agregó a $nombreAlumno al sistema IDEJ-SCA.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        NotificationManagerCompat.from(this)
            .notify(System.currentTimeMillis().toInt(), builder.build())
    }

    // ------------------------------------------------------------
    //  CREAR ALUMNO (API)
    // ------------------------------------------------------------
    private fun crearAlumno() {

        val nombreIngresado = binding.etNombre.text.toString()

        val data = mapOf(
            "matricula" to binding.etMatricula.text.toString(),
            "nombre_completo" to nombreIngresado,
            "correo" to binding.etCorreo.text.toString(),
            "telefono" to binding.etTelefono.text.toString(),

            "grupo_id" to binding.spGrupo.selectedItem.toString().toInt(),
            "estatus_academico" to binding.spEstatusAcademico.selectedItem.toString(),
            "estatus_financiero" to binding.spEstatusFinanciero.selectedItem.toString(),
            "condicion_alumno" to binding.spCondicion.selectedItem.toString(),
            "beca_porcentaje" to binding.spBeca.selectedItem.toString().toInt()
        )

        CoroutineScope(Dispatchers.IO).launch {
            val response = api.create(data)

            withContext(Dispatchers.Main) {
                if (response.isSuccessful) {

                    Toast.makeText(
                        this@AlumnoCreateActivity,
                        "Alumno creado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    // 🔥 DISPARAR LA NOTIFICACIÓN
                    notificarNuevoAlumno(nombreIngresado)

                    finish()

                } else {
                    Toast.makeText(
                        this@AlumnoCreateActivity,
                        "Error al crear (${response.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
