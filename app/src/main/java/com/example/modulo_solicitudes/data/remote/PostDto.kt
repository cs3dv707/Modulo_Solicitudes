package com.example.modulo_solicitudes.data.remote

import com.google.gson.annotations.SerializedName

data class PostDto(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("body")
    val body: String? = null,
    @SerializedName("userId")
    val userId: Int? = 1
)
