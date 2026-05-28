package com.example.cinema_app.domain.model

/** Editable base ticket prices per screening format (₽). */
data class Pricing(
    val twoD: Int,
    val threeD: Int,
    val imax: Int,
    val fourDx: Int,
)
