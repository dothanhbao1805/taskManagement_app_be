package com.example.plugins

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true      // JSON trả về dễ đọc
            isLenient = true        // bỏ qua lỗi nhỏ khi parse
            ignoreUnknownKeys = true // bỏ qua field không biết
        })
    }
}