package com.example.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.ratelimit.*
import kotlin.time.Duration.Companion.seconds

fun Application.configureRateLimit() {
    install(RateLimit) {
        register(RateLimitName("login")) {
            rateLimiter(limit = 5, refillPeriod = 60.seconds) // 5 lần / phút
        }
        register(RateLimitName("api")) {
            rateLimiter(limit = 100, refillPeriod = 60.seconds) // 100 lần / phút
        }
    }
}