package com.razorpay.payment_gateway.operations.repository;

import com.razorpay.payment_gateway.common.enums.WebhookEventStatus;
import com.razorpay.payment_gateway.operations.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {


    List<WebhookEvent> findByStatusAndNextRetryAtBefore(WebhookEventStatus pending, Instant now);
}
