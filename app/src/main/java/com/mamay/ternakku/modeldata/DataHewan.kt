package com.mamay.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

@Serializable
data class BodyHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

@Serializable
data class ResponsDaftarHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = emptyList()
)

@Serializable
data class ResponsSatuHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

@Serializable
data class ResponsUmum(
    val success: Boolean = false,
    val message: String = ""
)
