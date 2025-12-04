package com.example.idejmobile.ui.alumnos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.idejmobile.data.model.Alumno
import com.example.idejmobile.databinding.ItemAlumnoBinding

class AlumnoAdapter(
    private var lista: List<Alumno>,
    private val onClick: (Alumno) -> Unit
) : RecyclerView.Adapter<AlumnoAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAlumnoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Alumno) {
            binding.txtNombre.text = item.nombre_completo
            binding.txtMatricula.text = "Matrícula: ${item.matricula}"

            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAlumnoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    fun updateData(newList: List<Alumno>) {
        lista = newList
        notifyDataSetChanged()
    }

    fun actualizarLista(nuevaLista: List<Alumno>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
