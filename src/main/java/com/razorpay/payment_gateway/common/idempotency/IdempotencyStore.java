package com.razorpay.payment_gateway.common.idempotency;

import jdk.dynalink.Operation;

import java.time.Duration;
import java.util.Optional;

public interface IdempotencyStore {

    static final String IN_PROGRESS = "";

    boolean setIfAbsent(String key, Duration ttl);

    void store (String key, String value, Duration ttl);

    Optional<String> get(String key);

    void delete(String key);
}
