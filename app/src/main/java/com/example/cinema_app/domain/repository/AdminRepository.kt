package com.example.cinema_app.domain.repository

import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.model.Pricing

/** Admin-only analytics and management contract (backed by protected admin endpoints). */
interface AdminRepository {
    suspend fun stats(): Result<AdminStats>
    suspend fun pricing(): Result<Pricing>
    suspend fun updatePricing(pricing: Pricing): Result<Pricing>
    suspend fun resetBookings(): Result<AdminStats>
}
