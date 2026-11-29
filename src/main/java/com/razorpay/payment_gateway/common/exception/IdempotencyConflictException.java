package com.razorpay.payment_gateway.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class IdempotencyConflictException extends RuntimeException   {


    public IdempotencyConflictException(String message) {
        super(message);

    }
}
