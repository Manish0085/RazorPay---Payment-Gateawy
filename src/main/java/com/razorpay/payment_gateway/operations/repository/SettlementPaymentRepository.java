package com.razorpay.payment_gateway.operations.repository;

import com.razorpay.payment_gateway.operations.entity.SettlementPayment;
import com.razorpay.payment_gateway.operations.entity.SettlementPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, SettlementPaymentId> {

}
