package com.example.idejmobile.ui.alumnos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.AlumnoApiService
import com.example.idejmobile.databinding.ActivityAlumnoListBinding
import kotlinx.coroutines.*

class AlumnoListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlumnoListBinding
    private lateinit var adapter: AlumnoAdapter
    private lateinit var api: AlumnoApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlumnoListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(AlumnoApiService::class.java)

        adapter = AlumnoAdapter(listOf()) {
            val intent = Intent(this, AlumnoEditActivity::class.java)
            intent.putExtra("id", it.id)
            startActivity(intent)
        }

        binding.rvAlumnos.layoutManager = LinearLayoutManager(this)
        binding.rvAlumnos.adapter = adapter

        binding.btnAddAlumno.setOnClickListener {
            startActivity(Intent(this, AlumnoCreateActivity::class.java))
        }

        cargarAlumnos()
    }

    override fun onResume() {
        super.onResume()
        cargarAlumnos()
    }

    private fun cargarAlumnos() {
        CoroutineScope(Dispatchers.IO).launch {
            val response = api.getAll()
            if (response.isSuccessful) {
                val data = response.body() ?: listOf()
                withContext(Dispatchers.Main) {
                    adapter.updateData(data)
                }
            }
        }
    }
}
