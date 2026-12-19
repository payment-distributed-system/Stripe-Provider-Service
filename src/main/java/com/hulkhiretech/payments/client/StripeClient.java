package com.hulkhiretech.payments.client;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripeClient {

    private final HttpServiceEngine httpServiceEngine;

    public String makeHttpCall(CheckoutSessionRequest request) {
        log.info("Sending checkout session request through the Stripe client");
        return httpServiceEngine.makeHttpCall(request);
    }
}
