package com.razorpay.payment_gateway.common.ratelimit;


public record RateLimitResult(
        boolean isAllowed,
        int remaining,
        int retryAfterSecond
) {

    public static RateLimitResult allowed(int remaining) {
        return new RateLimitResult(true, remaining, 0);
    }

    public static RateLimitResult denied(int retryAfterSecond) {
        return new RateLimitResult(false, 0, retryAfterSecond);
    }

}
