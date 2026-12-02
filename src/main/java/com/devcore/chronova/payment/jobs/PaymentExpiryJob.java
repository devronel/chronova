package com.devcore.chronova.payment.jobs;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.repository.PaymentRepository;
import com.devcore.chronova.payment.service.PaymentService;

@Component
public class PaymentExpiryJob {

  private static final Logger log = LoggerFactory.getLogger(PaymentExpiryJob.class);

  private final PaymentService paymentService;
  private final PaymentRepository paymentRepository;

  public PaymentExpiryJob(PaymentService paymentService, PaymentRepository paymentRepository){
    this.paymentService = paymentService;
    this.paymentRepository = paymentRepository;
  }

  @Scheduled(fixedDelay = 30_000)
  public void expirePayments(){
    System.out.println("Payment Expire worker is busy.");
    List<Long> paymentIds = paymentRepository.findIdsToExpire(
      PaymentStatus.PENDING, 
      Instant.now(), 
      PageRequest.of(0, 50)
    );

    for (Long paymentId : paymentIds) {
      try {
        paymentService.expire(paymentId);
      } catch (Exception e) {
        log.error("Failed to expire payment {}", paymentId, e); 
      }
    }

  }


}
