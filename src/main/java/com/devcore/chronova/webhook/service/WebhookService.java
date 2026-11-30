package com.devcore.chronova.webhook.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.devcore.chronova.exception.ResourceNotFoundException;
import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.payment.model.Payment;
import com.devcore.chronova.webhook.WebhookSecret;
import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;
import com.devcore.chronova.webhook.repository.WebhookRepository;

import tools.jackson.databind.ObjectMapper;

@Service
public class WebhookService {

  private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

  private final RestClient restClient;
  private final WebhookRepository webhookRepository;
  private final ObjectMapper objectMapper;

  public WebhookService(
    RestClient restClient, 
    WebhookRepository webhookRepository,
    ObjectMapper objectMapper
  ){
    this.restClient = restClient;
    this.webhookRepository = webhookRepository;
    this.objectMapper = objectMapper;
  }

  public boolean sendWebhook(String webhookUrl, String payload, String signature){
    try {
      ResponseEntity<Void> response = restClient.post()
        .uri(webhookUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .header("X-Webhook-Signature", signature)
        .body(payload)
        .retrieve()
        .toBodilessEntity();
  
      return response.getStatusCode().is2xxSuccessful();
    } catch (Exception e) {
      return false;
    }
  }


  @Async("taskExecutor")
  public void dispatchWebhook(Long id){

    // 1. Fetch delivery with payment and merchant
    WebhookDelivery webhook = webhookRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Webhook delivery not found."));

    Payment payment = webhook.getPayment();
    Merchant merchant = payment.getMercant();

    try {

      // 2. Get merchant webhook URL and secret
      String webhookUrl = merchant.getWebhookUrl();
      String webhookSecret = WebhookSecret.decryptWebhookSecret(merchant.getWebhookSecret());
      
      // 3. Generate signature
      String payload = webhook.getPayload();
      String signature = WebhookSecret.signPayloadHmacSha256(webhookSecret, payload);

      // 4. Send webhook
      boolean successful = sendWebhook(webhookUrl, payload, signature);

      if (successful) {
        webhook.setStatus(WebhookStatus.DELIVERED);
        webhook.setDeliveredAt(Instant.now());
        webhook.setNextRetryAt(null);
      } else {
        webhook.scheduleRetry();

        if (webhook.getAttempts() >= 5) {
          webhook.setStatus(WebhookStatus.FAILED);
          webhook.setNextRetryAt(null);
        } else {
          webhook.setStatus(WebhookStatus.RETRYING);
        }
      }

      webhookRepository.save(webhook);
    } catch (Exception e) {
      log.warn("dispatch_webhook_error", e);
    }

  }

}
