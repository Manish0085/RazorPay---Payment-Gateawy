package com.razorpay.payment_gateway.merchant.repository;

import com.razorpay.payment_gateway.merchant.entity.MerchantWebhookConfig;
import io.micrometer.common.KeyValues;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface WebhookConfigRepository extends JpaRepository<MerchantWebhookConfig, UUID> {
    List<MerchantWebhookConfig> findByMerchant_id(UUID merchantId);

    Optional<MerchantWebhookConfig> findByIdAndMerchant_id(UUID configId, UUID merchantId);


    List<MerchantWebhookConfig> findByMerchant_IdAndEnabledTrue(UUID merchantId);
}
