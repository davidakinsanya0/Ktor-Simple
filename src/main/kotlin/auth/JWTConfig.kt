package com.example.auth

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import kotlinx.serialization.Serializable
import java.util.*

object JwtConfig {
    // TODO
    private const val secret = "super-secret-key"   // should come from ENV
    private const val issuer = "your-saas"
    private const val audience = "your-saas-users"
    const val realm = "Access to SaaS API"

    private val algorithm = Algorithm.HMAC256(secret)

    fun makeToken(userId: String, email: String): String {
        return JWT.create()
            .withAudience(audience)
            .withIssuer(issuer)
            .withClaim("userId", userId)
            .withClaim("email", email)
            .withExpiresAt(Date(System.currentTimeMillis() + 36_000_00)) // 1h
            .sign(algorithm)
    }

    fun configureKtor(config: Application) {
        config.install(Authentication) {
            jwt("auth-jwt") {
                realm = JwtConfig.realm
                verifier(
                    JWT
                        .require(algorithm)
                        .withAudience(audience)
                        .withIssuer(issuer)
                        .build()
                )
                validate { credential ->
                    if (credential.payload.getClaim("userId").asString().isNotEmpty()) {
                        JWTPrincipal(credential.payload)
                    } else null
                }
            }
        }
    }
}

@Serializable
data class LoginRequest(val email: String, val password: String)