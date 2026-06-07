package com.example.practica2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import coil.compose.AsyncImage

class VideojuegoAdapter(
    private val context: Context,
    private val lista: List<Videojuego>
) : BaseAdapter() {

    override fun getCount(): Int = lista.size

    override fun getItem(position: Int): Any = lista[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_videojuego, parent, false)

        val videojuego = lista[position]

        val tvNombre = view.findViewById<TextView>(R.id.tvNombre)
        val tvGenero = view.findViewById<TextView>(R.id.tvGenero)
        val tvCalificacion = view.findViewById<TextView>(R.id.tvCalificacion)
        val composeIcon = view.findViewById<ComposeView>(R.id.composeIcon)

        tvNombre.text = videojuego.nombre
        tvGenero.text = videojuego.genero
        tvCalificacion.text = "Nota: ${videojuego.calificacion}"

        composeIcon.setContent {
            AsyncImage(
                model = videojuego.icono,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }

        return view
    }
}