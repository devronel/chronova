package com.devcore.chronova.payment.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
  @NotNull @Min(1)
  Long amount,

  @NotBlank @Pattern(regexp = "^[A-Z]{3}$")
  String currency,

  @NotBlank @Size(max = 2048) @URL
  String successUrl,

  @Size(max = 2048) @URL
  String cancelUrl,

  @Size(max = 255)
  String description,

  @Size(max = 255)
  String reference,

  Integer expiresInMinutes
) {}
