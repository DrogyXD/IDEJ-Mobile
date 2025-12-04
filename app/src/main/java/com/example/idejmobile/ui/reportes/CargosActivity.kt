package com.example.idejmobile.ui.reportes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.ReporteApiService
import com.example.idejmobile.data.model.CargoModel
import com.example.idejmobile.databinding.ActivityCargosBinding

// 🔥 IMPORTS NECESARIOS PARA COROUTINES
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 🔥 IMPORT para addTextChangedListener
import androidx.core.widget.addTextChangedListener

class CargosActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCargosBinding
    private lateinit var api: ReporteApiService
    private lateinit var adapter: ReporteCargoAdapter
    private val listaCargos = mutableListOf<CargoModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCargosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(ReporteApiService::class.java)

        adapter = ReporteCargoAdapter(listaCargos)
        binding.rvCargos.layoutManager = LinearLayoutManager(this)
        binding.rvCargos.adapter = adapter

        cargarCargos()
        activarBuscador()
    }

    private fun cargarCargos() {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.getCargos()

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    listaCargos.clear()
                    listaCargos.addAll(res.body()!!)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@CargosActivity, "Error al cargar cargos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun activarBuscador() {
        binding.searchCargo.addTextChangedListener { text ->
            val matricula = text?.toString()?.trim() ?: ""

            if (matricula.isNotEmpty()) {
                buscarCargos(matricula)
            } else {
                cargarCargos()
            }
        }
    }

    private fun buscarCargos(matricula: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.buscarCargosPorAlumno(matricula)

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    val lista = res.body()!!
                    adapter.actualizarLista(lista)
                } else {
                    Toast.makeText(this@CargosActivity, "No se encontraron cargos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}