package com.hulkhiretech.payments.stripe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StripeCheckoutSession {

    private String id;
    private String url;

    @JsonProperty("ui_mode")
    private String uiMode;

    @JsonProperty("payment_status")
    private String paymentStatus;
}
