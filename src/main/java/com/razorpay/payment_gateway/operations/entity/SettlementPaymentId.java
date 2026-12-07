package com.razorpay.payment_gateway.operations.entity;

import com.razorpay.payment_gateway.common.entity.BaseEntity;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.util.UUID;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@EqualsAndHashCode
public class SettlementPaymentId {

    UUID settlementId;
    UUID paymentId;
}
