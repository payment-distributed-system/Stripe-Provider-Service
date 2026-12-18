package com.hulkhiretech.payments.service.impl;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.service.CheckoutSessionService;

@Service
public class CheckoutSessionServiceImpl implements CheckoutSessionService {

    @Override
    public CheckoutSessionRequest createCheckoutSession(CheckoutSessionRequest request) {
        return request;
    }
}
