package com.example.modulo_solicitudes.data.remote

import com.google.gson.annotations.SerializedName

data class ServicioCatalogoDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("servicio")
    val servicio: String,
    @SerializedName("categoria")
    val categoria: String,
    @SerializedName("descripcion")
    val descripcion: String
)
