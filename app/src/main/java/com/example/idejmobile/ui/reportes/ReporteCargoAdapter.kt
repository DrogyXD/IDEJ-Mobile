package com.example.idejmobile.ui.reportes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.idejmobile.R
import com.example.idejmobile.data.model.CargoModel

class ReporteCargoAdapter(
    private var lista: List<CargoModel>
) : RecyclerView.Adapter<ReporteCargoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAlumno = view.findViewById<TextView>(R.id.tvAlumnoCargo)
        val tvPrograma = view.findViewById<TextView>(R.id.tvProgramaCargo)
        val tvGrupo = view.findViewById<TextView>(R.id.tvGrupoCargo)
        val tvMonto = view.findViewById<TextView>(R.id.tvMontoCargo)
        val tvFecha = view.findViewById<TextView>(R.id.tvFechaCargo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reporte_cargo, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]

        holder.tvAlumno.text = item.alumno ?: "Sin nombre"
        holder.tvPrograma.text = item.programa ?: "Sin programa"
        holder.tvGrupo.text = item.grupo ?: "Sin grupo"
        holder.tvMonto.text = "$${item.monto}"
        holder.tvFecha.text = item.fecha
    }

    fun actualizarLista(nuevaLista: List<CargoModel>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}