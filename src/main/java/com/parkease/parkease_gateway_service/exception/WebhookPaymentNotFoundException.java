package com.parkease.parkease_gateway_service.exception;

public class WebhookPaymentNotFoundException extends RuntimeException {
    public WebhookPaymentNotFoundException(String message) {
        super(message);
    }
}
