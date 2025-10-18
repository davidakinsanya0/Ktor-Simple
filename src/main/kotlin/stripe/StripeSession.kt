package com.example.stripe

import com.example.db.Tier
import com.example.db.table.Users
import com.stripe.model.Customer
import com.stripe.model.Subscription
import com.stripe.param.CustomerCreateParams
import com.stripe.model.checkout.Session
import com.stripe.param.SubscriptionListParams
import com.stripe.param.checkout.SessionCreateParams
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

object StripeSession {

    fun createStripeCustomer(email: String,
                                     name: String? = null)
    : Customer {

        val params = CustomerCreateParams.builder()
            .setEmail(email)
            .apply { name?.let { setName(it) } }
            .build()

        val customer = Customer.create(params)

        transaction {
            Users.update({ Users.email eq email }) {
                it[stripeCustomerId] = customer.id
                it[updatedAt] = System.currentTimeMillis()
            }
        }

        return customer
    }

    fun createCheckoutSession(customerId: String,
                                      priceId: String,
                                      successUrl: String,
                                      cancelUrl: String): Session {

        val params = SessionCreateParams.builder()
            .setCustomer(customerId)
            .addLineItem(
                SessionCreateParams.LineItem.builder()
                    .setQuantity(1L)
                    .setPrice(priceId) // price from Stripe dashboard
                    .build()
            )
            .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
            .setSuccessUrl(successUrl)
            .setCancelUrl(cancelUrl)
            .build()

        return Session.create(params)
    }

    fun syncUserSubscription(email: String) {

        // Get stripeCustomerId from DB
        val stripeCustomerId = transaction {
            Users
                .slice(Users.stripeCustomerId)
                .select { Users.email eq email }
                .singleOrNull()
                ?.get(Users.stripeCustomerId)
        }

        if (stripeCustomerId == null) {
            return
        }

        // Fetch subscriptions from Stripe
        val params = SubscriptionListParams.builder()
            .setCustomer(stripeCustomerId)
            .setLimit(1)
            .build()

        val subscriptions = Subscription.list(params)

        // Check if subscription is active
        val activeSub = subscriptions.data.firstOrNull { it.status == "active" }

        val newTier = if (activeSub != null) {
            // Map price ID → your SaaS tier
            when (activeSub.items.data.first().price.id) {
                "price_pro_123" -> Tier.PRO
                "price_enterprise_456" -> Tier.ENTERPRISE
                else -> Tier.FREE
            }
        } else {
            Tier.FREE
        }

        // Update DB
        transaction {
            Users.update({ Users.email eq email }) {
                it[tier] = newTier
                it[updatedAt] = System.currentTimeMillis()
            }
        }
    }
}