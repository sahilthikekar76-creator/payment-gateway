package com.parkease.parkease_gateway_service.exception;

public class InvalidCheckoutException extends RuntimeException {
    public InvalidCheckoutException(String message) {
        super(message);
    }
}
