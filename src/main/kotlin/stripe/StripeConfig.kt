package com.example.stripe

import com.stripe.Stripe

object StripeConfig {
    fun init() {
        // ⚠️ Load this from ENV, never hardcode
        Stripe.apiKey = System.getenv("STRIPE_SECRET_KEY")
            ?: error("STRIPE_SECRET_KEY not set")
    }
}