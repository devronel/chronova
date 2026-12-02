package com.devcore.chronova.payment.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.chronova.exception.IdempotencyConflictException;
import com.devcore.chronova.exception.ResourceNotFoundException;
import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.merchant.repository.MerchantRepository;
import com.devcore.chronova.payment.dto.PaymentRequest;
import com.devcore.chronova.payment.dto.PaymentResponse;
import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.payment.repository.PaymentRepository;
import com.devcore.chronova.shared.ApiKeyGenerator;
import com.devcore.chronova.webhook.enums.WebhookEventType;
import com.devcore.chronova.webhook.service.WebhookService;

import jakarta.validation.ValidationException;

@Service
public class PaymentService {

  private static final int DEFAULT_EXPIRY_MINUTES = 30;
  private static final int MIN_EXPIRY_MINUTES = 5;
  private static final int MAX_EXPIRY_MINUTES = 1440;
  
  private final PaymentRepository paymentRepository;
  private final MerchantRepository merchantRepository;
  private final WebhookService webhookService;
  private final Clock clock;

  public PaymentService(
    PaymentRepository paymentRepository, 
    MerchantRepository merchantRepository,
    WebhookService webhookService,
    Clock clock
  ){
    this.paymentRepository = paymentRepository;
    this.merchantRepository = merchantRepository;
    this.webhookService = webhookService;
    this.clock = clock;
  }


  /**
   * Create or Fetch Payment
   * 
   * This includes checking of idempotency key and return the existing payment.
   * Hash the request body using SHA-256.
   * 
   * @param merchantId
   * @param idempotencyKey of the client per transaction to avoid duplicate payment in the same transaction
   * @param payload contains required fields from client
   * @return payment information that need by client
   * @throws ResourceNotFoundException if no merchant found by merchant id
   * @throws IdempotencyConflictException if idempotency key already used
   */
  public PaymentResponse create(Long merchantId, String idempotencyKey, PaymentRequest payload){

    Merchant merchant = merchantRepository.findById(merchantId)
      .orElseThrow(() -> new ResourceNotFoundException("Merchant not found."));

    String idemKey = clean(idempotencyKey);

    if(idemKey != null && idemKey.length() > 255){
      throw new ValidationException("Idempotency-Key must be at most 255 characters.");
    }

    String requestHash = hashRequest(payload);

    if(idemKey != null){
      
      Optional<Payment> existing = paymentRepository.findByMerchantIdAndIdempotencyKey(merchant.getId(), idempotencyKey);

      if(existing.isPresent()){
        
        Payment old = existing.get();

        if(!requestHash.equals(old.getRequestHash())){
          throw new IdempotencyConflictException("Idempotency-Key was already used with different request data.");
        }

        return toResponse(old);
      }

    }

    Payment newPayment = new Payment();
    newPayment.setMerchant(merchant);
    newPayment.setAmount(payload.amount());
    newPayment.setCurrency(payload.currency());
    newPayment.setSuccessUrl(payload.successUrl());
    newPayment.setCancelUrl(clean(payload.cancelUrl()));
    newPayment.setDescription(clean(payload.description()));
    newPayment.setReference(clean(payload.reference()));
    if(idemKey != null){
      newPayment.setIdempotencyKey(idemKey);
      newPayment.setRequestHash(requestHash);
    }
    newPayment.setPublicId("pay_" + ApiKeyGenerator.generateKey());
    newPayment.setStatus(PaymentStatus.PENDING);
    newPayment.setExpiresAt(calculateExpiry(payload.expiresInMinutes()));

    Payment addedPayment = paymentRepository.save(newPayment);

    return toResponse(addedPayment);

  }


  // Mark payment as expired
  @Transactional
  public void expire(Long paymentId){
    int updated = paymentRepository.markExpired(paymentId, Instant.now(), PaymentStatus.PENDING, PaymentStatus.EXPIRED);
    
    if(updated == 0) return;

    // Webhook
    Payment payment = paymentRepository.findById(paymentId).orElseThrow();
    
    // Create and dispatch a webhook data to merchant
    if(payment.getMerchant().getWebhookUrl() != null){
      webhookService.create(payment, WebhookEventType.PAYMENT_EXPIRED);
    }
  }
  

  /**
   * Find payment by merchant id and payment public id
   * 
   * @param merchantId
   * @param publicId
   * @return payment details
   * @throws ResourceNotFoundException if no paymnt found
   */
  public PaymentResponse find(Long merchantId, String publicId){
    
    Payment payment = paymentRepository.findByPublicIdAndMerchantId(publicId, merchantId)
      .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

    return toResponse(payment);
    
  }


  // Calculate the expiration of payment
  private Instant calculateExpiry(Integer requestedMinutes) {
    int minutes = (requestedMinutes == null) ? DEFAULT_EXPIRY_MINUTES : requestedMinutes;

    if (minutes < MIN_EXPIRY_MINUTES || minutes > MAX_EXPIRY_MINUTES) {
      throw new ValidationException("expires_in_minutes must be between " + MIN_EXPIRY_MINUTES + " and " + MAX_EXPIRY_MINUTES);
    }

    return Instant.now(clock).plus(Duration.ofMinutes(minutes));
  }


  private PaymentResponse toResponse(Payment payment){
    return new PaymentResponse(
      payment.getPublicId(),
      payment.getStatus(),
      payment.getAmount(),
      payment.getCurrency(),
      "http://localhost:8080/checkout/" + payment.getPublicId(),
      payment.getSuccessUrl(),
      payment.getCancelUrl(),
      payment.getDescription(),
      payment.getReference(),
      payment.getCardLast4(),
      payment.getCardBrand(),
      payment.getFailureReason(),
      payment.getExpiresAt(),
      payment.getPaidAt(),
      payment.getCreatedAt(),
      payment.getUpdatedAt()
    );
  }


  private static String clean(String value) {
    return (value == null || value.isBlank()) ? null : value.trim();
  }


  // Hash the data using SHA-256
  private String hashRequest(PaymentRequest payload) {
    String canonical = String.join("|",
      String.valueOf(payload.amount()),
      payload.currency().toUpperCase(),
      String.valueOf(clean(payload.successUrl())),
      String.valueOf(clean(payload.cancelUrl())),
      String.valueOf(clean(payload.description())),
      String.valueOf(clean(payload.reference())),
      String.valueOf(payload.expiresInMinutes()));

    return ApiKeyGenerator.sha256(canonical);
  }

}
