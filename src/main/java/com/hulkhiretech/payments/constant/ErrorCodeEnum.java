package com.hulkhiretech.payments.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCodeEnum {

    GENERIC_ERROR("30000", "Something went wrong"),
    HTTP_SERVICE_FAILED("30001", "Stripe HTTP service failed"),
    INVALID_CHECKOUT_SESSION_RESPONSE("30002", "Stripe returned an invalid checkout session response"),
    STRIPE_ERROR("30003", "< Dynamically stripe error message >"),
    STRIPE_WEBHOOK_SIGNATURE_FAILED("30004", "HMAC signature has failed for all the Stripe webhook events.");

    private final String errorCode;
    private final String errorMessage;
}
