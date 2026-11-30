package com.devcore.chronova.webhook.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.shared.BaseEntity;
import com.devcore.chronova.webhook.enums.WebhookEventType;
import com.devcore.chronova.webhook.enums.WebhookStatus;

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
@Table(name = "webhook_deliveries")
public class WebhookDelivery extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "payment_id", nullable = false)
  private Payment payment;

  @Column(name = "public_id", nullable = false, unique = true, length = 64)
  private String publicId;

  @Column(name = "event_type", nullable = false, length = 50)
  private WebhookEventType eventType;

  @Column(nullable = false)
  private String payload;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private WebhookStatus status;

  @Column(nullable = false)
  private Integer attempts = 0;

  @Column(name = "next_retry_at")
  private Instant nextRetryAt;

  @Column(name = "last_response_code")
  private Short lastResponseCode;

  @Column(name = "last_error", length = 500)
  private String lastError;

  @Column(name = "delivered_at")
  private Instant deliveredAt;

  // Constructor
  public WebhookDelivery() {}

  // Getter & Setter
  public Long getId(){ return id; }
  
  public Payment getPayment(){ return payment; }
  public void setPayment(Payment payment){ this.payment = payment; }

  public String getPublicId(){ return publicId; }
  public void setPublicId(String publicId){ this.publicId = publicId; }

  public WebhookEventType getEventType(){ return eventType; }
  public void setEventType(WebhookEventType eventType){ this.eventType = eventType; }

  public String getPayload(){ return payload; }
  public void setPayload(String payload){ this.payload = payload; }

  public WebhookStatus getStatus(){ return status; }
  public void setStatus(WebhookStatus status){ this.status = status; }

  public Integer getAttempts(){ return attempts; }
  public void setAttempts(Integer attempts){ this.attempts = attempts; }

  public Instant getNextRetryAt(){ return nextRetryAt; }
  public void setNextRetryAt(Instant nextRetryAt){ this.nextRetryAt = nextRetryAt; }

  public Short getLastResponseCode(){ return lastResponseCode; }
  public void setLastResponseCode(Short lastResponseCode){ this.lastResponseCode = lastResponseCode; }

  public String getLastError(){ return lastError; }
  public void setLastError(String lastError){ this.lastError = lastError; }

  public Instant getDeliveredAt(){ return deliveredAt; }
  public void setDeliveredAt(Instant deliveredAt){ this.deliveredAt = deliveredAt; }

  // Helper
  public void scheduleRetry() {
    this.attempts++;

    long delayMinutes = (long) Math.pow(2, this.attempts - 1);

    this.nextRetryAt = Instant.now() .plus(delayMinutes, ChronoUnit.MINUTES);
  }
}
