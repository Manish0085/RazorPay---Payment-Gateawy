package com.razorpay.payment_gateway.operations.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.razorpay.payment_gateway.common.dto.WebhookTarget;
import com.razorpay.payment_gateway.common.enums.WebhookEventStatus;
import com.razorpay.payment_gateway.common.util.SignerUtil;
import com.razorpay.payment_gateway.merchant.api.MerchantWebhookApi;
import com.razorpay.payment_gateway.operations.entity.WebhookEvent;
import com.razorpay.payment_gateway.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.transaction.CannotCreateTransactionException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookKafkaConsumer {

    private final MerchantWebhookApi merchantWebhookApi;
    private final ObjectMapper objectMapper;
    private final SignerUtil signerUtil;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue retryQueue;
    private final WebhookDlqRecord dlqRecord;

    @KafkaListener(topics = {
            "${app.kafka.topics.payments:payments.events}",
            "${app.kafka.topics.orders:orders.events}",
            "${app.kafka.topics.refunds:refunds.events}",
            "${app.kafka.topics.settlements:settlements.events}"
    })
    public void onWebhookEvent(ConsumerRecord<String, Map<String, Object>>  record, Acknowledgment ack){
        try {


            Map<String, Object> envelop = record.value();
            Map<String, Object> data = (Map<String, Object>) envelop.get("data");
            String eventType = (String) data.get("eventType");

            Object merchantIdRaw = data.get("merchantId");

            if (merchantIdRaw == null) {
                log.warn("No merchantId is found, skipping the event: {}", eventType);
                ack.acknowledge();
                return;
            }

            UUID merchantId = UUID.fromString(merchantIdRaw.toString());
            List<WebhookTarget> targets = merchantWebhookApi.getActiveConfigsForEvent(merchantId, eventType);
            if (targets.isEmpty()) {
                log.info("No webhook target was found, skipping event: {}", eventType);
                ack.acknowledge();
                return;
            }

            Map<String, Object> signatureData = Map.of(
                    "event", eventType, "payload", data
            );

            String signatureJson = objectMapper.writeValueAsString(signatureData);

            for (WebhookTarget target : targets) {
                String signature = signerUtil.sign(signatureJson, target.webhookSecret());

                WebhookEvent event = WebhookEvent.builder()
                        .merchantId(merchantId)
                        .eventType(eventType)
                        .payload(data)
                        .targetUrl(target.targetUrl())
                        .signature(signature)
                        .status(WebhookEventStatus.PENDING)
                        .nextRetryAt(Instant.now())
                        .build();

                webhookEventRepository.save(event);

                // redisQueue.enqueue(webhook.getId());
                retryQueue.enqueue(event.getId(),
                        event.getNextRetryAt());
                log.info("Created a webhook event with id: {}", event.getId());
            }

            ack.acknowledge();
        }
        catch (DataAccessException | CannotCreateTransactionException e) {
            log.error("Webhook consumer failed due to DB down, Could not process the record, offset: {}", record.offset());

            // TODO: check exception for acknowledging
        } catch (Exception logicError) {
            log.error("Webhook consumer failed due to logical error, Could not process the record, offset: {}", logicError.getMessage() );
            dlqRecord.recordConsumerFailed(record, logicError.getMessage());
            ack.acknowledge();
        }
    }
}
