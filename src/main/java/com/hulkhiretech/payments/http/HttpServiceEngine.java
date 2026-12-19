package com.hulkhiretech.payments.http;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class HttpServiceEngine {
    private final RestClient restClient;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        log.info("Received HTTP request in HttpServiceEngine: {} {}", request.getMethod(), request.getUrl());

        ResponseEntity<String> httpResponse = restClient.method(request.getMethod())
            .uri(request.getUrl())
            .headers(headers -> {
                headers.addAll(request.getHeaders());
            })
            .body(request.getBody())
            .retrieve()
            .toEntity(String.class);
    
       log.info("HttpServiceEngine: HTTP call completed with httpResponse: {}", httpResponse);
        return httpResponse;
    }
}
