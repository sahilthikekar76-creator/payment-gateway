package com.parkease.parkease_gateway_service.transaction.controller;

import com.parkease.parkease_gateway_service.transaction.dto.CreateGatewayTransactionRequest;
import com.parkease.parkease_gateway_service.transaction.dto.GatewayTransactionResponse;
import com.parkease.parkease_gateway_service.transaction.service.GatewayTransactionService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/{gatewayOrderId}/transactions")
@RequiredArgsConstructor
public class GatewayTransactionController {

    private final GatewayTransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GatewayTransactionResponse createTransaction(
            @PathVariable String gatewayOrderId,
            @Valid @RequestBody CreateGatewayTransactionRequest request
    ) {
        return transactionService.createTransaction(
                gatewayOrderId,
                request
        );
    }
}