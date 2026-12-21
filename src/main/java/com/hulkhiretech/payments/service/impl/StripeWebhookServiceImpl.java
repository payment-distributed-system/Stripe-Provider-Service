package com.hulkhiretech.payments.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.service.StripeWebhookService;
import com.stripe.StripeClient;
import com.stripe.model.Event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class StripeWebhookServiceImpl implements StripeWebhookService {
    private final StripeWebhookAsyncProcessor stripeWebhookAsyncProcessor;
    private final List<String> successEventTypes = List.of(
            "checkout.session.completed",
            "checkout.session.async_payment_succeeded");

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.webhook.stripe.secret}")
    private String endpointSecret;

    @Override
    public String processEvent(String request, String sigHeader) {
        log.info("StripeWebhookService: Stripe request: {}, Stripe Signaturer: {}", request, sigHeader);

        StripeClient stripeClient = new StripeClient(stripeApiKey);

        String payload = request;
        Event event = null;

        try {
            event = stripeClient.constructEvent(
                    payload, sigHeader, endpointSecret);
        } catch (Exception e) {
            log.error("StripeWebhookService: Invalid Stripe webhook signature. Error: {}", e);
            throw new StripeProviderException(
                    ErrorCodeEnum.STRIPE_WEBHOOK_SIGNATURE_FAILED.getErrorCode(),
                    ErrorCodeEnum.STRIPE_WEBHOOK_SIGNATURE_FAILED.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }
        log.info("StripeWebhookService: Successfully verified Stripe webhook signature. Event ID: {}, Type: {}", event.getId(), event.getType());

        if (!successEventTypes.contains(event.getType())) {
            log.info("Ignoring non-success Stripe webhook event. Event ID: {}, Type: {}",
                    event.getId(), event.getType());
            return "";
        }
        log.info(" considering event for further processing event: {}",event.getType());

        stripeWebhookAsyncProcessor.processEvent(event);

        return "Processed Stripe event successfully";
    }
}
