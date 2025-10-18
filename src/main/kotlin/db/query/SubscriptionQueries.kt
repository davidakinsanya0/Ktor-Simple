package com.example.db.query

import com.example.db.Plan
import com.example.db.SubscriptionStatus
import com.example.db.Tier
import com.example.db.table.Subscriptions
import com.example.db.table.Users
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object SubscriptionQueries {

    fun updateSubscription(
        subscriptionId: String,
        newPlan: Plan,
        newStatus: SubscriptionStatus
    ) {
        transaction {
            Subscriptions.update({ Subscriptions.id eq subscriptionId }) {
                it[plan] = newPlan
                it[status] = newStatus
                it[updatedAt] = System.currentTimeMillis()
            }
        }
    }

    fun updateUserTier(userId: String, newTier: Tier) {
        transaction {
            Users.update({ Users.id eq userId }) {
                it[tier] = newTier  // If using enumerationByName
                it[updatedAt] = System.currentTimeMillis()
            }
        }
    }

    fun upgradeUserToPro(userId: String, subscriptionId: String) {
        transaction {
            // Update user tier
            Users.update({ Users.id eq userId }) {
                it[tier] = Tier.PRO
                it[updatedAt] = System.currentTimeMillis()
            }

            // Update subscription plan/status
            Subscriptions.update({ Subscriptions.id eq subscriptionId }) {
                it[plan] = Plan.PRO_MONTHLY
                it[status] = SubscriptionStatus.ACTIVE
                it[updatedAt] = System.currentTimeMillis()
            }
        }
    }
}