package com.devcore.chronova.payment.dto;

import java.time.Instant;

import com.devcore.chronova.payment.enums.PaymentStatus;

public record PaymentResponse(
  String id,
  PaymentStatus status,
  Long amount,
  String currency,
  String checkoutUrl,
  String successUrl,
  String cancelUrl,
  String description,
  String reference,
  String cardLast4,
  String cardBrand,
  String failureReason,
  Instant expiresAt,
  Instant paidAt,
  Instant createdAt,
  Instant updatedAt
) {}
