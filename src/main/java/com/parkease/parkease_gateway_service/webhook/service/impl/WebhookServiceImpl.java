
package com.parkease.parkease_gateway_service.webhook.service.impl;

import com.parkease.parkease_gateway_service.webhook.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebhookServiceImpl implements WebhookService {

    private final WebhookTransactionProcessor transactionProcessor;

    @Override
    public void processWebhook(
            String provider,
            String payload,
            String signature
    ) {
        try {
            transactionProcessor.processWebhookTransaction(
                    provider,
                    payload,
                    signature
            );
        } catch (DataIntegrityViolationException exception) {
            // A concurrent request may have inserted the same event.
            // Check whether that event now exists.
            boolean duplicate = transactionProcessor.eventExists(
                    provider,
                    payload,
                    signature
            );

            if (!duplicate) {
                throw exception;
            }
        }
    }
}

