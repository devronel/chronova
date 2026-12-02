package com.devcore.chronova.webhook.jobs;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;
import com.devcore.chronova.webhook.repository.WebhookRepository;
import com.devcore.chronova.webhook.service.WebhookDeliveryService;

@Component
public class WebhookDeliveryJob {

  private final WebhookRepository webhookRepository;
  private final WebhookDeliveryService webhookDeliveryService;

  public WebhookDeliveryJob(WebhookRepository webhookRepository, WebhookDeliveryService webhookDeliveryService){
    this.webhookRepository = webhookRepository;
    this.webhookDeliveryService = webhookDeliveryService;
  }


  /**
   * Schedule dispatch of webhook
   * 
   * Dispatch run every 30 seconds.
   * Only pending and retrying status of webhook is dispatch.
   */
  @Scheduled(fixedDelay = 30_000)
  public void dispatchPendingDeliveries(){
    System.out.println("Webhook worker is busy.");
    List<WebhookDelivery> pendingDeliveries = webhookRepository.findAllPendingDeliveries(
      List.of(WebhookStatus.PENDING, WebhookStatus.RETRYING), 
      Instant.now(),
      PageRequest.of(0, 50)
    );

    for (WebhookDelivery webhookDelivery : pendingDeliveries) {
      webhookDeliveryService.dispatchWebhook(webhookDelivery.getId());
    }

  }

}
