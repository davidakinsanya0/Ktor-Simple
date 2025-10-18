package com.example

import com.example.auth.JwtConfig
import com.example.db.DatabaseFactory
import com.example.stripe.StripeConfig
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    JwtConfig.configureKtor(this)
    // StripeConfig.init()
    DatabaseFactory.init()
    configureRouting()
}
