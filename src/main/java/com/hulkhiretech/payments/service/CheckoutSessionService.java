package com.hulkhiretech.payments.service;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;

public interface CheckoutSessionService {

    CheckoutSessionRes createCheckoutSession(CheckoutSessionRequest request);
}
