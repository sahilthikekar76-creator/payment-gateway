
package com.parkease.parkease_gateway_service.transaction.service.impl;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentStateServiceImplTest {

    private final PaymentStateServiceImpl paymentStateService =
            new PaymentStateServiceImpl(null, null);

    @Test
    void pendingToCapturedShouldBeAllowed() {

        assertTrue(
                paymentStateService.isTransitionAllowed(
                        TransactionStatus.PENDING,
                        TransactionStatus.CAPTURED
                )
        );
    }

    @Test
    void capturedToFailedShouldBeRejected() {

        assertFalse(
                paymentStateService.isTransitionAllowed(
                        TransactionStatus.CAPTURED,
                        TransactionStatus.FAILED
                )
        );
    }

    @Test
    void capturedToCapturedShouldBeAllowed() {

        assertTrue(
                paymentStateService.isTransitionAllowed(
                        TransactionStatus.CAPTURED,
                        TransactionStatus.CAPTURED
                )
        );
    }
}
