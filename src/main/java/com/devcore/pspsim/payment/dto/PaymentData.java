package com.devcore.pspsim.payment.dto;

import java.time.Instant;

public record PaymentData(
  String id, 
  String status, 
  Long amount, 
  String currency,
  String reference, 
  Instant paidAt
) {}
