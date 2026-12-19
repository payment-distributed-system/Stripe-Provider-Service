package com.hulkhiretech.payments.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import com.hulkhiretech.payments.client.StripeClient;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;
import com.hulkhiretech.payments.pojo.StripeCheckoutSession;
import com.hulkhiretech.payments.service.CheckoutSessionService;
import com.hulkhiretech.payments.service.impl.helper.CheckoutSessionHelper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutSessionServiceImpl implements CheckoutSessionService {

    private final StripeClient stripeClient;
    private final CheckoutSessionHelper checkoutSessionHelper;

    @Override
    public CheckoutSessionRes createCheckoutSession(CheckoutSessionRequest request) {
        HttpRequest httpRequest = checkoutSessionHelper.prepareRequest(request);
        ResponseEntity<String> stripeResponse = stripeClient.makeHttpCall(httpRequest);
        StripeCheckoutSession checkoutSessionResponse = checkoutSessionHelper.prepareResponse(stripeResponse);

        CheckoutSessionRes checkoutSessionRes = new CheckoutSessionRes();
        checkoutSessionRes.setProviderReference(checkoutSessionResponse.getId());
        checkoutSessionRes.setHostedUrl(checkoutSessionResponse.getUrl());
        return checkoutSessionRes;
    }
}
