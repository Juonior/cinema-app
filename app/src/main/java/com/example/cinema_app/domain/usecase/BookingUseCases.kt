package com.example.cinema_app.domain.usecase

import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.domain.repository.CinemaRepository
import kotlinx.coroutines.flow.Flow

class ObserveBookingDraftUseCase(private val repository: CinemaRepository) {
    operator fun invoke(): Flow<BookingDraft?> = repository.draft
}

class SetBookingDraftUseCase(private val repository: CinemaRepository) {
    operator fun invoke(draft: BookingDraft) = repository.setDraft(draft)
}

class ConfirmBookingUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(): Result<Booking> = repository.confirmBooking()
}

class ObserveTicketsUseCase(private val repository: CinemaRepository) {
    operator fun invoke(): Flow<List<Booking>> = repository.tickets
}

class RefreshTicketsUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshTickets()
}

class CancelBookingUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.cancelBooking(id)
}

class GetTicketUseCase(private val repository: CinemaRepository) {
    operator fun invoke(id: String): Booking? = repository.ticketById(id)
}

/** Bundle of booking-related use cases. */
class BookingUseCases(
    val observeDraft: ObserveBookingDraftUseCase,
    val setDraft: SetBookingDraftUseCase,
    val confirmBooking: ConfirmBookingUseCase,
    val observeTickets: ObserveTicketsUseCase,
    val refreshTickets: RefreshTicketsUseCase,
    val cancelBooking: CancelBookingUseCase,
    val getTicket: GetTicketUseCase,
)
