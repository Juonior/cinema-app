package com.example.cinema_app.data.remote.api

import com.example.cinema_app.data.remote.dto.AdminStatsDto
import com.example.cinema_app.data.remote.dto.AuthResponseDto
import com.example.cinema_app.data.remote.dto.BookingDto
import com.example.cinema_app.data.remote.dto.CreateBookingRequestDto
import com.example.cinema_app.data.remote.dto.LoginRequestDto
import com.example.cinema_app.data.remote.dto.MovieDto
import com.example.cinema_app.data.remote.dto.PricingDto
import com.example.cinema_app.data.remote.dto.RegisterRequestDto
import com.example.cinema_app.data.remote.dto.SeatMapDto
import com.example.cinema_app.data.remote.dto.ShowtimeDto
import com.example.cinema_app.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Retrofit contract for the CinePass backend. Auth header is added by an interceptor. */
interface CinePassApi {

    @GET("movies/now-showing")
    suspend fun nowShowing(): List<MovieDto>

    @GET("movies/coming-soon")
    suspend fun comingSoon(): List<MovieDto>

    @GET("movies/search")
    suspend fun search(@Query("query") query: String): List<MovieDto>

    @GET("movies/{id}")
    suspend fun movie(@Path("id") id: String): MovieDto

    @GET("movies/{id}/showtimes")
    suspend fun showtimes(@Path("id") id: String): List<ShowtimeDto>

    @GET("showtimes/{id}/seats")
    suspend fun seats(@Path("id") id: String): SeatMapDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @GET("me")
    suspend fun me(): UserDto

    @GET("bookings")
    suspend fun bookings(): List<BookingDto>

    @POST("bookings")
    suspend fun createBooking(@Body body: CreateBookingRequestDto): BookingDto

    @DELETE("bookings/{id}")
    suspend fun cancelBooking(@Path("id") id: String)

    @GET("admin/stats")
    suspend fun adminStats(): AdminStatsDto

    @GET("admin/pricing")
    suspend fun adminPricing(): PricingDto

    @PUT("admin/pricing")
    suspend fun updatePricing(@Body body: PricingDto): PricingDto

    @POST("admin/reset")
    suspend fun adminReset(): AdminStatsDto
}
