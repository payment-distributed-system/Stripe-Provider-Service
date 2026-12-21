package com.hulkhiretech.payments.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.service.StripeWebhookService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
public class StripeWebhookController {

    private final StripeWebhookService stripeWebhookService;

    @PostMapping("/v1/stripe/webhook")
    public String processWebhook(@RequestBody String requestBody,
                                 @RequestHeader("Stripe-Signature") String sigHeader) {
        log.info("Received Stripe webhook request: {}", requestBody);
        String response = stripeWebhookService.processEvent(requestBody, sigHeader);
        log.info("Returning Stripe webhook response: {}", response);
        return response;
    }
}
