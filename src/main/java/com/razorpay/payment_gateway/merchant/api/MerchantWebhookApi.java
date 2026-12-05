package com.razorpay.payment_gateway.merchant.api;

import com.razorpay.payment_gateway.common.dto.WebhookTarget;

import java.util.List;
import java.util.UUID;

public interface MerchantWebhookApi {

    List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType);
}
