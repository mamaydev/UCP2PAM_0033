package com.mamay.ternakku.repositori

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sesiRepository: SesiRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val asli = chain.request()
        val token = sesiRepository.ambilToken()
        val butuhToken = token != null && !asli.url.encodedPath.contains("/auth/")

        val request = if (butuhToken) {
            asli.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            asli
        }
        return chain.proceed(request)
    }
}
