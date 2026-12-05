package com.razorpay.payment_gateway.operations.webhook;

import com.razorpay.payment_gateway.common.enums.WebhookEventStatus;
import com.razorpay.payment_gateway.operations.entity.WebhookEvent;
import com.razorpay.payment_gateway.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookDeliveryScheduler {

    private final WebhookRetryQueue retryQueue;
    private final WebhookEventRepository eventRepository;
    private final WebhookDeliveryExecutor webhookDeliveryExecutor;

    @Value("${app.webhook.delivery.oll-batch-size:100}")
    private int batchSize;

    @Scheduled(fixedDelay = 1000)
    public void pollAndDeliver() {
        Set<UUID> due = retryQueue.pollDue(batchSize);
        if (due.isEmpty()) return;

        for (UUID webhookEventId: due) {
            // executor.deliver(webhookEventId);
            webhookDeliveryExecutor.delivery(webhookEventId);

        }
    }

    @Scheduled(fixedDelay = 10000)
    public void reconcileFromDatabase() {
        Instant now = Instant.now();
        List<WebhookEvent> due = eventRepository.findByStatusAndNextRetryAtBefore(WebhookEventStatus.PENDING, now);

        for (WebhookEvent event: due) {
            retryQueue.enqueueIfAbsent(event.getId(), event.getNextRetryAt());
        }
    }

}
