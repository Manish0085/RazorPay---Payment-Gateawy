package com.razorpay.payment_gateway.operations.repository;

import com.razorpay.payment_gateway.operations.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface WebhookRepository extends JpaRepository<WebhookEvent, UUID> {


}
