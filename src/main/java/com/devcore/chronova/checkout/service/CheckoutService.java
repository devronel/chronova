package com.devcore.chronova.checkout.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.chronova.checkout.dto.CheckoutPayRequest;
import com.devcore.chronova.exception.PaymentExpiredException;
import com.devcore.chronova.exception.PaymentNotPayableException;
import com.devcore.chronova.exception.ResourceNotFoundException;
import com.devcore.chronova.helper.CreditCardValidator;
import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.payment.repository.PaymentRepository;
import com.devcore.chronova.webhook.enums.WebhookEventType;
import com.devcore.chronova.webhook.repository.WebhookRepository;
import com.devcore.chronova.webhook.service.WebhookService;

import jakarta.validation.ValidationException;

@Service
public class CheckoutService {

  public final PaymentRepository paymentRepository;
  public final WebhookRepository webhookRepository;
  public final WebhookService webhookService;

  public CheckoutService(
    PaymentRepository paymentRepository,
    WebhookRepository webhookRepository,
    WebhookService webhookService
  ){
    this.paymentRepository = paymentRepository;
    this.webhookRepository = webhookRepository;
    this.webhookService = webhookService;
  }

  @Transactional
  public void pay(String publicId, CheckoutPayRequest payload){

    Payment payment = paymentRepository.findByPublicId(publicId)
      .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));

    // 1. Expired: by status, or by time
    if (payment.getStatus() == PaymentStatus.EXPIRED || (payment.getStatus() == PaymentStatus.PENDING && !Instant.now().isBefore(payment.getExpiresAt()))) {
      throw new PaymentExpiredException("This payment link has expired. Please return to the merchant and start a new payment.");
    }

    // 2. Anything that is not pending cannot be paid
    switch (payment.getStatus()) {
      case SUCCEEDED -> throw new PaymentNotPayableException("This payment has already been completed.");
      case REFUNDED  -> throw new PaymentNotPayableException("This payment has already been completed and refunded.");
      case FAILED    -> throw new PaymentNotPayableException("This payment has already failed. Please return to the merchant and try again.");
      case CANCELED  -> throw new PaymentNotPayableException("This payment was canceled.");
      case PENDING, EXPIRED -> { /* PENDING is payable, EXPIRED was handled above */ }
    }
    
    String digits = payload.cardNumber().replaceAll("[\\s-]", "");
    
    if(digits.length() < 12 || digits.length() > 19){
      throw new ValidationException("Card number must be between 12 and 19 digits.");
    }

    if(!CreditCardValidator.isValidLuhn(digits)){
      throw new ValidationException("Card number is invalid.");
    }

    if(!CreditCardValidator.isValidExpirationDate(payload.expiry())){
      throw new ValidationException("Card is expired.");
    }

    // Save the update payment
    int updated = paymentRepository.markSucceeded(
      payment.getId(), 
      Instant.now(), 
      digits.substring(digits.length() - 4),
      PaymentStatus.PENDING, 
      PaymentStatus.SUCCEEDED
    );

    if (updated == 0) {
      throw new PaymentNotPayableException("This payment can no longer be paid.");
    }

    Payment fresh = paymentRepository.findById(payment.getId()).orElseThrow();

    // Create and dispatch a webhook data to merchant
    if(fresh.getMerchant().getWebhookUrl() != null){
      webhookService.create(fresh, WebhookEventType.PAYMENT_SUCCEEDED);
    }

  }


  @Transactional
  public void failed(String publicId) {
    Payment payment = paymentRepository.findByPublicId(publicId)
        .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));

    // Check expiration
    if (payment.getStatus() == PaymentStatus.EXPIRED || (payment.getStatus() == PaymentStatus.PENDING && !Instant.now().isBefore(payment.getExpiresAt()))) {
      throw new PaymentExpiredException("This payment link has expired. Please return to the merchant and start a new payment.");
    }

    // Only pending payments can fail
    if (payment.getStatus() != PaymentStatus.PENDING) {
      throw new IllegalStateException("Payment is not pending.");
    }

    payment.setStatus(PaymentStatus.FAILED);
    payment.setFailureReason("Card Error");

    // Create webhook event
    String webhookUrl = payment.getMerchant().getWebhookUrl();

    if (webhookUrl != null && !webhookUrl.isBlank()) {
      webhookService.create(payment, WebhookEventType.PAYMENT_FAILED);
    }
  }

}
