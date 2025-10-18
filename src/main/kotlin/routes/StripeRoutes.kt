package com.example.routes

import com.example.db.table.Users
import com.example.stripe.StripeSession.createCheckoutSession
import com.example.stripe.StripeSession.createStripeCustomer
import com.example.stripe.StripeSession.syncUserSubscription
import com.stripe.model.Subscription
import com.stripe.net.Webhook
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.collections.mapOf

@Serializable
data class CreateCustomerRequest(val email: String,
                                 val name: String? = null)

@Serializable
data class CheckoutRequest(val customerId: String,
                           val priceId: String)

fun Route.stripeRoutes() {
    post("/stripe/customer") {
        val req = call.receive<CreateCustomerRequest>()
        val customer = createStripeCustomer(req.email, req.name)
        call.respond(mapOf("customerId" to customer.id))
    }

    post("/stripe/checkout") {
        val req = call.receive<CheckoutRequest>()
        val session = createCheckoutSession(
            customerId = req.customerId,
            priceId = req.priceId,
            successUrl = "https://your-saas.com/success",
            cancelUrl = "https://your-saas.com/cancel"
        )
        call.respond(mapOf("checkoutUrl" to session.url))
    }

    post("/stripe/webhook") {
        val payload = call.receiveText()
        val sigHeader = call.request.headers["Stripe-Signature"]
        val endpointSecret = System.getenv("STRIPE_WEBHOOK_SECRET")!!

        try {
            val event = Webhook.constructEvent(payload, sigHeader, endpointSecret)
            when (event.type) {
                "checkout.session.completed",
                "invoice.payment_succeeded",
                "customer.subscription.deleted" -> {

                    val subscription = event.dataObjectDeserializer.getObject().get() as Subscription
                    val customerId = subscription.customer

                    // 1️⃣ Look up the user in your DB by Stripe customer ID
                    val userEmail = transaction {
                        Users.select { Users.stripeCustomerId eq customerId }
                            .singleOrNull()?.get(Users.email)
                    }

                    if (userEmail != null) {
                        // 2️⃣ Sync subscription status
                        syncUserSubscription(userEmail)
                    }
                } else ->  {}
            }
            // call.respondText("ok")

        } catch (e: Exception) {
            // call.respondText("Webhook error: ${e.message}", status = io.ktor.http.HttpStatusCode.BadRequest)
        }
    }
}
