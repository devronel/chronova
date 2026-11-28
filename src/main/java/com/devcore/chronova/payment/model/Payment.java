package com.devcore.chronova.payment.model;

import java.time.Instant;
import java.time.LocalDateTime;

import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.shared.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "public_id", nullable = false, length = 64, unique = true)
  private String publicId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "merchant_id", nullable = false)
  private Merchant merchant;

  @Column(nullable = false)
  private Long amount;

  @Column(nullable = false, length = 3)
  private String currency;

  @Column(nullable = false, length = 20)
  @Enumerated(EnumType.STRING)
  private PaymentStatus status;

  @Column(name = "success_url", nullable = false, length = 2048)
  private String successUrl;

  @Column(name = "cancel_url", nullable = false, length = 2048)
  private String cancelUrl;

  @Column(name = "description", length = 2048)
  private String description;

  @Column(length = 255)
  private String reference;

  @Column(name = "idempotency_key", length = 255)
  private String idempotencyKey;

  @Column(name = "request_hash", length = 64)
  private String requestHash;

  @Column(name = "card_last4", length = 4)
  private String cardLast4;

  @Column(name = "card_brand", length = 20)
  private String cardBrand;

  @Column(name = "failure_reason", length = 100)
  private String failureReason;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "paid_at")
  private LocalDateTime paidAt;

  // Constructor
  public Payment(){}

  // Getter & Setter
  public Long getId(){ return id; }

  public String getPublicId(){ return publicId; }
  public void setPublicId(String publicId){ this.publicId = publicId; }

  public Merchant getMercant(){ return merchant; }
  public void setMerchant(Merchant merchant){ this.merchant = merchant; }

  public Long getAmount(){ return amount; }
  public void setAmount(Long amount){ this.amount = amount; }

  public String getCurrency(){ return currency; }
  public void setCurrency(String currency){ this.currency = currency; }

  public PaymentStatus getStatus(){ return status; }
  public void setStatus(PaymentStatus status){ this.status = status; }

  public String getSuccessUrl(){ return successUrl; }
  public void setSuccessUrl(String successUrl){ this.successUrl = successUrl; }

  public String getCancelUrl(){ return cancelUrl; }
  public void setCancelUrl(String cancelUrl){ this.cancelUrl = cancelUrl; }

  public String getDescription(){ return description; }
  public void setDescription(String description){ this.description = description; }

  public String getReference(){ return reference; }
  public void setReference(String reference){ this.reference = reference; }

  public String getIdempotenctKey(){ return idempotencyKey; }
  public void setIdempotencyKey(String idempotencyKey){ this.idempotencyKey = idempotencyKey; }

  public String getRequestHash(){ return requestHash; }
  public void setRequestHash(String requestHash){ this.requestHash = requestHash; }

  public String getCardLast4(){ return cardLast4; }
  public void setCardLast4(String cardLast4){ this.cardLast4 = cardLast4; }

  public String getCardBrand(){ return cardBrand; }
  public void setCardBrand(String cardBrand){ this.cardBrand = cardBrand; }

  public String getFailureReason(){ return failureReason; }
  public void setFailureReason(String failureReason){ this.failureReason = failureReason; }

  public Instant getExpiresAt(){ return expiresAt; }
  public void setExpiresAt(Instant expiresAt){ this.expiresAt = expiresAt; }
  
  public LocalDateTime getPaidAt(){ return paidAt; }
  public void setPaidAt(LocalDateTime paidAt){ this.paidAt = paidAt; }
  
}
