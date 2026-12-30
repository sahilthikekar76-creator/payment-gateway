package com.parkease.parkease_gateway_service.merchant.webhook.service;

public interface MerchantWebhookDispatcher {

    void dispatchPendingEvents();
}
