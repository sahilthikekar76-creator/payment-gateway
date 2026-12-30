package com.parkease.parkease_gateway_service.merchant.webhook.service;

import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;

public interface MerchantWebhookOutboxService {

    void createPaymentEvent(
            GatewayOrder order,
            GatewayTransaction transaction
    );
}
