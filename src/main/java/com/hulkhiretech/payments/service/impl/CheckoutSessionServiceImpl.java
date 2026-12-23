package com.hulkhiretech.payments.service.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.client.StripeClient;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;
import com.hulkhiretech.payments.service.CheckoutSessionService;
import com.hulkhiretech.payments.service.impl.helper.CheckoutSessionHelper;
import com.hulkhiretech.payments.stripe.StripeCheckoutSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckoutSessionServiceImpl implements CheckoutSessionService {

    private final StripeClient stripeClient;
    private final CheckoutSessionHelper checkoutSessionHelper;

    @Override
    public CheckoutSessionRes createCheckoutSession(CheckoutSessionRequest request) {

        log.info("Creating checkout session for request: {}", request);
        
        HttpRequest httpRequest = checkoutSessionHelper.prepareRequest(request);
        log.info("Sending request to Stripe: {}", httpRequest);
        
        ResponseEntity<String> stripeResponse = stripeClient.makeHttpCall(httpRequest);
        log.info("Received response from Stripe: {}", stripeResponse);
        
        StripeCheckoutSession checkoutSessionResponse = checkoutSessionHelper.processResponse(stripeResponse);
        log.info("Processed Stripe response into checkout session: {}", checkoutSessionResponse);

        CheckoutSessionRes checkoutSessionRes = new CheckoutSessionRes();
        checkoutSessionRes.setProviderReference(checkoutSessionResponse.getId());
        checkoutSessionRes.setHostedPageUrl(checkoutSessionResponse.getUrl());
        log.info("Returning checkout session response: {}", checkoutSessionRes);

        return checkoutSessionRes;
    }
}
