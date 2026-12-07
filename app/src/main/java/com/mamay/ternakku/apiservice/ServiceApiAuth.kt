package com.mamay.ternakku.apiservice

import com.mamay.ternakku.modeldata.BodyLogin
import com.mamay.ternakku.modeldata.ResponsLogin
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceApiAuth {
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: BodyLogin): ResponsLogin
}
