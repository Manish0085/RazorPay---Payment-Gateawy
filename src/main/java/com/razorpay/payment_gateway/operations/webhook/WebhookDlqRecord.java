package com.razorpay.payment_gateway.operations.webhook;

import com.razorpay.payment_gateway.common.enums.WebhookEventStatus;
import com.razorpay.payment_gateway.operations.entity.DlqEvent;
import com.razorpay.payment_gateway.operations.entity.WebhookEvent;
import com.razorpay.payment_gateway.operations.repository.DlqEventRepository;
import com.razorpay.payment_gateway.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Stack;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookDlqRecord {

    private final WebhookEventRepository webhookEventRepository;
    private final DlqEventRepository dlqEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAfterAttemptExhausted(WebhookEvent event, String finalError)  {
        log.debug("Recording the dlq event with webhookEventId: {}", event.getId());
        event.setStatus(WebhookEventStatus.DEAD);
        webhookEventRepository.save(event);

        DlqEvent dlqEvent = DlqEvent.builder()
                .webhookEvent(event)
                .merchantId(event.getMerchantId())
                .finalError(finalError)
                .payload(event.getPayload())
                .build();

        dlqEventRepository.save(dlqEvent);
    }

    public void recordConsumerFailed(ConsumerRecord<String, Map<String, Object>> record, String error) {


        Map<String, Object> envelope = record.value();

        UUID merchantId = null;
        try {
            Map<String, Object> data = (Map<String, Object>) envelope.get("data");
            Object merchantIdRaw  = data != null? data.get("merchantId"): null;
            if (merchantIdRaw != null) {
                merchantId = UUID.fromString(merchantIdRaw.toString());
            }
        } catch (Exception ignore) {}

        log.debug("Recording the dlq because consumer failed event with merchantId: {}", merchantId);

        DlqEvent dlqEvent = DlqEvent.builder()
                .webhookEvent(null)
                .merchantId(merchantId)
                .finalError(error)
                .payload(envelope != null? envelope: Map.of())
                .build();

        dlqEventRepository.save(dlqEvent);

    }

}
