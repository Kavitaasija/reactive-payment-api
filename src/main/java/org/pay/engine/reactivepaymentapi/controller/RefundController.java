package org.pay.engine.reactivepaymentapi.controller;

import lombok.AllArgsConstructor;
import org.pay.engine.reactivepaymentapi.entity.Refund;
import org.pay.engine.reactivepaymentapi.exception.ResourceNotFoundException;
import org.pay.engine.reactivepaymentapi.service.RefundService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/payments")
public class RefundController {

  RefundService refundService;

  @PostMapping("/{id}/refunds")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public Mono<Refund> createRefund(@PathVariable("id") String paymentId, @RequestParam double amount) {
    return refundService.createRefund(paymentId, amount);
  }

  @GetMapping("/{paymentId}/refunds/{refundId}")
  public Mono<Refund> getRefund(@PathVariable String refundId) {
    return refundService.getRefund(refundId)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Refund not found: " + refundId)));
  }
}
