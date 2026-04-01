package com.example.plugins

import com.example.features.auth.authRoutes
import com.example.features.task.taskRoutes
import com.example.features.auth.avatarRoutes
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(mapOf("message" to "Task Manager API is running!"))
        }
        authRoutes()
        avatarRoutes()
        taskRoutes()
    }
}