package com.example.db.table

import com.example.db.Plan
import com.example.db.SubscriptionStatus
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object Subscriptions : Table("Subscriptions") {
    val id = char("id", 36).uniqueIndex()
    val userId = char("userId", 36).references(Users.id, onDelete = ReferenceOption.CASCADE)
    val stripeSubscriptionId = varchar("stripeSubscriptionId", 255)
    val plan = enumerationByName("plan", 50, Plan::class)
    val status = enumerationByName("status", 50, SubscriptionStatus::class)
    val currentPeriodStart = long("currentPeriodStart")
    val currentPeriodEnd = long("currentPeriodEnd")
    val createdAt = long("createdAt")
    val updatedAt = long("updatedAt")

    override val primaryKey = PrimaryKey(id)
}