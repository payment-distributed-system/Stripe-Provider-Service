package com.hulkhiretech.payments.service.impl;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.client.StripeClient;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.service.CheckoutSessionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutSessionServiceImpl implements CheckoutSessionService {

    private final StripeClient stripeClient;

    @Override
    public String createCheckoutSession(CheckoutSessionRequest request) {
        return stripeClient.makeHttpCall(request);
    }
}
