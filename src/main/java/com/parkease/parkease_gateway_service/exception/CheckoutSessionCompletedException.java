package com.parkease.parkease_gateway_service.exception;

public class CheckoutSessionCompletedException extends RuntimeException {
    public CheckoutSessionCompletedException(String message) {
        super(message);
    }
}
