package com.example.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.features.auth.AuthService
import io.ktor.server.application.*
import io.ktor.server.auth.*
import java.util.Date
import io.ktor.server.auth.jwt.*

const val JWT_SECRET = "your-secret-key-change-in-production"
const val JWT_ISSUER = "task-manager"
const val JWT_AUDIENCE = "task-manager-users"
const val JWT_REALM = "task-manager-app"

fun generateToken(userId: Int, role: String): String {
    return JWT.create()
        .withIssuer(JWT_ISSUER)
        .withAudience(JWT_AUDIENCE)
        .withClaim("userId", userId)
        .withClaim("role", role)
        .withIssuedAt(Date())
        .withExpiresAt(Date(System.currentTimeMillis() + 86400000))
        .sign(Algorithm.HMAC256(JWT_SECRET))
}

fun Application.configureSecurity() {
    authentication {
        jwt("auth-jwt") {
            realm = JWT_REALM
            verifier(
                JWT.require(Algorithm.HMAC256(JWT_SECRET))
                    .withIssuer(JWT_ISSUER)
                    .withAudience(JWT_AUDIENCE)
                    .build()
            )
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                val user = AuthService.findById(userId)
                // trả về JWTPrincipal nếu hợp lệ, null nếu không
                if (user != null) JWTPrincipal(credential.payload) else null
            }
        }
    }
}