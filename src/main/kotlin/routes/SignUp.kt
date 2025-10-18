package com.example.routes

import com.example.auth.JwtConfig
import com.example.auth.LoginRequest
import com.example.db.Tier
import com.example.db.table.Users
import com.example.util.PasswordUtil
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

@Serializable
data class SignupRequest(val email: String,
                         val password: String,
                         val tier: Tier = Tier.FREE)


fun Route.authRoutes() {

    // 🔹 Signup → Creates user + issues JWT
    post("/signup") {
        val request = call.receive<SignupRequest>()

        // Check if email already exists
        val existing = transaction {
            Users.select { Users.email eq request.email }.singleOrNull()
        }
        if (existing != null) {
            call.respond(HttpStatusCode.Conflict, null)
            return@post
        }

        val userId = UUID.randomUUID().toString()
        val hashedPassword = PasswordUtil.hash(request.password)

        transaction {
            Users.insert {
                it[id] = userId
                it[email] = request.email
                it[passwordHash] = hashedPassword
                it[tier] = request.tier
                it[createdAt] = System.currentTimeMillis()
                it[updatedAt] = System.currentTimeMillis()
            }
        }

        val token = JwtConfig.makeToken(userId, request.email)
        call.respond(HttpStatusCode.Created, null)
    }

    // 🔹 Login → Authenticate existing user
    post("/login") {
        val request = call.receive<LoginRequest>()

        val userRow = transaction {
            Users.select { Users.email eq request.email }.singleOrNull()
        }

        if (userRow == null) {
            call.respond(HttpStatusCode.Unauthorized, null)
            return@post
        }

        val storedHash = userRow[Users.passwordHash]
        if (!PasswordUtil.verify(request.password, storedHash)) {
            call.respond(HttpStatusCode.Unauthorized, null)
            return@post
        }

        val token = JwtConfig.makeToken(userRow[Users.id], userRow[Users.email])
        call.respond(mapOf("token" to token), null)
    }
}