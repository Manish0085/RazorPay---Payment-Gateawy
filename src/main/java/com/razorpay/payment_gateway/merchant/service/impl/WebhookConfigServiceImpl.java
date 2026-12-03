package com.razorpay.payment_gateway.merchant.service.impl;

import com.razorpay.payment_gateway.merchant.dto.request.UpdateWebhookConfigRequest;
import com.razorpay.payment_gateway.merchant.dto.response.WebhookConfigResponse;
import com.razorpay.payment_gateway.merchant.repository.MerchantRepository;
import com.razorpay.payment_gateway.merchant.repository.WebhookConfigRepository;
import com.razorpay.payment_gateway.merchant.service.WebhookConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class WebhookConfigServiceImpl implements WebhookConfigService {

    WebhookConfigRepository webhookConfigRepository;
    MerchantRepository merchantRepository;

    @Override
    public WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request) {
        return null;
    }

    @Override
    public List<WebhookConfigResponse> listAllWebhook(UUID merchantId) {
        return null;
    }

    @Override
    public WebhookConfigResponse getById(UUID merchantId, UUID configId) {
        return null;
    }

    @Override
    public WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request) {
        return null;
    }

    @Override
    public void delete(UUID merchantId, UUID configId) {

    }
}
