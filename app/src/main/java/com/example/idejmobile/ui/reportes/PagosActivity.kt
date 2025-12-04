package com.example.idejmobile.ui.reportes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.ReporteApiService
import com.example.idejmobile.data.model.PagoModel
import com.example.idejmobile.databinding.ActivityPagosBinding

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.core.widget.addTextChangedListener
class PagosActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPagosBinding
    private lateinit var api: ReporteApiService
    private lateinit var adapter: ReportePagoAdapter
    private val listaPagos = mutableListOf<PagoModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPagosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        api = ApiClient.retrofit.create(ReporteApiService::class.java)

        adapter = ReportePagoAdapter(listaPagos)
        binding.rvPagos.layoutManager = LinearLayoutManager(this)
        binding.rvPagos.adapter = adapter

        cargarPagos()
        activarBuscador()
    }

    private fun cargarPagos() {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.getPagos()

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    listaPagos.clear()
                    listaPagos.addAll(res.body()!!)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@PagosActivity, "Error al cargar pagos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun activarBuscador() {
        binding.searchPago.addTextChangedListener { text ->
            val matricula = text?.toString()?.trim() ?: ""

            if (matricula.isNotEmpty()) {
                buscarPagos(matricula)
            } else {
                cargarPagos()
            }
        }
    }

    private fun buscarPagos(matricula: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val res = api.buscarPagosPorAlumno(matricula)

            withContext(Dispatchers.Main) {
                if (res.isSuccessful) {
                    adapter.actualizarLista(res.body()!!)
                } else {
                    Toast.makeText(this@PagosActivity, "No se encontraron pagos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}