package com.devcore.chronova.webhook.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.webhook.model.WebhookDelivery;

@Repository
public interface WebhookRepository extends JpaRepository<WebhookDelivery, Long> {

}
