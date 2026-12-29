package com.parkease.parkease_gateway_service.merchant.service.impl;


import com.parkease.parkease_gateway_service.merchant.dto.MerchantRegistrationRequest;
import com.parkease.parkease_gateway_service.merchant.dto.MerchantResponse;
import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import com.parkease.parkease_gateway_service.merchant.enums.MerchantStatus;
import com.parkease.parkease_gateway_service.merchant.repository.MerchantRepository;
import com.parkease.parkease_gateway_service.merchant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;

    @Override
    @Transactional
    public MerchantResponse registerMerchant(
            MerchantRegistrationRequest request) {

        if (merchantRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "Merchant email already registered");
        }

        String merchantCode;

        do {
            merchantCode = "MER_" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();
        } while (merchantRepository.existsByMerchantCode(merchantCode));

        Merchant merchant = Merchant.builder()
                .businessName(request.getBusinessName())
                .email(request.getEmail())
                .merchantCode(merchantCode)
                .status(MerchantStatus.ACTIVE)
                .build();


        Merchant savedMerchant = merchantRepository.save(merchant);

        return MerchantResponse.builder()
                .id(savedMerchant.getId())
                .businessName(savedMerchant.getBusinessName())
                .merchantCode(savedMerchant.getMerchantCode())
                .email(savedMerchant.getEmail())
                .status(savedMerchant.getStatus())
                .createdAt(savedMerchant.getCreatedAt())
                .build();
    }
}