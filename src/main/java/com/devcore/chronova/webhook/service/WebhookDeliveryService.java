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

@Service
public class WebhookDeliveryService {

  private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

  private final RestClient restClient;
  private final WebhookRepository webhookRepository;
  private final WebhookDeliveryClaimService webhookDeliveryClaimService;

  public WebhookDeliveryService(
    RestClient restClient, 
    WebhookRepository webhookRepository,
    WebhookDeliveryClaimService webhookDeliveryClaimService
  ){
    this.restClient = restClient;
    this.webhookRepository = webhookRepository;
    this.webhookDeliveryClaimService = webhookDeliveryClaimService;
  }


  /**
   * Setup rest client for sending post request to the merchant
   * 
   * Include add header name called "X-Webhook-Signature" for signature.
   * Ensure the content type is json
   * 
   * @param webhookUrl of merchant
   * @param payload data of merchant including the payments, event type and etc.
   * @param signature combination of merchant webhook secret and payload to generate HmacSha256
   * @return boolean, true if success and false if fail
   */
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


  /**
   * Dispatches a webhook delivery to the merchant.
   * 
   * Atomically claims the delivery by changing its status from PENDING
   * to PROCESSING to prevent other workers from processing the same delivery.
   * 
   * After sending the webhook, updates its status based on the result.
   * If delivery fails and retry attempts remain, schedules the next attempt.
   * 
   * @param id of webhook to be delivered
   */
  @Async("taskExecutor")
  public void dispatchWebhook(Long id){

    // Update the status first from pending to processing
    if(!webhookDeliveryClaimService.toBeDelivered(id)){
      return;
    }

    // Fetch delivery with payment and merchant
    WebhookDelivery webhook = webhookRepository.findByIdWithPaymentAndMerchant(id)
      .orElseThrow(() -> new ResourceNotFoundException("Webhook delivery not found."));

    Payment payment = webhook.getPayment();
    Merchant merchant = payment.getMerchant();

    try {

      // Get merchant webhook URL and secret
      String webhookUrl = merchant.getWebhookUrl();
      String webhookSecret = WebhookSecret.decryptWebhookSecret(merchant.getWebhookSecret());
      
      // Generate signature
      String payload = webhook.getPayload();
      String signature = WebhookSecret.signPayloadHmacSha256(webhookSecret, payload);

      // Send webhook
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
