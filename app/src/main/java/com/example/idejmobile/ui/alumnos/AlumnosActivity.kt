package com.example.idejmobile.ui.alumnos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.idejmobile.data.api.AlumnoApiService
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.model.Alumno
import com.example.idejmobile.databinding.ActivityAlumnosBinding
import kotlinx.coroutines.*

class AlumnosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlumnosBinding
    private lateinit var api: AlumnoApiService
    private lateinit var adapter: AlumnoAdapter
    private val alumnos = mutableListOf<Alumno>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAlumnosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(AlumnoApiService::class.java)

        // Configurar RecyclerView
        adapter = AlumnoAdapter(alumnos) { alumno ->
            abrirEditarAlumno(alumno.id!!)
        }

        binding.rvAlumnos.layoutManager = LinearLayoutManager(this)
        binding.rvAlumnos.adapter = adapter

        // Botón para agregar alumno
        binding.btnAgregarAlumno.setOnClickListener {
            startActivity(Intent(this, AlumnoCreateActivity::class.java))
        }

        cargarAlumnos()
    }

    override fun onResume() {
        super.onResume()
        cargarAlumnos()
    }

    private fun cargarAlumnos() {
        binding.progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            val response = api.getAll()

            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    alumnos.clear()
                    alumnos.addAll(lista)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(
                        this@AlumnosActivity,
                        "Error al cargar alumnos (${response.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun abrirEditarAlumno(id: Int) {
        val intent = Intent(this, AlumnoEditActivity::class.java)
        intent.putExtra("id", id)
        startActivity(intent)
    }
}
