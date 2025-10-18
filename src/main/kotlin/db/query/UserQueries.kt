package com.example.db.query

import com.example.db.Tier
import com.example.db.table.ApiUsage
import com.example.db.table.Users
import org.jetbrains.exposed.sql.SqlExpressionBuilder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.deleteWhere
import java.util.*


object UserQueries {

    fun createUser(email: String,
                   passwordHash: String,
                   tier: String = "FREE") {

        transaction {
            Users.insert {
                it[id] = UUID.randomUUID().toString()
                it[Users.email] = email
                it[Users.passwordHash] = passwordHash
                it[Users.tier] = Tier.valueOf(tier)
                it[createdAt] = System.currentTimeMillis()
                it[updatedAt] = System.currentTimeMillis()
            }
        }
    }

    fun getUserByEmail(email: String): Map<String, Any>? {
        return transaction {
            Users.select { Users.email eq email }
                .map { row ->
                    mapOf(
                        "id" to row[Users.id],
                        "email" to row[Users.email],
                        "tier" to row[Users.tier]
                    )
                }.singleOrNull()
        }
    }


    fun incrementApiUsage(userId: String,
                          endpoint: String) {
        transaction {
            ApiUsage.update({
                (ApiUsage.userId eq userId)and
                (ApiUsage.endpoint eq endpoint) }) {

                with(SqlExpressionBuilder) {
                    it.update(requests, requests + 1)
                    it[updatedAt] = System.currentTimeMillis()
                }

            }
        }
    }


    fun deleteUser(userId: String) {
        transaction {
            Users.deleteWhere { Users.id eq userId }
        }
    }

}