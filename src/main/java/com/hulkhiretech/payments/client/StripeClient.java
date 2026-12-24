package com.hulkhiretech.payments.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripeClient {

    private final HttpServiceEngine httpServiceEngine;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        log.info("Sending HTTP request through the Stripe client");
        HttpHeaders headers = request.getHeaders();
        if (headers == null) {
            headers = new HttpHeaders();
            request.setHeaders(headers);
        }
        headers.setBasicAuth(stripeApiKey, "");
        log.info("Sending request with headers: {}", headers);

        return httpServiceEngine.makeHttpCall(request);
    }
}
