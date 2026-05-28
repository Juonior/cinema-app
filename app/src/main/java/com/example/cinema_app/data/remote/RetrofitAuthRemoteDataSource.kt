package com.example.cinema_app.data.remote

import com.example.cinema_app.data.remote.api.CinePassApi
import com.example.cinema_app.data.remote.dto.LoginRequestDto
import com.example.cinema_app.data.remote.dto.RegisterRequestDto
import com.example.cinema_app.data.remote.dto.toDomain

/** Real backend implementation of [AuthRemoteDataSource] over Retrofit. */
class RetrofitAuthRemoteDataSource(private val api: CinePassApi) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): AuthResult {
        val response = api.login(LoginRequestDto(email.trim(), password))
        return AuthResult(response.user.toDomain(), response.token)
    }

    override suspend fun register(name: String, email: String, password: String): AuthResult {
        val response = api.register(RegisterRequestDto(name.trim(), email.trim(), password))
        return AuthResult(response.user.toDomain(), response.token)
    }
}
