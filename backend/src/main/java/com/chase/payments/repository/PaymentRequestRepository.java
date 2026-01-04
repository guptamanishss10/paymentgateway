package com.chase.payments.repository;

import com.chase.payments.entity.PaymentRequest;
import com.chase.payments.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Payment Request Repository
 */
@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {
    Optional<PaymentRequest> findByReferenceId(String referenceId);
    List<PaymentRequest> findByUser(User user);
    List<PaymentRequest> findByUserOrderByCreatedAtDesc(User user);
    List<PaymentRequest> findByStatus(PaymentRequest.PaymentStatus status);
}

