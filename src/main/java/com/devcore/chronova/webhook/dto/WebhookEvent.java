package com.devcore.chronova.webhook.dto;

import java.time.Instant;

import com.devcore.chronova.payment.dto.PaymentData;

public record WebhookEvent(
  String id, 
  String type, 
  Instant createdAt, 
  PaymentData data
) {}
