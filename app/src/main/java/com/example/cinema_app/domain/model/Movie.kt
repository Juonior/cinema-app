package com.example.cinema_app.domain.model

/** A film that can be browsed and booked. */
data class Movie(
    val id: String,
    val title: String,
    val tagline: String,
    val posterUrl: String,
    val backdropUrl: String,
    val genres: List<String>,
    val rating: Double,          // 0.0 .. 10.0 (IMDb-style)
    val durationMinutes: Int,
    val releaseYear: Int,
    val ageRating: String,       // "16+", "18+", "0+"
    val synopsis: String,
    val director: String,
    val cast: List<String>,
    val isNowShowing: Boolean,   // false => "Coming soon"
) {
    val primaryGenre: String get() = genres.firstOrNull().orEmpty()
}
