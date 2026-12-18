package com.hulkhiretech.payments.pojo;

import java.util.List;

import lombok.Data;

@Data
public class CheckoutSessionRequest {

    private String cancelUrl;
    private String successUrl;
    private List<LineItem> lineItems;

    @Data
    public static class LineItem {

        private int quantity;
        private String currency;
        private String productName;
        private int unitAmount;
    }
}
