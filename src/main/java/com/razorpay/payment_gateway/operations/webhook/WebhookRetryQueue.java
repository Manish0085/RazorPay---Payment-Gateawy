package com.razorpay.payment_gateway.operations.webhook;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookRetryQueue {

    @Value("${app.webhook.delivery.redis-key:webhook-retry}")
    private String key;
    private final StringRedisTemplate redisTemplate;

    public void enqueue(UUID webhookEventId, Instant retryAt) {
        long time = retryAt.toEpochMilli();
        redisTemplate.opsForZSet().add(key, webhookEventId.toString(), time);
        log.info("Enqueue a webhook event with id: {}", webhookEventId);
    }

    public Set<UUID> pollDue(int limit) {
        long now = LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli();
        Set<ZSetOperations.TypedTuple<String>> due = redisTemplate.opsForZSet()
                .rangeByScoreWithScores(key, 0, now, 0, limit);

        if (due == null || due.isEmpty()) return Set.of();

        due.forEach(tuple -> redisTemplate
                .opsForZSet()
                .remove(key, tuple.getValue())
        );

        return due.stream()
                    .map(tuple -> UUID.fromString(tuple.getValue()))
                    .collect(Collectors.toSet()
                );
    }

    public void enqueueIfAbsent(UUID id, Instant nextRetryAt) {

        redisTemplate.opsForZSet().addIfAbsent(key, id.toString(), nextRetryAt.toEpochMilli());
    }
}
