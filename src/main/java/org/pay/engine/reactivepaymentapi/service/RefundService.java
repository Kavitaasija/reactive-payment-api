package org.pay.engine.reactivepaymentapi.service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AllArgsConstructor;
import org.pay.engine.reactivepaymentapi.entity.Refund;
import org.pay.engine.reactivepaymentapi.exception.InvalidRefundAmountException;
import org.pay.engine.reactivepaymentapi.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
public class RefundService {

  PaymentService paymentService;
  private final ConcurrentHashMap<String, Refund> refundStore = new ConcurrentHashMap<>();

  // 4. POST refund
  public Mono<Refund> createRefund(String paymentId, double refundAmount) {
    return paymentService.getPayment(paymentId)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Payment not found: " + paymentId)))
        .flatMap(payment -> {
          if (payment.getCapturedAmount() >= refundAmount) {
            String refundId = UUID.randomUUID().toString();
            Refund refund = new Refund(refundId, paymentId, refundAmount, "INITIATED");
            refundStore.put(refundId, refund);
            payment.setCapturedAmount(payment.getCapturedAmount() - refundAmount);
            return paymentService.updatePayment(payment)
                .thenReturn(refund);
          } else {
            return Mono.error(new InvalidRefundAmountException("Refund amount exceeds captured amount."));
          }
        });
  }

  // 5. GET refund
  public Mono<Refund> getRefund(String refundId) {
    return Mono.justOrEmpty(refundStore.get(refundId));
  }
}
