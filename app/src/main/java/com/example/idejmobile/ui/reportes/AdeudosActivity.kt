package com.example.idejmobile.ui.reportes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.ReporteApiService
import com.example.idejmobile.data.model.CargoModel
import com.example.idejmobile.databinding.ActivityAdeudosBinding

// 🔥 IMPORTS NECESARIOS PARA COROUTINES
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 🔥 IMPORT para addTextChangedListener
import androidx.core.widget.addTextChangedListener

class AdeudosActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdeudosBinding
    private lateinit var api: ReporteApiService
    private lateinit var adapter: ReporteCargoAdapter
    private val listaAdeudos = mutableListOf<CargoModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdeudosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(ReporteApiService::class.java)

        adapter = ReporteCargoAdapter(listaAdeudos)
        binding.rvAdeudos.layoutManager = LinearLayoutManager(this)
        binding.rvAdeudos.adapter = adapter

        cargarAdeudos()
        activarBuscador()
    }

    private fun cargarAdeudos() {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.getAdeudos()

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    listaAdeudos.clear()
                    listaAdeudos.addAll(res.body()!!)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@AdeudosActivity, "Error al cargar adeudos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun activarBuscador() {
        binding.searchAdeudo.addTextChangedListener { text ->
            val matricula = text?.toString()?.trim() ?: ""

            if (matricula.isNotEmpty()) {
                buscarAdeudos(matricula)
            } else {
                cargarAdeudos()
            }
        }
    }

    private fun buscarAdeudos(matricula: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.buscarAdeudosPorAlumno(matricula)

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    adapter.actualizarLista(res.body()!!)
                } else {
                    Toast.makeText(this@AdeudosActivity, "No se encontraron adeudos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}