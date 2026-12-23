package com.razorpay.payment_gateway.payment.processor.dto;

import com.razorpay.payment_gateway.common.entity.Money;
import com.razorpay.payment_gateway.common.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Schema(
        name = "PaymentProcessorRequest",
        description = "Internal request containing payment details required for payment processing."
)
public record PaymentProcessorRequest(
        @Schema(
                description = "Unique identifier of the processing attempt.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID processingId,

        @Schema(
                description = "Unique identifier of the payment.",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID paymentId,

        @Schema(
                description = "Payment method used for processing.",
                implementation = PaymentMethod.class,
                example = "CARD"
        )
        PaymentMethod method,

        @Schema(
                description = "Payment amount and currency information."
        )
        Money amount,

        @Schema(
                description = "Primary Account Number. Sensitive cardholder data; never expose in API documentation or logs.",
                hidden = true
        )
        String pan,

        @Schema(
                description = "Card expiration information. Sensitive payment data.",
                hidden = true
        )
        String expiry,

        @Schema(
                description = "Additional payment-method-specific processing details.",
                hidden = true
        )
        Map<String, Object> methodDetails
) {

    public static PaymentProcessorRequest card(UUID paymentId, String pan, String expiry, Money amount, Map<String, Object> details) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, PaymentMethod.CARD, amount, pan, expiry, details);
    }

    public static PaymentProcessorRequest nonCard(UUID paymentId, PaymentMethod method,  Money amount, Map<String, Object> details) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, method, amount, null, null, details);
    }
}
