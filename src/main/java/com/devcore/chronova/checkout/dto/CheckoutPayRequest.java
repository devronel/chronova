package com.devcore.chronova.checkout.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckoutPayRequest(
  @NotBlank
  @Pattern(regexp = "^[0-9 -]+$", message = "Card number is invalid")
  String cardNumber,

  @NotBlank
  @Pattern(regexp = "^(0[1-9]|1[0-2])/[0-9]{2}$", message = "Expiry must be MM/YY")
  String expiry,

  @NotBlank
  @Pattern(regexp = "^[0-9]{3,4}$", message = "CVC must be 3 or 4 digits")
  String cvc
) {}
