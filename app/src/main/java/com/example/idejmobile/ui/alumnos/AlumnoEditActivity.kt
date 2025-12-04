package com.example.idejmobile.ui.alumnos

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.idejmobile.data.api.AlumnoApiService
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.model.Alumno
import com.example.idejmobile.databinding.ActivityAlumnoEditBinding
import kotlinx.coroutines.*

class AlumnoEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlumnoEditBinding
    private lateinit var api: AlumnoApiService
    private var alumnoId: Int = -1

    private val grupos = listOf("1", "2", "3", "4")
    private val estatusAcademico = listOf("Activo", "Baja", "Suspendido")
    private val estatusFinanciero = listOf("Al Corriente", "Con Adeudo", "Becado")
    private val condiciones = listOf("Normal", "Becado")
    private val becas = listOf("0", "10", "20", "30", "40", "50")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlumnoEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(AlumnoApiService::class.java)

        inicializarSpinners()

        alumnoId = intent.getIntExtra("id", -1)
        if (alumnoId == -1) {
            Toast.makeText(this, "ID inválido", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        cargarAlumno()

        binding.btnGuardar.setOnClickListener { actualizarAlumno() }
        binding.btnEliminar.setOnClickListener { eliminarAlumno() }
    }

    private fun inicializarSpinners() {
        binding.spGrupo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, grupos)
        binding.spEstatusAcademico.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estatusAcademico)
        binding.spEstatusFinanciero.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estatusFinanciero)
        binding.spCondicion.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, condiciones)
        binding.spBeca.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, becas)
    }

    private fun cargarAlumno() {
        CoroutineScope(Dispatchers.IO).launch {
            val response = api.getOne(alumnoId)

            if (response.isSuccessful) {
                val alumno = response.body()

                withContext(Dispatchers.Main) {
                    alumno?.let { llenarFormulario(it) }
                }
            }
        }
    }

    private fun llenarFormulario(a: Alumno) {
        binding.etMatricula.setText(a.matricula)
        binding.etNombre.setText(a.nombre_completo)
        binding.etCorreo.setText(a.correo)
        binding.etTelefono.setText(a.telefono)

        binding.spGrupo.setSelection(grupos.indexOf(a.grupo_id.toString()))
        binding.spEstatusAcademico.setSelection(estatusAcademico.indexOf(a.estatus_academico))
        binding.spEstatusFinanciero.setSelection(estatusFinanciero.indexOf(a.estatus_financiero))
        binding.spCondicion.setSelection(condiciones.indexOf(a.condicion_alumno))
        binding.spBeca.setSelection(becas.indexOf(a.beca_porcentaje.toString()))
    }

    private fun actualizarAlumno() {

        val data = mapOf(
            "matricula" to binding.etMatricula.text.toString(),
            "nombre_completo" to binding.etNombre.text.toString(),
            "correo" to binding.etCorreo.text.toString(),
            "telefono" to binding.etTelefono.text.toString(),

            // 🔥 CORREGIDOS → AHORA SON ENTEROS REALES
            "grupo_id" to binding.spGrupo.selectedItem.toString().toInt(),
            "estatus_academico" to binding.spEstatusAcademico.selectedItem.toString(),
            "estatus_financiero" to binding.spEstatusFinanciero.selectedItem.toString(),
            "condicion_alumno" to binding.spCondicion.selectedItem.toString(),
            "beca_porcentaje" to binding.spBeca.selectedItem.toString().toInt()
        )

        CoroutineScope(Dispatchers.IO).launch {
            val response = api.update(alumnoId, data)

            withContext(Dispatchers.Main) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AlumnoEditActivity, "Actualizado", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@AlumnoEditActivity,
                        "Error al actualizar (${response.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun eliminarAlumno() {
        CoroutineScope(Dispatchers.IO).launch {
            val response = api.delete(alumnoId)

            withContext(Dispatchers.Main) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AlumnoEditActivity, "Eliminado", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this@AlumnoEditActivity, "Error al eliminar", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
