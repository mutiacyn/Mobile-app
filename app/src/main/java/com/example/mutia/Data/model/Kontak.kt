package com.example.mutia.Data.model

import com.google.gson.annotations.SerializedName

data class Kontak(
    val id: Long,
    val nama: String,
    val peran: String,
    @SerializedName("no_telepon")
    val noTelepon: String,
    @SerializedName("tempat_praktik")
    val tempatPraktik: String,
    @SerializedName("create_at")
    val createAt: String? = null
)
