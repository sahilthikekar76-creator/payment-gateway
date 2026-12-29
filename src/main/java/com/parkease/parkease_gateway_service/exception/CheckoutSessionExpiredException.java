package com.parkease.parkease_gateway_service.exception;

public class CheckoutSessionExpiredException extends RuntimeException {
    public CheckoutSessionExpiredException(String message) {
        super(message);
    }
}
