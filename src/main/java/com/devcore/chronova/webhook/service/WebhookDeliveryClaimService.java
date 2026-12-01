package com.devcore.chronova.webhook.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.repository.WebhookRepository;

@Service
public class WebhookDeliveryClaimService {

  private final WebhookRepository webhookRepository;

  public WebhookDeliveryClaimService(WebhookRepository webhookRepository){
    this.webhookRepository = webhookRepository;
  }


  /**
   * Update the webhook status
   * 
   * Update status from pending and retrying into processing.
   * This setup called atomic claiming.
   * 
   * @param id of webhook to be delivered
   * @return boolean
   */
  @Transactional
  public boolean toBeDelivered(Long id){
    return webhookRepository.claimDelivery(
      id, 
      List.of(WebhookStatus.PENDING, WebhookStatus.RETRYING), 
      WebhookStatus.PROCESSING
    ) == 1;
  }

}
