package com.example.features.auth

import com.example.models.LoginRequest
import com.example.models.LoginResponse
import io.ktor.server.plugins.ratelimit.*
import com.example.models.RegisterRequest
import com.example.plugins.generateToken
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    route("/auth") {

        // POST /auth/register
        post("/register") {
            val body = call.receive<RegisterRequest>()

            // Validate input
            if (body.username.isBlank() || body.email.isBlank() || body.password.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "All fields are required"))
                return@post
            }

            val user = AuthService.register(body.username, body.email, body.password)

            // null nghĩa là email đã tồn tại
            if (user == null) {
                call.respond(HttpStatusCode.Conflict, mapOf("error" to "Email already exists"))
                return@post
            }

            call.respond(HttpStatusCode.Created, user)
        }

        // POST /auth/login
        rateLimit(RateLimitName("login")) {
            post("/login") {
                val body = call.receive<LoginRequest>()

                val user = AuthService.login(body.email, body.password)

                if (user == null) {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid email or password"))
                    return@post
                }

                val token = generateToken(user.id, user.role)
                call.respond(LoginResponse(token = token, user = user))
            }
        }

    }

    // Route chỉ ADMIN mới vào được
    authenticate("auth-jwt") {
        route("/admin") {
            get("/users") {
                val principal = call.principal<JWTPrincipal>()
                val role = principal?.payload?.getClaim("role")?.asString()

                if (role != "ADMIN") {
                    call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Admins only"))
                    return@get
                }

                val users = AuthService.findAll()
                call.respond(users)
            }
        }
    }
}