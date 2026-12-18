package com.hulkhiretech.payments.service;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;

public interface CheckoutSessionService {

    CheckoutSessionRequest createCheckoutSession(CheckoutSessionRequest request);
}
