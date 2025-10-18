package com.example.routes

import com.example.db.query.UserQueries
import com.example.db.table.Users
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.util.reflect.typeInfo
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

@Serializable
data class UserResponse(
    val id: String,
    val email: String,
    val tier: String
)

fun Route.testRoutes() {

    get("/create-user") {
        val parameters = call.request.queryParameters
        val email = parameters["email"]
        val password = parameters["password"]

        UserQueries.createUser(email!!, password!!)

        call.respond(email, typeInfo<String>())
    }

    get("/delete-user") {
        val parameters = call.request.queryParameters
        val email = parameters["email"]
        val user = UserQueries.getUserByEmail(email!!)

        UserQueries.deleteUser(user?.get("id")!! as String)

        call.respond(user["id"], typeInfo<String>())
    }

    get("/all-users") {
        val users = transaction {
            Users.selectAll().map { row ->
                UserResponse(
                    id = row[Users.id],
                    email = row[Users.email],
                    tier = row[Users.tier].name
                )
            }
        }
        call.respond(users.toString(), typeInfo<List<UserResponse>>())
    }

}