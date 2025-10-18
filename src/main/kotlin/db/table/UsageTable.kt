package com.example.db.table

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object ApiUsage : Table("ApiUsage") {
    val id = char("id", 36).uniqueIndex()
    val userId = char("userId", 36).references(Users.id, onDelete = ReferenceOption.CASCADE)
    val endpoint = varchar("endpoint", 255)
    val requests = integer("requests").default(0)
    val periodStart = long("periodStart")
    val periodEnd = long("periodEnd")
    val createdAt = long("createdAt")
    val updatedAt = long("updatedAt")

    override val primaryKey = PrimaryKey(id)
}