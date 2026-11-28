package com.razorpay.payment_gateway.merchant.cache;

import com.razorpay.payment_gateway.merchant.entity.ApiKey;

import java.util.Optional;

public interface ApiKeyCache {

    Optional<ApiKeyCacheEntry> get(String keyId);

    void put(String keyId, ApiKeyCacheEntry entry);

    void evict(String keyId);
}
