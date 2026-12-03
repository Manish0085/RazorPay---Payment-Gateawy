package com.razorpay.payment_gateway.payment.outbox;

import com.razorpay.payment_gateway.common.entity.OutboxEvent;
import com.razorpay.payment_gateway.common.enums.EventAggregateType;
import com.razorpay.payment_gateway.payment.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private final OutboxEventRepository outboxEventRepository;

    public void publish(EventAggregateType aggregateType, UUID aggregateId, String eventType,
                        Map<String, Object> payload) {

        OutboxEvent event = OutboxEvent.builder()
                .aggregateId(aggregateId)
                .aggregateType(aggregateType)
                .evenType(eventType)
                .payload(payload)
                .build();

        outboxEventRepository.save(event);
    }
}
