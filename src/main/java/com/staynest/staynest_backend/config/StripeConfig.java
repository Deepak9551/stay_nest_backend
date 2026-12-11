package com.staynest.staynest_backend.config;

import com.stripe.Stripe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {


// pass the stripe api key
    public StripeConfig(@Value("${stripe.secret_key}") String stripeSecretKey) {
        Stripe.apiKey = stripeSecretKey;
    }
}
