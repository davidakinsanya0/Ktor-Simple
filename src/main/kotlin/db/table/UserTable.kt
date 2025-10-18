package com.example.db.table

import com.example.db.Tier
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.Table

object Users : Table("Users") {
    val id = char("id", 36).uniqueIndex()// UUID stored as CHAR(36)
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val stripeCustomerId = varchar("stripeCustomerId", 255).nullable()
    val tier: Column<Tier> = enumerationByName("tier", 50, Tier::class)
    val createdAt = long("createdAt")
    val updatedAt = long("updatedAt")

    override val primaryKey = PrimaryKey(id)
}