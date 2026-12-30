package com.parkease.parkease_gateway_service.merchant.webhook.repository;

import com.parkease.parkease_gateway_service.merchant.webhook.entity.MerchantWebhookConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantWebhookConfigRepository
        extends JpaRepository<MerchantWebhookConfig, Long> {

    Optional<MerchantWebhookConfig> findByMerchant_IdAndEnabledTrue(Long merchantId);
}