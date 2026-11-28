package com.devcore.chronova.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devcore.chronova.payment.dto.PaymentRequest;
import com.devcore.chronova.payment.dto.PaymentResponse;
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
  public ResponseEntity<PaymentResponse> create(
    @AuthenticationPrincipal Long merchantId,
    @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
    @Valid @RequestBody PaymentRequest request
  ){
    PaymentResponse payment = paymentService.create(merchantId, idempotencyKey, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(payment);
  }


  @GetMapping("/{id}")
  public ResponseEntity<PaymentResponse> find(
    @AuthenticationPrincipal Long merchantId,
    @PathVariable String id
  ){
    PaymentResponse payment = paymentService.find(merchantId, id);
    return ResponseEntity.ok(payment);
  }

}
