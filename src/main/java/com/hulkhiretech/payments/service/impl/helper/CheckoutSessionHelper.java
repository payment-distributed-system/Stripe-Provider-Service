package com.hulkhiretech.payments.service.impl.helper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.pojo.StripeCheckoutSession;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutSessionHelper {

    @Value("${stripe.url}")
    private String stripeUrl;

    private final JsonUtil jsonUtil;

    public HttpRequest prepareRequest(CheckoutSessionRequest checkoutRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("mode", "payment");
        formData.add("cancel_url", checkoutRequest.getCancelUrl());
        formData.add("success_url", checkoutRequest.getSuccessUrl());

        for (int i = 0; i < checkoutRequest.getLineItems().size(); i++) {
            CheckoutSessionRequest.LineItem lineItem = checkoutRequest.getLineItems().get(i);
            String prefix = "line_items[" + i + "]";
            formData.add(prefix + "[quantity]", String.valueOf(lineItem.getQuantity()));
            formData.add(prefix + "[price_data][currency]", lineItem.getCurrency());
            formData.add(prefix + "[price_data][product_data][name]", lineItem.getProductName());
            formData.add(prefix + "[price_data][unit_amount]", String.valueOf(lineItem.getUnitAmount()));
        }

        HttpRequest httpRequest = new HttpRequest();
        httpRequest.setUrl(stripeUrl);
        httpRequest.setMethod(HttpMethod.POST);
        httpRequest.setHeaders(headers);
        httpRequest.setBody(formData);
        return httpRequest;
    }

    public StripeCheckoutSession prepareResponse(ResponseEntity<String> stripeResponse) {
        String responseBody = stripeResponse.getBody();
        if (responseBody == null || responseBody.isBlank()) {
            throw new IllegalStateException("Stripe returned an empty checkout session response");
        }

        return jsonUtil.fromJson(responseBody, StripeCheckoutSession.class);
    }
}
