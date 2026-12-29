package com.parkease.parkease_gateway_service.merchant.repository;

import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant,Long> {
    Optional<Merchant> findByMerchantCode(String merchantCode);

    boolean existsByMerchantCode(String merchantCode);

    Optional<Merchant> findByEmail(String email);
}
