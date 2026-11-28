package com.devcore.chronova.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.payment.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

  Optional<Payment> findByMerchantIdAndIdempotencyKey(Long id, String idempotenctKey);

  Optional<Payment> findByPublicIdAndMerchantId(String publicId, Long id);

}
