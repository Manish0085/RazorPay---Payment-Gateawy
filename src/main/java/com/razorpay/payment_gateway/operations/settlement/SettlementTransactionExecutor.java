package com.razorpay.payment_gateway.operations.settlement;

import com.razorpay.payment_gateway.common.entity.Money;
import com.razorpay.payment_gateway.common.enums.SettlementStatus;
import com.razorpay.payment_gateway.operations.entity.Settlement;
import com.razorpay.payment_gateway.operations.repository.SettlementRepository;
import com.razorpay.payment_gateway.payment.api.PaymentLookupService;
import com.razorpay.payment_gateway.payment.entity.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class SettlementTransactionExecutor {

    private final static double FEE_RATE = 0.02;
    private final static double GST_RATE = 0.18;

    private final PaymentLookupService paymentLookupService;
    private final SettlementRepository settlementRepository;

    @Transactional
    public void processForMerchant(UUID merchantId, Instant settlementDate) {
        List<Payment> unsettledPayments = paymentLookupService.findUnsettledCapturedPayments(merchantId);
        if (unsettledPayments.isEmpty()) return;

        Money gross = unsettledPayments.stream()
                .map(Payment::getAmount)
                .reduce(Money::add)
                .orElseThrow();

        long fee = Math.round(gross.getAmount() * FEE_RATE);
        long gst = Math.round(fee * GST_RATE);

        Money feeAmount = Money.of(fee, gross.getCurrency());
        Money gstAmount = Money.of(gst, gross.getCurrency());
        Money netAmount = gross.subtract(feeAmount).subtract(gstAmount);

        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .gstAmount(gstAmount)
                .feeAmount(feeAmount)
                .netAmount(netAmount)
                .status(SettlementStatus.INITIATED)
                .build();

        settlementRepository.save(settlement);
    }
}
