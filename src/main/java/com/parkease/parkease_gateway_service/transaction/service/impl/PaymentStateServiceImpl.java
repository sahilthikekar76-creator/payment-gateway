package com.parkease.parkease_gateway_service.transaction.service.impl;

import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookOutboxService;
import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.order.repository.GatewayOrderRepository;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import com.parkease.parkease_gateway_service.transaction.service.PaymentStateService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentStateServiceImpl implements PaymentStateService {

    private final GatewayTransactionRepository transactionRepository;
    private final GatewayOrderRepository orderRepository;
    private final MerchantWebhookOutboxService merchantWebhookOutboxService;

    @Override
    public boolean isTransitionAllowed(
            TransactionStatus currentStatus,
            TransactionStatus nextStatus
    ) {

        if (currentStatus == null || nextStatus == null) {
            return false;
        }

        if (currentStatus == nextStatus) {
            return true;
        }

        return switch (currentStatus) {
            case CREATED ->
                    nextStatus == TransactionStatus.PENDING
                            || nextStatus == TransactionStatus.FAILED;

            case PENDING ->
                    nextStatus == TransactionStatus.AUTHORIZED
                            || nextStatus == TransactionStatus.CAPTURED
                            || nextStatus == TransactionStatus.FAILED
                            || nextStatus == TransactionStatus.CANCELLED;

            case AUTHORIZED ->
                    nextStatus == TransactionStatus.CAPTURED
                            || nextStatus == TransactionStatus.FAILED
                            || nextStatus == TransactionStatus.CANCELLED;

            case CAPTURED, FAILED, CANCELLED -> false;
        };
    }

    @Override
    @Transactional
    public void applyPaymentResult(
            String gatewayPaymentId,
            TransactionStatus nextStatus
    ) {

        GatewayTransaction transaction = transactionRepository
                .findByGatewayPaymentIdForUpdate(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment transaction not found")
                );

        TransactionStatus currentStatus = transaction.getStatus();

        if (currentStatus == nextStatus) {
            return;
        }

        if (!isTransitionAllowed(currentStatus, nextStatus)) {
            throw new IllegalStateException(
                    "Invalid payment transition: "
                            + currentStatus + " -> " + nextStatus
            );
        }

        transaction.setStatus(nextStatus);

        GatewayOrder order = null;

        if (nextStatus == TransactionStatus.CAPTURED) {

            order = orderRepository
                    .findByGatewayOrderIdForUpdate(
                            transaction.getGatewayOrder().getGatewayOrderId()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException("Gateway order not found")
                    );

            if (order.getStatus() != OrderStatus.PENDING
                    && order.getStatus() != OrderStatus.CREATED) {

                throw new IllegalStateException(
                        "Order cannot be marked as PAID from status: "
                                + order.getStatus()
                );
            }

            order.setStatus(OrderStatus.PAID);

            orderRepository.save(order);
        }

        transactionRepository.save(transaction);

        if (nextStatus == TransactionStatus.CAPTURED
                || nextStatus == TransactionStatus.FAILED
                || nextStatus == TransactionStatus.CANCELLED) {

            if (order == null) {
                order = transaction.getGatewayOrder();
            }

            merchantWebhookOutboxService.createPaymentEvent(
                    order,
                    transaction
            );
        }
    }
}