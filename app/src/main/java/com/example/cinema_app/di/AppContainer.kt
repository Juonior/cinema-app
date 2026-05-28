package com.example.cinema_app.di

import android.content.Context
import com.example.cinema_app.BuildConfig
import com.example.cinema_app.data.local.FavoritesLocalDataSource
import com.example.cinema_app.data.local.SessionLocalDataSource
import com.example.cinema_app.data.remote.AdminRemoteDataSource
import com.example.cinema_app.data.remote.AuthInterceptor
import com.example.cinema_app.data.remote.AuthRemoteDataSource
import com.example.cinema_app.data.remote.KotlinxJsonConverterFactory
import com.example.cinema_app.data.remote.CinemaRemoteDataSource
import com.example.cinema_app.data.remote.RetrofitAdminRemoteDataSource
import com.example.cinema_app.data.remote.RetrofitAuthRemoteDataSource
import com.example.cinema_app.data.remote.RetrofitCinemaRemoteDataSource
import com.example.cinema_app.data.remote.TokenProvider
import com.example.cinema_app.data.remote.api.CinePassApi
import com.example.cinema_app.data.repository.AdminRepositoryImpl
import com.example.cinema_app.data.repository.AuthRepositoryImpl
import com.example.cinema_app.data.repository.CinemaRepositoryImpl
import com.example.cinema_app.data.repository.FavoritesRepositoryImpl
import com.example.cinema_app.domain.repository.AdminRepository
import com.example.cinema_app.domain.repository.AuthRepository
import com.example.cinema_app.domain.repository.CinemaRepository
import com.example.cinema_app.domain.repository.FavoritesRepository
import com.example.cinema_app.domain.usecase.AdminUseCases
import com.example.cinema_app.domain.usecase.AuthUseCases
import com.example.cinema_app.domain.usecase.BookingUseCases
import com.example.cinema_app.domain.usecase.CancelBookingUseCase
import com.example.cinema_app.domain.usecase.CatalogUseCases
import com.example.cinema_app.domain.usecase.ConfirmBookingUseCase
import com.example.cinema_app.domain.usecase.ContinueAsGuestUseCase
import com.example.cinema_app.domain.usecase.FavoritesUseCases
import com.example.cinema_app.domain.usecase.GetAdminStatsUseCase
import com.example.cinema_app.domain.usecase.GetPricingUseCase
import com.example.cinema_app.domain.usecase.GetComingSoonUseCase
import com.example.cinema_app.domain.usecase.GetMovieDetailsUseCase
import com.example.cinema_app.domain.usecase.GetNowShowingUseCase
import com.example.cinema_app.domain.usecase.GetSeatMapUseCase
import com.example.cinema_app.domain.usecase.GetShowtimesUseCase
import com.example.cinema_app.domain.usecase.GetTicketUseCase
import com.example.cinema_app.domain.usecase.IsFavoriteUseCase
import com.example.cinema_app.domain.usecase.LoginUseCase
import com.example.cinema_app.domain.usecase.LogoutUseCase
import com.example.cinema_app.domain.usecase.ObserveAuthStateUseCase
import com.example.cinema_app.domain.usecase.ObserveBookingDraftUseCase
import com.example.cinema_app.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.cinema_app.domain.usecase.ObserveTicketsUseCase
import com.example.cinema_app.domain.usecase.RefreshTicketsUseCase
import com.example.cinema_app.domain.usecase.RegisterUseCase
import com.example.cinema_app.domain.usecase.RequireLoginUseCase
import com.example.cinema_app.domain.usecase.ResetBookingsUseCase
import com.example.cinema_app.domain.usecase.SearchMoviesUseCase
import com.example.cinema_app.domain.usecase.SetBookingDraftUseCase
import com.example.cinema_app.domain.usecase.ToggleFavoriteUseCase
import com.example.cinema_app.domain.usecase.UpdatePricingUseCase
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/**
 * Composition root. Builds the data layer (Retrofit + DataStore) and exposes domain
 * use cases to the presentation layer. The backend base URL is [BuildConfig.API_BASE_URL].
 */
interface AppContainer {
    val catalogUseCases: CatalogUseCases
    val bookingUseCases: BookingUseCases
    val authUseCases: AuthUseCases
    val adminUseCases: AdminUseCases
    val favoritesUseCases: FavoritesUseCases
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    private val tokenProvider = TokenProvider()
    private val session = SessionLocalDataSource(appContext)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenProvider))
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val api: CinePassApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(KotlinxJsonConverterFactory(json, "application/json".toMediaType()))
        .build()
        .create(CinePassApi::class.java)

    private val cinemaRemote: CinemaRemoteDataSource = RetrofitCinemaRemoteDataSource(api)
    private val cinemaRepository: CinemaRepository = CinemaRepositoryImpl(cinemaRemote)

    private val authRemote: AuthRemoteDataSource = RetrofitAuthRemoteDataSource(api)
    private val authRepository: AuthRepository = AuthRepositoryImpl(authRemote, session, tokenProvider)

    private val adminRemote: AdminRemoteDataSource = RetrofitAdminRemoteDataSource(api)
    private val adminRepository: AdminRepository = AdminRepositoryImpl(adminRemote)

    private val favoritesRepository: FavoritesRepository =
        FavoritesRepositoryImpl(FavoritesLocalDataSource(appContext))

    init {
        // Restore the persisted token so authed requests work right after a cold start.
        runBlocking { tokenProvider.token = session.token() }
    }

    override val catalogUseCases = CatalogUseCases(
        getNowShowing = GetNowShowingUseCase(cinemaRepository),
        getComingSoon = GetComingSoonUseCase(cinemaRepository),
        getMovieDetails = GetMovieDetailsUseCase(cinemaRepository),
        searchMovies = SearchMoviesUseCase(cinemaRepository),
        getShowtimes = GetShowtimesUseCase(cinemaRepository),
        getSeatMap = GetSeatMapUseCase(cinemaRepository),
    )

    override val bookingUseCases = BookingUseCases(
        observeDraft = ObserveBookingDraftUseCase(cinemaRepository),
        setDraft = SetBookingDraftUseCase(cinemaRepository),
        confirmBooking = ConfirmBookingUseCase(cinemaRepository),
        observeTickets = ObserveTicketsUseCase(cinemaRepository),
        refreshTickets = RefreshTicketsUseCase(cinemaRepository),
        cancelBooking = CancelBookingUseCase(cinemaRepository),
        getTicket = GetTicketUseCase(cinemaRepository),
    )

    override val authUseCases = AuthUseCases(
        observeAuthState = ObserveAuthStateUseCase(authRepository),
        login = LoginUseCase(authRepository),
        register = RegisterUseCase(authRepository),
        continueAsGuest = ContinueAsGuestUseCase(authRepository),
        logout = LogoutUseCase(authRepository),
        requireLogin = RequireLoginUseCase(authRepository),
    )

    override val adminUseCases = AdminUseCases(
        getStats = GetAdminStatsUseCase(adminRepository),
        getPricing = GetPricingUseCase(adminRepository),
        updatePricing = UpdatePricingUseCase(adminRepository),
        resetBookings = ResetBookingsUseCase(adminRepository),
    )

    override val favoritesUseCases = FavoritesUseCases(
        observeIds = ObserveFavoriteIdsUseCase(favoritesRepository),
        isFavorite = IsFavoriteUseCase(favoritesRepository),
        toggle = ToggleFavoriteUseCase(favoritesRepository),
    )
}
