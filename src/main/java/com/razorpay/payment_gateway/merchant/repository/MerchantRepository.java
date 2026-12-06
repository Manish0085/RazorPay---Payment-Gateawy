package com.razorpay.payment_gateway.merchant.repository;

import com.razorpay.payment_gateway.common.enums.MerchantStatus;
import com.razorpay.payment_gateway.merchant.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmail(String email);

    List<Merchant> findByStatus(MerchantStatus active);
}

