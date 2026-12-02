package com.devcore.chronova.payment.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devcore.chronova.payment.enums.PaymentStatus;
import com.devcore.chronova.payment.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

  Optional<Payment> findByMerchantIdAndIdempotencyKey(Long id, String idempotenctKey);

  Optional<Payment> findByPublicIdAndMerchantId(String publicId, Long id);

  Optional<Payment> findByPublicId(String publicId);

  @Modifying(clearAutomatically = true)
  @Query("""
    UPDATE Payment payment
      SET payment.status = :newStatus, 
        payment.paidAt = :now,
        payment.cardLast4 = :cardLast4
      WHERE payment.id = :id AND payment.status = :expectedStatus AND payment.expiresAt > :now
  """)
  int markSucceeded(
    @Param("id") Long id, 
    @Param("now") Instant now,
    @Param("cardLast4") String cardLast4, 
    @Param("expectedStatus") PaymentStatus expectedStatus, 
    @Param("newStatus") PaymentStatus newStatus
  );


  @Modifying(clearAutomatically = true)
  @Query("""
    UPDATE Payment payment SET payment.status = :newStatus
    WHERE payment.id = :id AND payment.status = :expectedStatus AND payment.expiresAt <= :now
  """)
  int markExpired(
    @Param("id") Long id, 
    @Param("now") Instant now,
    @Param("expectedStatus") PaymentStatus expectedStatus, 
    @Param("newStatus") PaymentStatus newStatus
  );


  @Query("""
    SELECT payment.id FROM Payment payment
      WHERE payment.status = :status
        AND payment.expiresAt <= :now
    ORDER BY payment.expiresAt
  """)
  List<Long> findIdsToExpire(@Param("status") PaymentStatus status, @Param("now") Instant now, Pageable pageable);
}
