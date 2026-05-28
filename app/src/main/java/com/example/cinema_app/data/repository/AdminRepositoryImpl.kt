package com.example.cinema_app.data.repository

import com.example.cinema_app.data.remote.AdminRemoteDataSource
import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.model.Pricing
import com.example.cinema_app.domain.repository.AdminRepository

class AdminRepositoryImpl(
    private val remote: AdminRemoteDataSource,
) : AdminRepository {
    override suspend fun stats(): Result<AdminStats> = runCatching { remote.getStats() }
    override suspend fun pricing(): Result<Pricing> = runCatching { remote.getPricing() }
    override suspend fun updatePricing(pricing: Pricing): Result<Pricing> =
        runCatching { remote.updatePricing(pricing) }
    override suspend fun resetBookings(): Result<AdminStats> = runCatching { remote.reset() }
}
