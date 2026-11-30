package com.qshop.ecommerce.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
public class RazorpayClient {

    private static final Logger log = LoggerFactory.getLogger(RazorpayClient.class);

    private final RestClient restClient;
    private final String keyId;
    private final String keySecret;
    private final String currency;

    public RazorpayClient(
            @Value("${app.razorpay.key-id:}") String keyId,
            @Value("${app.razorpay.key-secret:}") String keySecret,
            @Value("${app.razorpay.currency:INR}") String currency,
            @Value("${app.razorpay.base-url:https://api.razorpay.com}") String baseUrl) {
        this.keyId = keyId == null ? "" : keyId.trim();
        this.keySecret = keySecret == null ? "" : keySecret.trim();
        this.currency = currency == null || currency.isBlank() ? "INR" : currency;
        String root = baseUrl == null || baseUrl.isBlank() ? "https://api.razorpay.com" : baseUrl.trim();
        this.restClient = RestClient.builder()
                .baseUrl(root)
                .build();
    }

    public boolean enabled() {
        return !keyId.isBlank() && !keySecret.isBlank();
    }

    public String keyId() {
        return keyId;
    }

    public String keySecret() {
        return keySecret;
    }

    public String currency() {
        return currency;
    }

    public String createOrder(int amountPaise, String receipt) {
        try {
            Map<String, Object> body = restClient.post()
                    .uri("/v1/orders")
                    .headers(headers -> headers.setBasicAuth(keyId, keySecret))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "amount", amountPaise,
                            "currency", currency,
                            "receipt", receipt
                    ))
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
            if (body == null || body.get("id") == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Razorpay did not return an order id");
            }
            return body.get("id").toString();
        } catch (RestClientResponseException ex) {
            log.warn("Razorpay order create failed: {}", ex.getResponseBodyAsString());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Razorpay rejected the order");
        }
    }
}
