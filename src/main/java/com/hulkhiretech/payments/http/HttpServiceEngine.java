package com.hulkhiretech.payments.http;

import java.util.function.Consumer;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payments.pojo.CheckoutSessionRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class HttpServiceEngine {
    private final RestClient restClient;

    public String makeHttpCall(CheckoutSessionRequest request) {
        log.info("Received request to make HTTP call in HttpServiceEngine with request: {}", request);
        HttpHeaders usecaseHeaders = new HttpHeaders();
        usecaseHeaders.setBasicAuth("sk_test_51UQQdlPw1yBtIj9pUgctDYuU0rpKaRnftgka24UJt71ZUln3jvatvqlTIGzv0amCBjWYCagcTqhAvfSiG21rzTFP00tl7ntWmz", "");
        usecaseHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        Consumer<HttpHeaders> CustomHttpHeaders=new Consumer<HttpHeaders>() {
            @Override
            public void accept(HttpHeaders restClientHeaders) {
                restClientHeaders.addAll(usecaseHeaders);
            }
        };


        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add("mode", "payment");
        formData.add("cancel_url", "https://example.com/cancel");
        formData.add("success_url", "https://example.com/success");
        formData.add("line_items[0][quantity]", "1");
        formData.add("line_items[0][price_data][currency]", "EUR");
        formData.add("line_items[0][price_data][product_data][name]", "X Product");
        formData.add("line_items[0][price_data][unit_amount]", "500");


        ResponseEntity<String> httpResponse = restClient.method(HttpMethod.POST)
            .uri("https://api.stripe.com/v1/checkout/sessions")
            .headers(CustomHttpHeaders)
            .body(formData)
            .retrieve()
            .toEntity(String.class);
    
       log.info("HttpServiceEngine: HTTP call completed with httpResponse: {}", httpResponse);

        String response = httpResponse.getBody();

        log.info("HttpServiceEngine: Response - {}", response);
        return response;

    }
}
