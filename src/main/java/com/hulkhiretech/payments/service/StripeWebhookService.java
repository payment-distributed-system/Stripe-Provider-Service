package com.hulkhiretech.payments.service;

public interface StripeWebhookService {

    String processEvent(String requestBody, String sigHeader);
}
