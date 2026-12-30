package com.parkease.parkease_gateway_service.merchant.webhook.service;
import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookDispatcher;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MerchantWebhookScheduler {

    private final MerchantWebhookDispatcher dispatcher;

    @Scheduled(fixedDelayString = "${webhook.dispatcher.fixed-delay:5000}")
    public void processPendingWebhooks() {
        dispatcher.dispatchPendingEvents();
    }
}