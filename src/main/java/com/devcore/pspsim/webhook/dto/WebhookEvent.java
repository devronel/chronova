package com.devcore.pspsim.webhook.dto;

import java.time.Instant;

import com.devcore.pspsim.payment.dto.PaymentData;

public record WebhookEvent(
  String id, 
  String type, 
  Instant createdAt, 
  PaymentData data
) {}
