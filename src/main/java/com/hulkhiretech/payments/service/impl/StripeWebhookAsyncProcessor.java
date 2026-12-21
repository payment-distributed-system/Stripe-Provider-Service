package com.hulkhiretech.payments.service.impl;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.stripe.StripeCheckoutSession;
import com.hulkhiretech.payments.util.JsonUtil;
import com.stripe.model.Event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@RequiredArgsConstructor
@Slf4j
@Service
public class StripeWebhookAsyncProcessor {
    private final JsonUtil jsonUtil;

    @Async
    public void processEvent(Event event) {
        log.info("Asynchronously processing Stripe event. Event ID: {}, Type: {}",
                event.getId(), event.getType());

        String rawJson = event.getDataObjectDeserializer().getRawJson();
        log.info("Raw JSON data for event ID {}: {}", rawJson);
        
        StripeCheckoutSession checkoutSession = jsonUtil.fromJson(rawJson, StripeCheckoutSession.class);
        log.info("Parsed StripeCheckoutSession for event ID {}: {}", checkoutSession.getId(),
                checkoutSession.getPaymentStatus());

        if (checkoutSession != null
                && checkoutSession.getId() != null
                && Constant.PAYMENT_STATUS_PAID.equalsIgnoreCase(checkoutSession.getPaymentStatus())) {

            log.info("Payment status is PAID for session ID: {}", checkoutSession.getId());
            // TODO: calling payment processing service for success case.

            log.info("Further call payment-processing service with final success status");

        } else {
            log.error("Failed to deserialized event data to StripeCheckoutSession");
        }

    }
}
