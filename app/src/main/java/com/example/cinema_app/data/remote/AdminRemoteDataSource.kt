package com.example.cinema_app.data.remote

import com.example.cinema_app.data.remote.api.CinePassApi
import com.example.cinema_app.data.remote.dto.toDomain
import com.example.cinema_app.data.remote.dto.toDto
import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.model.Pricing

interface AdminRemoteDataSource {
    suspend fun getStats(): AdminStats
    suspend fun getPricing(): Pricing
    suspend fun updatePricing(pricing: Pricing): Pricing
    suspend fun reset(): AdminStats
}

class RetrofitAdminRemoteDataSource(private val api: CinePassApi) : AdminRemoteDataSource {
    override suspend fun getStats(): AdminStats = api.adminStats().toDomain()
    override suspend fun getPricing(): Pricing = api.adminPricing().toDomain()
    override suspend fun updatePricing(pricing: Pricing): Pricing = api.updatePricing(pricing.toDto()).toDomain()
    override suspend fun reset(): AdminStats = api.adminReset().toDomain()
}
