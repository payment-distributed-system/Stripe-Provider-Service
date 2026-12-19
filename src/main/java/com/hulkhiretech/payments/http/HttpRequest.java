package com.hulkhiretech.payments.http;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.util.MultiValueMap;

import lombok.Data;

@Data
public class HttpRequest {

    private String url;
    private HttpMethod method;
    private HttpHeaders headers;
    private MultiValueMap<String, String> body;
}
