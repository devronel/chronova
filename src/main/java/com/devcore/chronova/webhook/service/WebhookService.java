package com.devcore.chronova.webhook.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.devcore.chronova.payment.dto.PaymentData;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.shared.ApiKeyGenerator;
import com.devcore.chronova.webhook.dto.WebhookEvent;
import com.devcore.chronova.webhook.enums.WebhookEventType;
import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;
import com.devcore.chronova.webhook.repository.WebhookRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class WebhookService {

  private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

  private final WebhookRepository webhookRepository;
  private final WebhookDeliveryService webhookDeliveryService;
  private final ObjectMapper objectMapper;

  public WebhookService(
    WebhookRepository webhookRepository,
    WebhookDeliveryService webhookDeliveryService,
    ObjectMapper objectMapper
  ){
    this.webhookRepository = webhookRepository;
    this.webhookDeliveryService = webhookDeliveryService;
    this.objectMapper = objectMapper;
  }


  /**
   * Create new webhook delivery
   * 
   * Include generating webhook public ic, build json payload
   * from webhooks delivery data and dispatch newly created webhook
   * to mechant.
   * 
   * @param payment entity
   * @param type of webhook events
   */
  public void create(Payment payment, WebhookEventType type){
    String webhookKey = "evt_" + ApiKeyGenerator.generateKey();
  
    WebhookDelivery delivery = new WebhookDelivery();
    delivery.setPayment(payment);
    delivery.setPublicId(webhookKey);
    delivery.setEventType(type);
    delivery.setPayload(buildPayload(payment, type, webhookKey));
    delivery.setStatus(WebhookStatus.PENDING);
    delivery.setAttempts(0);

    WebhookDelivery saved = webhookRepository.save(delivery);

    // Dispatch webhook
    webhookDeliveryService.dispatchWebhook(saved.getId());
  }


  // Build json payload for webhook delivery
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
