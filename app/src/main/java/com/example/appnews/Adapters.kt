package com.example.appnews

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide

class NoticiaAdapter(context: Context, noticias: List<Noticia>) :
    ArrayAdapter<Noticia>(context, 0, noticias) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_noticia, parent, false)
        val noticia = getItem(position) ?: return view

        val ivPortada = view.findViewById<ImageView>(R.id.ivPortada)
        val tvCategoria = view.findViewById<TextView>(R.id.tvCategoria)
        val tvTitulo = view.findViewById<TextView>(R.id.tvTitulo)
        val tvFecha = view.findViewById<TextView>(R.id.tvFecha)
        val tvAccion = view.findViewById<TextView>(R.id.tvAccion)

        tvCategoria.visibility = View.VISIBLE
        tvCategoria.text = noticia.categoria
        tvTitulo.text = noticia.titulo
        tvFecha.text = noticia.fechaPublicacion
        tvAccion.text = "Leer más"

        Glide.with(context)
            .load(noticia.imagen)
            .centerCrop()
            .into(ivPortada)

        return view
    }
}

class VideoAdapter(context: Context, videos: List<VideoYoutube>) :
    ArrayAdapter<VideoYoutube>(context, 0, videos) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Reutilizamos el layout de noticia porque la estructura es idéntica
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_noticia, parent, false)
        val video = getItem(position) ?: return view

        val ivPortada = view.findViewById<ImageView>(R.id.ivPortada)
        val tvCategoria = view.findViewById<TextView>(R.id.tvCategoria)
        val tvTitulo = view.findViewById<TextView>(R.id.tvTitulo)
        val tvFecha = view.findViewById<TextView>(R.id.tvFecha)
        val tvAccion = view.findViewById<TextView>(R.id.tvAccion)

        // Ocultamos la categoría porque los videos no tienen ese campo
        tvCategoria.visibility = View.GONE
        tvTitulo.text = video.titulo
        tvFecha.text = video.fechaPublicacion
        tvAccion.text = "Ver video"

        Glide.with(context)
            .load(video.imagen)
            .centerCrop()
            .into(ivPortada)

        return view
    }
}

class RevistaAdapter(context: Context, revistas: List<Revista>) :
    ArrayAdapter<Revista>(context, 0, revistas) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_revista, parent, false)
        val revista = getItem(position) ?: return view

        val ivPortadaRevista = view.findViewById<ImageView>(R.id.ivPortadaRevista)
        val tvTituloRevista = view.findViewById<TextView>(R.id.tvTituloRevista)
        val tvFechaRevista = view.findViewById<TextView>(R.id.tvFechaRevista)

        tvTituloRevista.text = revista.titulo
        // Formato para mostrar Mes / Año
        tvFechaRevista.text = "Mes: ${revista.mes} | Año: ${revista.anio}"

        Glide.with(context)
            .load(revista.imagen)
            .centerCrop()
            .into(ivPortadaRevista)

        return view
    }
}
