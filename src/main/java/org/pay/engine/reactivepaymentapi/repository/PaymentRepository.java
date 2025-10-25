package org.pay.engine.reactivepaymentapi.repository;


import org.pay.engine.reactivepaymentapi.entity.Payment;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Reactive Repository for Payment operations.
 * Extends ReactiveCrudRepository to get basic CRUD methods for Mono/Flux.
 *
 * Parameters:
 * 1. Payment: The domain type (entity) to handle.
 * 2. String: The type of the Payment's ID field (String in this case).
 */
@Repository
public interface PaymentRepository extends ReactiveCrudRepository<Payment, String> {
  // You can define custom reactive query methods here if needed,
  // but the basic payment API operations rely on standard CRUD methods.

  // Example custom query (optional):
  // Flux<Payment> findByStatus(String status);
}