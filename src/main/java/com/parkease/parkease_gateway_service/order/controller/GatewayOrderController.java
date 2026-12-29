package com.parkease.parkease_gateway_service.order.controller;


import com.parkease.parkease_gateway_service.order.dto.CreateGatewayOrderRequest;
import com.parkease.parkease_gateway_service.order.dto.GatewayOrderResponse;
import com.parkease.parkease_gateway_service.order.service.GatewayOrderService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class GatewayOrderController {

    private final GatewayOrderService gatewayOrderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GatewayOrderResponse createOrder(
            @Valid @RequestBody CreateGatewayOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        return gatewayOrderService.createOrder(
                request,
                idempotencyKey
        );
    }
}

