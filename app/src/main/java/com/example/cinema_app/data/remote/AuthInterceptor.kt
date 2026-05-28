package com.example.cinema_app.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Adds `Authorization: Bearer <token>` to outgoing requests when a session exists. */
class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.token
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
