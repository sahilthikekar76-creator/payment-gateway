package com.parkease.parkease_gateway_service.exception;

public class InvalidWebhookDataException extends RuntimeException {
    public InvalidWebhookDataException(String message) {
        super(message);
    }
}
