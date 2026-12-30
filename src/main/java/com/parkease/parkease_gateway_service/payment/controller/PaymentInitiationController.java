package com.parkease.parkease_gateway_service.payment.controller;

import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationRequest;
import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationResponse;
import com.parkease.parkease_gateway_service.payment.service.PaymentInitiationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentInitiationController {

    private final PaymentInitiationService paymentInitiationService;

    @PostMapping("/initiate")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentInitiationResponse initiatePayment(
            @Valid @RequestBody PaymentInitiationRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        return paymentInitiationService.initiatePayment(
                request,
                idempotencyKey
        );
    }
}
