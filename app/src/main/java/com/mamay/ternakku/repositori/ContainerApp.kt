package com.mamay.ternakku.repositori

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.mamay.ternakku.BuildConfig
import com.mamay.ternakku.apiservice.ServiceApiAuth
import com.mamay.ternakku.apiservice.ServiceApiHewan
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sesiRepository: SesiRepository
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    private val prefsSesi = PrefsSesiRepository(context)
    override val sesiRepository: SesiRepository = prefsSesi

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(prefsSesi))
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
                redactHeader("Authorization")
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.TERNAK_API_BASE_URL)
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val serviceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }
    private val serviceApiHewan by lazy {
        retrofit.create(ServiceApiHewan::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth)
    }
    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(serviceApiHewan)
    }
}
