package com.hulkhiretech.payments.service.impl.helper;

import java.util.AbstractMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;
import com.hulkhiretech.payments.stripe.StripeCheckoutSession;
import com.hulkhiretech.payments.stripe.StripeErrorResponse;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckoutSessionHelper {

    @Value("${stripe.url}")
    private String stripeUrl;

    private final JsonUtil jsonUtil;

    public HttpRequest prepareRequest(CheckoutSessionRequest checkoutRequest) {
        log.info("CheckoutSessionHelper: Preparing HTTP request for checkout session creation with request: {}", checkoutRequest);
        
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
        log.info("CheckoutSessionHelper: HTTP request prepared: {}", httpRequest);
        return httpRequest;
    }

    public StripeCheckoutSession processResponse(ResponseEntity<String> httpResponse) {
       log.info("CheckoutSessionHelper: Preparing HTTP response for checkout session creation httpResponse: {}",
                                httpResponse);

                // if its 2xx success
                if (httpResponse.getStatusCode().is2xxSuccessful()) {
                        log.info("CheckoutSessionHelper: Checkout session created successfully");
                        log.info("CheckoutSessionHelper: Response - {}", httpResponse.getBody());

                        StripeCheckoutSession stripeCheckoutSession = jsonUtil.convertJsonToObject(httpResponse.getBody(), StripeCheckoutSession.class);

                        if (stripeCheckoutSession != null
                                        && stripeCheckoutSession.getId() != null
                                        && !stripeCheckoutSession.getId().isEmpty()
                                        && stripeCheckoutSession.getUrl() != null
                                        && !stripeCheckoutSession.getUrl().isEmpty()) {
                                log.info("CheckoutSessionHelper: Valid StripeCheckoutSession object created with id: {}, url: {}",
                                                stripeCheckoutSession.getId(), stripeCheckoutSession.getUrl());
                                return stripeCheckoutSession;
                        } else {
                                log.error("CheckoutSessionHelper: Invalid StripeCheckoutSession object created with id: {}, url: {}",
                                                stripeCheckoutSession.getId(),stripeCheckoutSession.getUrl());
                                throw new StripeProviderException(
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                                HttpStatus.BAD_GATEWAY);
                        }
                       }
                       // if its 4xx or 5xx error
                       if (httpResponse.getStatusCode().is4xxClientError() || httpResponse.getStatusCode().is5xxServerError()) {
                        log.info("Stripe response for the 4xx or 5xx error: {}", httpResponse.getBody());

                        StripeErrorResponse stripeErrorResponse = jsonUtil.convertJsonToObject(httpResponse.getBody(), StripeErrorResponse.class);

                        log.error("CheckoutSessionHelper: Stripe checkout session request failed with status: {}, response body: {}", httpResponse.getStatusCode(), httpResponse.getBody());

                        throw new StripeProviderException(
                                                ErrorCodeEnum.STRIPE_ERROR.getErrorCode(),
                                                prepareErrorMessage(stripeErrorResponse),
                                                (HttpStatus) httpResponse.getStatusCode());
                       }

                       log.error("Stripe checkout session request failed with status: {}, response body: {}", httpResponse.getStatusCode(), httpResponse.getBody());
                        throw new StripeProviderException(
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                                HttpStatus.BAD_GATEWAY);

        }

        public String prepareErrorMessage(StripeErrorResponse response) {
                if (response == null || response.getError() == null) {
                        return "";
                }

                var error = response.getError();

                return Stream.of(
                        new AbstractMap.SimpleEntry<>("type", error.getType()),
                        new AbstractMap.SimpleEntry<>("message", error.getMessage()),
                        new AbstractMap.SimpleEntry<>("param", error.getParam()),
                        new AbstractMap.SimpleEntry<>("code", error.getCode()))
                        .filter(entry -> entry.getValue() != null)
                        .map(entry -> entry.getKey() + ":" + entry.getValue())
                        .collect(Collectors.joining("|"));
        }
}
