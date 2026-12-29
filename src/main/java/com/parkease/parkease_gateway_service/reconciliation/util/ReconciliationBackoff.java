package com.parkease.parkease_gateway_service.reconciliation.util;

import java.time.Duration;

public class ReconciliationBackoff {
    private static final Duration[]RETRY_DELAYS={
            Duration.ofMinutes(5),
            Duration.ofMinutes(15),
            Duration.ofMinutes(30),
            Duration.ofMinutes(60)
    };

    public static Duration getDelay(int failedAttempts){
        if(failedAttempts<=0){
            return  RETRY_DELAYS[0];
        }
        if(failedAttempts>RETRY_DELAYS.length){
            return null;
        }
        return RETRY_DELAYS[failedAttempts-1];
    }
}
