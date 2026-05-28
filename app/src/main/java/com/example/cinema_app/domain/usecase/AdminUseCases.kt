package com.example.cinema_app.domain.usecase

import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.model.Pricing
import com.example.cinema_app.domain.repository.AdminRepository

class GetAdminStatsUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(): Result<AdminStats> = repository.stats()
}

class GetPricingUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(): Result<Pricing> = repository.pricing()
}

class UpdatePricingUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(pricing: Pricing): Result<Pricing> = repository.updatePricing(pricing)
}

class ResetBookingsUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(): Result<AdminStats> = repository.resetBookings()
}

class AdminUseCases(
    val getStats: GetAdminStatsUseCase,
    val getPricing: GetPricingUseCase,
    val updatePricing: UpdatePricingUseCase,
    val resetBookings: ResetBookingsUseCase,
)
