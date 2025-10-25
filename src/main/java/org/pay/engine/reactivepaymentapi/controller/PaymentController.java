package org.pay.engine.reactivepaymentapi.controller;

import org.pay.engine.reactivepaymentapi.entity.Payment;
import org.pay.engine.reactivepaymentapi.entity.Refund;
import org.pay.engine.reactivepaymentapi.exception.ResourceNotFoundException;
import org.pay.engine.reactivepaymentapi.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

  private final PaymentService paymentService;

  public PaymentController(PaymentService paymentService) {
    this.paymentService = paymentService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<Payment> createPayment(@RequestBody Payment payment) {
    return paymentService.createPayment(payment);
  }

  @GetMapping("/{id}")
  public Mono<Payment> getPayment(@PathVariable String id) {
    return paymentService.getPayment(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Payment not found: " + id)));
  }

  @PostMapping("/{id}/capture")
  public Mono<Payment> capturePayment(@PathVariable String id, @RequestParam double amount) {
    return paymentService.capturePayment(id, amount)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Payment not found: " + id)));
  }

}