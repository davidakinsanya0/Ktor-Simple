package com.example

import com.example.routes.authRoutes
import com.example.routes.stripeRoutes
import com.example.routes.testRoutes
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        authRoutes()
        stripeRoutes()
        testRoutes()

        authenticate("auth-jwt") {}

        get("/") {
            call.respondText("Hello World!")
        }
    }
}
