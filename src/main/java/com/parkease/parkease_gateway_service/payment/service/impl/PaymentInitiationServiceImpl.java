package com.parkease.parkease_gateway_service.payment.service.impl;

import com.parkease.parkease_gateway_service.order.dto.CreateGatewayOrderRequest;
import com.parkease.parkease_gateway_service.order.dto.GatewayOrderResponse;
import com.parkease.parkease_gateway_service.order.service.GatewayOrderService;

import com.parkease.parkease_gateway_service.transaction.dto.CreateGatewayTransactionRequest;
import com.parkease.parkease_gateway_service.transaction.dto.GatewayTransactionResponse;
import com.parkease.parkease_gateway_service.transaction.service.GatewayTransactionService;

import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationRequest;
import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationResponse;
import com.parkease.parkease_gateway_service.payment.service.PaymentInitiationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentInitiationServiceImpl
        implements PaymentInitiationService {

    private final GatewayOrderService orderService;
    private final GatewayTransactionService transactionService;

    @Override
    public PaymentInitiationResponse initiatePayment(
            PaymentInitiationRequest request,
            String idempotencyKey
    ) {

        // Step 1: Create gateway order

        CreateGatewayOrderRequest orderRequest =
                new CreateGatewayOrderRequest();

        orderRequest.setMerchantOrderId(request.getMerchantOrderId());
        orderRequest.setAmount(request.getAmount());
        orderRequest.setCurrency(request.getCurrency());

        GatewayOrderResponse orderResponse =
                orderService.createOrder(orderRequest, idempotencyKey);


        // Step 2: Create transaction for that order

        CreateGatewayTransactionRequest transactionRequest =
                new CreateGatewayTransactionRequest();

        transactionRequest.setPaymentMethod(request.getPaymentMethod());

        GatewayTransactionResponse transactionResponse =
                transactionService.createTransaction(
                        orderResponse.getGatewayOrderId(),
                        transactionRequest
                );


        // Step 3: Combine both responses

        return PaymentInitiationResponse.builder()
                .gatewayOrderId(orderResponse.getGatewayOrderId())
                .gatewayPaymentId(transactionResponse.getGatewayPaymentId())
                .merchantOrderId(orderResponse.getMerchantOrderId())
                .amount(orderResponse.getAmount())
                .currency(orderResponse.getCurrency())
                .orderStatus(orderResponse.getStatus())
                .transactionStatus(transactionResponse.getStatus())
                .checkoutUrl(transactionResponse.getCheckoutUrl())
                .build();
    }
}
