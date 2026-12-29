package com.parkease.parkease_gateway_service.merchant.repository;

import com.parkease.parkease_gateway_service.merchant.entity.MerchantApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantApiKeyRepository extends JpaRepository<MerchantApiKey,Long> {
    Optional<MerchantApiKey> findByKeyHash(String keyHash);

    boolean existsByKeyHash(String keyHash);
}

