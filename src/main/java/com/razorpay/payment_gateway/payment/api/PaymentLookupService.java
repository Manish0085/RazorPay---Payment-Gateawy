package com.razorpay.payment_gateway.payment.api;

import com.razorpay.payment_gateway.payment.entity.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentLookupService {

    List<Payment> findUnsettledCapturedPayments(UUID merchantId);
}
