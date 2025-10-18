package com.example.db

import com.example.db.table.ApiUsage
import com.example.db.table.CachedKataResponses
import com.example.db.table.Subscriptions
import com.example.db.table.Users
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SchemaUtils

enum class Tier { FREE, PRO, ENTERPRISE }
enum class Plan { PRO_MONTHLY, PRO_YEARLY, ENTERPRISE }
enum class SubscriptionStatus { ACTIVE, CANCELED, PAST_DUE }

object DatabaseFactory {
    fun init() {
        // TODO:
        val dotenv = io.github.cdimascio.dotenv.Dotenv.load()
        val jdbcUrl = dotenv["JDBC_DATABASE_URL"] ?: "jdbc:mysql://mysql:3306/codewars?serverTimezone=UTC"
        val dbUser = dotenv["DB_USER"] ?: "root"
        val dbPassword = dotenv["DB_PASSWORD"] ?: "password"

        Database.connect(jdbcUrl,
            driver = "com.mysql.cj.jdbc.Driver",
            user = dbUser, password = dbPassword)

        transaction {
            SchemaUtils.create(
                Users,
                Subscriptions,
                ApiUsage,
                CachedKataResponses)
        }
    }
}