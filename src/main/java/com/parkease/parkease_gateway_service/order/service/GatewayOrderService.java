package com.parkease.parkease_gateway_service.order.service;

import com.parkease.parkease_gateway_service.order.dto.CreateGatewayOrderRequest;
import com.parkease.parkease_gateway_service.order.dto.GatewayOrderResponse;

public interface GatewayOrderService {

    GatewayOrderResponse createOrder(
            CreateGatewayOrderRequest request,
            String idempotencyKey
    );
}