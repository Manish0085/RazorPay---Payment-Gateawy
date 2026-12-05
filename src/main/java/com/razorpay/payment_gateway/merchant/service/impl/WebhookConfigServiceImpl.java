package com.razorpay.payment_gateway.merchant.service.impl;

import com.razorpay.payment_gateway.common.exception.ResourceNotFoundException;
import com.razorpay.payment_gateway.common.util.RandomizerUtil;
import com.razorpay.payment_gateway.merchant.api.MerchantWebhookApi;
import com.razorpay.payment_gateway.merchant.dto.request.UpdateWebhookConfigRequest;
import com.razorpay.payment_gateway.merchant.dto.response.WebhookConfigResponse;
import com.razorpay.payment_gateway.common.dto.WebhookTarget;
import com.razorpay.payment_gateway.merchant.entity.Merchant;
import com.razorpay.payment_gateway.merchant.entity.MerchantWebhookConfig;
import com.razorpay.payment_gateway.merchant.mapper.WebhookConfigMapper;
import com.razorpay.payment_gateway.merchant.repository.MerchantRepository;
import com.razorpay.payment_gateway.merchant.repository.WebhookConfigRepository;
import com.razorpay.payment_gateway.merchant.service.WebhookConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class WebhookConfigServiceImpl implements WebhookConfigService, MerchantWebhookApi {

    WebhookConfigRepository mechantWebhookConfigRepository;
    MerchantRepository merchantRepository;

    BytesEncryptor bytesEncryptor;
    WebhookConfigMapper webhookMapper;
    @Override
    @Transactional
    public WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("MERCHANT_NOT_FOUND", "merchant not found with id: " + merchantId));

        String rawSecret = RandomizerUtil.randomBase64(32);
        byte[] rawSecretBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        String encryptSecret = Base64.getEncoder().encodeToString(
                bytesEncryptor.encrypt(rawSecretBytes)
        );

        MerchantWebhookConfig config = MerchantWebhookConfig.builder()
                .merchant(merchant)
                .webhookSecretHash(encryptSecret)
                .enabled(true)
                .targetUrl(request.getTargetUrl())
                .eventType(request.getEventTypes())
                .build();

        config = mechantWebhookConfigRepository.save(config);

        return webhookMapper.toResponse(config, rawSecret);
    }

    @Override
    public List<WebhookConfigResponse> listAllWebhook(UUID merchantId) {
        return mechantWebhookConfigRepository.findByMerchant_id(merchantId).stream()
                .map(config -> webhookMapper.toResponse(config, null))
                .toList();
    }

    @Override
    public WebhookConfigResponse getById(UUID merchantId, UUID configId) {
        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        return webhookMapper.toResponse(config, null);
    }

    @Override
    @Transactional
    public WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request) {
        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        config.setTargetUrl(request.getTargetUrl());
        config.setEventType(request.getEventTypes());
        log.info("Merchant webhook config update id={} merchant={}", configId, merchantId);
        return webhookMapper.toResponse(config, null);
    }

    @Override
    @Transactional
    public void delete(UUID merchantId, UUID configId) {
        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        mechantWebhookConfigRepository.delete(config);
        log.info("Merchant webhook config delete id={}, merchantId={}", configId,  merchantId);
    }

    private MerchantWebhookConfig requiredOwnedConfig(UUID merchantId, UUID configId) {
        return mechantWebhookConfigRepository.findByIdAndMerchant_id(configId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("MERCHANT_WEBHOOK_CONFIG_NOT_FOUND", "Merchant webhook config with config id" + configId + " and MerchantId " + merchantId + "not found"));
    }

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
}
