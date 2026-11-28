package com.devcore.chronova.payment.dto;

import java.time.Instant;
import java.time.LocalDateTime;

import com.devcore.chronova.payment.enums.PaymentStatus;

public record PaymentCreateResponse(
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
  LocalDateTime paidAt,
  LocalDateTime createdAt,
  LocalDateTime updatedAt
) {}
