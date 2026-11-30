package com.devcore.chronova.checkout.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.chronova.checkout.dto.CheckoutPayRequest;
import com.devcore.chronova.exception.PaymentExpiredException;
import com.devcore.chronova.exception.PaymentNotPayableException;
import com.devcore.chronova.exception.ResourceNotFoundException;
import com.devcore.chronova.helper.CreditCardValidator;
import com.devcore.chronova.payment.dto.PaymentData;
import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.payment.repository.PaymentRepository;
import com.devcore.chronova.shared.ApiKeyGenerator;
import com.devcore.chronova.webhook.dto.WebhookEvent;
import com.devcore.chronova.webhook.enums.WebhookEventType;
import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;
import com.devcore.chronova.webhook.repository.WebhookRepository;
import com.devcore.chronova.webhook.service.WebhookService;

import jakarta.validation.ValidationException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

@Service
public class CheckoutService {

  private final ObjectMapper objectMapper;
  public final PaymentRepository paymentRepository;
  public final WebhookRepository webhookRepository;
  public final WebhookService webhookService;

  public CheckoutService(
    ObjectMapper objectMapper,
    PaymentRepository paymentRepository,
    WebhookRepository webhookRepository,
    WebhookService webhookService
  ){
    this.objectMapper = objectMapper;
    this.paymentRepository = paymentRepository;
    this.webhookRepository = webhookRepository;
    this.webhookService = webhookService;
  }

  @Transactional
  public String pay(String publicId, CheckoutPayRequest payload){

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
    if(payment.getMercant().getWebhookUrl() != null){
      String webhookKey = "evt_" + ApiKeyGenerator.generateKey();
  
      WebhookDelivery delivery = new WebhookDelivery();
      delivery.setPayment(fresh);
      delivery.setPublicId(webhookKey);
      delivery.setEventType(WebhookEventType.PAYMENT_SUCCEEDED);
      delivery.setPayload(buildPayload(fresh, WebhookEventType.PAYMENT_SUCCEEDED, webhookKey));
      delivery.setStatus(WebhookStatus.PENDING);
      delivery.setAttempts(0);
      delivery.setNextRetryAt(Instant.now());
  
      WebhookDelivery saved = webhookRepository.save(delivery);
  
      // Dispatch webhook
      webhookService.dispatchWebhook(saved.getId());
    }


    return "Pass -> " + payment.getPublicId();

  }


  private String buildPayload(Payment payment, WebhookEventType type, String eventId) {
    
    PaymentData data = new PaymentData(
      payment.getPublicId(),
      payment.getStatus().name().toLowerCase(),
      payment.getAmount(),
      payment.getCurrency(),
      payment.getReference(),
      payment.getPaidAt()
    );

    WebhookEvent event = new WebhookEvent(eventId, type.getValue(), Instant.now(), data);

    try {
      return objectMapper.writeValueAsString(event);
    } catch (JacksonException e) {
      throw new IllegalStateException("Could not build webhook payload", e);
    }
  }

}
