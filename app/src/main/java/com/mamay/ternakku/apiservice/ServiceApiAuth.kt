package com.mamay.ternakku.apiservice

import com.mamay.ternakku.modeldata.BodyDaftar
import com.mamay.ternakku.modeldata.BodyLogin
import com.mamay.ternakku.modeldata.ResponsDaftar
import com.mamay.ternakku.modeldata.ResponsLogin
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceApiAuth {
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: BodyLogin): ResponsLogin

    @POST("api/v1/auth/register")
    suspend fun daftar(@Body body: BodyDaftar): ResponsDaftar
}
