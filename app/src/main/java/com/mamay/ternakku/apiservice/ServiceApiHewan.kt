package com.mamay.ternakku.apiservice

import com.mamay.ternakku.modeldata.BodyHewan
import com.mamay.ternakku.modeldata.ResponsDaftarHewan
import com.mamay.ternakku.modeldata.ResponsSatuHewan
import com.mamay.ternakku.modeldata.ResponsUmum
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiHewan {
    @GET("api/v1/hewan")
    suspend fun getSemuaHewan(): ResponsDaftarHewan

    @GET("api/v1/hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): ResponsSatuHewan

    @POST("api/v1/hewan")
    suspend fun tambahHewan(@Body body: BodyHewan): ResponsSatuHewan

    @PUT("api/v1/hewan/{id}")
    suspend fun ubahHewan(@Path("id") id: Int, @Body body: BodyHewan): ResponsSatuHewan

    @DELETE("api/v1/hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): ResponsUmum
}
