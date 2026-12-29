package com.parkease.parkease_gateway_service.provider.factory;

import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.provider.strategy.PaymentProviderStrategy;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentProviderFactory {

    private final Map<PaymentProvider, PaymentProviderStrategy> providers =
            new EnumMap<>(PaymentProvider.class);

    public PaymentProviderFactory(
            List<PaymentProviderStrategy> providerStrategies
    ) {
        for (PaymentProviderStrategy strategy : providerStrategies) {
            providers.put(strategy.getProvider(), strategy);
        }
    }

    public PaymentProviderStrategy getProvider(PaymentProvider provider) {

        PaymentProviderStrategy strategy = providers.get(provider);

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Payment provider not supported: " + provider
            );
        }

        return strategy;
    }
}