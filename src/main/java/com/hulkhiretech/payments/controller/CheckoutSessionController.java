package com.hulkhiretech.payments.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRes;
import com.hulkhiretech.payments.service.CheckoutSessionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
public class CheckoutSessionController {

    private final CheckoutSessionService checkoutSessionService;

    @PostMapping(path = "v1/checkout/sessions")
    public CheckoutSessionRes createCheckoutSession(@RequestBody CheckoutSessionRequest request) {
        log.info("Received checkout session request");

        CheckoutSessionRes response=checkoutSessionService.createCheckoutSession(request);
        log.info("Returning checkout session response: {}", response);
        
        return response;
    }
}
