package com.devcore.chronova.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.payment.dto.PaymentCreateResponse;
import com.devcore.chronova.payment.dto.PaymentRequest;
import com.devcore.chronova.payment.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

  private final PaymentService paymentService;

  public PaymentController(PaymentService paymentService){
    this.paymentService = paymentService;
  }


  @PostMapping
  public ResponseEntity<PaymentCreateResponse> create(
    @AuthenticationPrincipal Long merchantId,
    @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
    @Valid @RequestBody PaymentRequest request
  ){
    PaymentCreateResponse payment = paymentService.create(merchantId, idempotencyKey, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(payment);
  }

}
