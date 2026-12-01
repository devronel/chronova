package com.devcore.chronova.webhook.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.webhook.enums.WebhookStatus;
import com.devcore.chronova.webhook.model.WebhookDelivery;

@Repository
public interface WebhookRepository extends JpaRepository<WebhookDelivery, Long> {

  @Query("""
    SELECT webhook FROM WebhookDelivery webhook
      WHERE webhook.status IN :statuses 
        AND (
          webhook.nextRetryAt IS NULL OR webhook.nextRetryAt <= :dateNow       
        )
  """)
  List<WebhookDelivery> findAllPendingDeliveries(
    @Param("statuses") List<WebhookStatus> statuses, 
    @Param("dateNow") Instant dateNow,
    Pageable page
  );


  @Modifying
  @Query("""
    UPDATE WebhookDelivery webhook
    SET webhook.status = :newStatus
    WHERE webhook.id = :id
      AND webhook.status IN :currentStatuses
  """)
  int claimDelivery(
    @Param("id") Long id, 
    @Param("currentStatuses") List<WebhookStatus> currentStatuses, 
    @Param("newStatus") WebhookStatus newStatus
  );


  @Query("""
    SELECT w
    FROM WebhookDelivery w
    JOIN FETCH w.payment p
    JOIN FETCH p.merchant m
    WHERE w.id = :id
  """)
  Optional<WebhookDelivery> findByIdWithPaymentAndMerchant(@Param("id") Long id);

}
