package com.razorpay.payment_gateway.merchant.cache;

import com.razorpay.payment_gateway.common.enums.Environment;

import java.time.Instant;
import java.util.UUID;

public record ApiKeyCacheEntry(
        String keyId,
        String keySecretHash,
        String previousKeySecretHash,
        Instant gracePeriodExpiresAt,
        UUID merchantId,
        Environment environment,
        boolean enabled

) {

    public boolean isGracePeriodExpiresAt() {
        return gracePeriodExpiresAt  != null && Instant.now().isBefore(gracePeriodExpiresAt);
    }
}
