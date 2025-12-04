package com.example.idejmobile.ui.reportes

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.idejmobile.R
import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.ReporteApiService
import kotlinx.coroutines.*

class ReportesActivity : AppCompatActivity() {

    private lateinit var api: ReporteApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reportes)

        api = ApiClient.retrofit.create(ReporteApiService::class.java)

        cargarTotales()

        // Navegación a vistas detalladas
        findViewById<LinearLayout>(R.id.cardCargos).setOnClickListener {
            startActivity(Intent(this, CargosActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardPagos).setOnClickListener {
            startActivity(Intent(this, PagosActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardAdeudos).setOnClickListener {
            startActivity(Intent(this, AdeudosActivity::class.java))
        }
    }

    private fun cargarTotales() {

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = api.getReportes(null, null, null, null, null, "Todos")

                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        val r = resp.body()!!

                        findViewById<TextView>(R.id.tvTotalCargos).text = "$${r.totalCargos}"
                        findViewById<TextView>(R.id.tvTotalPagos).text = "$${r.totalPagos}"
                        findViewById<TextView>(R.id.tvTotalAdeudo).text = "$${r.totalAdeudo}"

                    } else {
                        Toast.makeText(this@ReportesActivity, "Error al obtener totales", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ReportesActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
