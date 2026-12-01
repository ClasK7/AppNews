package com.example.appnews

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Noticia(
    val id: Int,
    val titulo: String,
    val categoria: String,
    @SerialName("fecha_publicacion") val fechaPublicacion: String,
    val url: String,
    val imagen: String
)

@Serializable
data class VideoYoutube(
    val id: Int,
    val titulo: String,
    @SerialName("fecha_publicacion") val fechaPublicacion: String,
    val url: String,
    val imagen: String
)

@Serializable
data class Revista(
    val id: Int,
    val titulo: String,
    val anio: Int,
    val mes: Int,
    val url: String,
    val imagen: String
)
