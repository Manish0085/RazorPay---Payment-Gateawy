package com.razorpay.payment_gateway.merchant.service.impl;

import com.razorpay.payment_gateway.common.dto.WebhookTarget;
import com.razorpay.payment_gateway.common.enums.MerchantStatus;
import com.razorpay.payment_gateway.merchant.api.MerchantLookupService;
import com.razorpay.payment_gateway.merchant.mapper.WebhookConfigMapper;
import com.razorpay.payment_gateway.merchant.repository.MerchantRepository;
import com.razorpay.payment_gateway.merchant.repository.WebhookConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantLookupServiceImpl implements MerchantLookupService {

    WebhookConfigRepository mechantWebhookConfigRepository;
    MerchantRepository merchantRepository;

    BytesEncryptor bytesEncryptor;

    @Override
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType) {
        return mechantWebhookConfigRepository.findByMerchant_IdAndEnabledTrue(merchantId)
                .stream()
                .filter(config -> config.isSubscribedTo(eventType))
                .map(config -> {
                    byte[] decryptedTarget = bytesEncryptor.decrypt(config.getWebhookSecretHash().getBytes(StandardCharsets.UTF_8));
                    return new WebhookTarget(config.getId(), config.getTargetUrl(),
                            new String(decryptedTarget, StandardCharsets.UTF_8));
                })
                .toList();
    }

    @Override
    public List<UUID> listActiveMerchantIds() {
        return merchantRepository.findByStatus(MerchantStatus.ACTIVE)
                .stream()
                .map(merchant -> merchant.getId())
                .toList();
    }
}
