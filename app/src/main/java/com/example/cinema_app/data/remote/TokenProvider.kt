package com.example.cinema_app.data.remote

/** In-memory holder for the current JWT, read synchronously by the auth interceptor. */
class TokenProvider {
    @Volatile
    var token: String? = null
}
