package com.devcore.chronova.webhook.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;
import com.devcore.chronova.webhook.repository.WebhookRepository;

@Service
public class WebhookSchedulerService {

  private final WebhookRepository webhookRepository;
  private final WebhookService webhookService;

  public WebhookSchedulerService(WebhookRepository webhookRepository, WebhookService webhookService){
    this.webhookRepository = webhookRepository;
    this.webhookService = webhookService;
  }


  /**
   * Schedule dispatch of webhook
   * 
   * Dispatch run every 30 seconds.
   * Only pending and retrying status of webhook is dispatch.
   */
  @Scheduled(fixedDelay = 30_000)
  public void dispatchPendingDeliveries(){
    System.out.println("Scheduler executed: " + Instant.now());
    List<WebhookDelivery> pendingDeliveries = webhookRepository.findAllPendingDeliveries(
      List.of(WebhookStatus.PENDING, WebhookStatus.RETRYING), 
      Instant.now(),
      PageRequest.of(0, 50)
    );

    for (WebhookDelivery webhookDelivery : pendingDeliveries) {
      webhookService.dispatchWebhook(webhookDelivery.getId());
    }

  }

}
