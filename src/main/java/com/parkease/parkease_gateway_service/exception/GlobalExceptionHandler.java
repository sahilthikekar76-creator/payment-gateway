
package com.parkease.parkease_gateway_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    // 1. Invalid checkout exception
    @ExceptionHandler(InvalidCheckoutException.class)
    public Object handleInvalidCheckout(
            InvalidCheckoutException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.BAD_REQUEST,
                request,
                "Invalid Checkout"
        );
    }

    // 2. Expired checkout exception
    @ExceptionHandler(CheckoutSessionExpiredException.class)
    public Object handleExpiredCheckout(
            CheckoutSessionExpiredException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.GONE,
                request,
                "Checkout Expired"
        );
    }

    // 3. Completed checkout exception
    @ExceptionHandler(CheckoutSessionCompletedException.class)
    public Object handleCompletedCheckout(
            CheckoutSessionCompletedException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.CONFLICT,
                request,
                "Checkout Already Completed"
        );
    }
    @ExceptionHandler(InvalidWebhookSignatureException.class)
    public Object handleInvalidWebhookSignature(
            InvalidWebhookSignatureException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.UNAUTHORIZED,
                request,
                "Invalid Webhook Signature"
        );
    }

    @ExceptionHandler(InvalidWebhookPayloadException.class)
    public Object handleInvalidWebhookPayload(
            InvalidWebhookPayloadException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.BAD_REQUEST,
                request,
                "Invalid Webhook Payload"
        );
    }

    @ExceptionHandler(WebhookPaymentNotFoundException.class)
    public Object handleWebhookPaymentNotFound(
            WebhookPaymentNotFoundException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.NOT_FOUND,
                request,
                "Webhook Payment Not Found"
        );
    }
    @ExceptionHandler(InvalidWebhookDataException.class)
    public Object handleInvalidWebhookData(
            InvalidWebhookDataException exception,
            HttpServletRequest request
    ) {
        return handleException(
                exception,
                HttpStatus.BAD_REQUEST,
                request,
                "Invalid Webhook Data"
        );
    }

    // Common exception handling method
    private Object handleException(
            Exception exception,
            HttpStatus status,
            HttpServletRequest request,
            String title
    ) {

        String path = request.getRequestURI();

        // REST API request: Return JSON
        if (path.startsWith("/api/")) {

            ApiErrorResponse response = ApiErrorResponse.builder()
                    .timestamp(LocalDateTime.now())
                    .status(status.value())
                    .error(status.getReasonPhrase())
                    .message(exception.getMessage())
                    .path(path)
                    .build();

            return ResponseEntity
                    .status(status)
                    .body(response);
        }

        // Browser request: Return Thymeleaf HTML
        ModelAndView modelAndView = new ModelAndView("checkout-error");

        modelAndView.addObject("errorTitle", title);
        modelAndView.addObject("errorMessage", exception.getMessage());

        modelAndView.setStatus(status);

        return modelAndView;
    }
}
