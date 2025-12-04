package com.example.idejmobile.ui.reportes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.idejmobile.R
import com.example.idejmobile.data.model.PagoModel

class ReportePagoAdapter(
    private var lista: List<PagoModel>
) : RecyclerView.Adapter<ReportePagoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAlumno: TextView = view.findViewById(R.id.tvAlumno)
        val tvPrograma: TextView = view.findViewById(R.id.tvPrograma)
        val tvGrupo: TextView = view.findViewById(R.id.tvGrupo)
        val tvMonto: TextView = view.findViewById(R.id.tvMonto)
        val tvFecha: TextView = view.findViewById(R.id.tvFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reporte_pago, parent, false)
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

    fun actualizarLista(nuevaLista: List<PagoModel>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
