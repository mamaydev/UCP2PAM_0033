package com.mamay.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class BodyLogin(
    val email: String,
    val password: String
)

@Serializable
data class BodyDaftar(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class ResponsDaftar(
    val message: String = ""
)

@Serializable
data class DataPengguna(
    val id: String = "",
    val username: String = ""
)

@Serializable
data class ResponsLogin(
    val message: String = "",
    val token: String = "",
    val user: DataPengguna = DataPengguna()
)
