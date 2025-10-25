package org.pay.engine.reactivepaymentapi.service;

import lombok.AllArgsConstructor;
import org.pay.engine.reactivepaymentapi.entity.Payment;
import org.pay.engine.reactivepaymentapi.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@AllArgsConstructor
@Service
public class PaymentService {

  private final PaymentRepository paymentRepository;

  public Mono<Payment> createPayment(Payment payment) {
    return Mono.just(payment)
        .map(p -> {
          String id = UUID.randomUUID().toString();
          p.setId(id);
          p.setStatus("CREATED");
          p.setCapturedAmount(0.0);
          System.out.println("Payment Created: " + id);
          return p;
        })
        .flatMap(paymentRepository::save);
  }

  public Mono<Payment> updatePayment(Payment payment) {
    payment.withIsNew(false); // Mark as existing entity for update
    return paymentRepository.save(payment);
  }

  public Mono<Payment> getPayment(String paymentId) {
    return paymentRepository.findById(paymentId);
  }

  public Mono<Payment> capturePayment(String paymentId, double captureAmount) {
    return getPayment(paymentId)
        .flatMap(payment -> {
          if ("CREATED".equals(payment.getStatus())) {
            payment.setCapturedAmount(captureAmount);
            payment.setStatus("CAPTURED");
            payment.withIsNew(false); // Mark as existing entity for update
            System.out.println("Payment Captured: " + paymentId + " for " + captureAmount);
            return paymentRepository.save(payment);
          } else {
            return Mono.error(new IllegalArgumentException("Payment is not in CREATED state."));
          }
        });
  }

}