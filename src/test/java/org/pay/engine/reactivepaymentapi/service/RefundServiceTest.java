package org.pay.engine.reactivepaymentapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pay.engine.reactivepaymentapi.entity.Payment;
import org.pay.engine.reactivepaymentapi.entity.Refund;
import org.pay.engine.reactivepaymentapi.exception.InvalidRefundAmountException;
import org.pay.engine.reactivepaymentapi.exception.ResourceNotFoundException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private RefundService refundService;

    private ConcurrentHashMap<String, Refund> refundStore;

    @BeforeEach
    void setUp() throws Exception {
        // Access the private refundStore field using reflection
        Field refundStoreField = RefundService.class.getDeclaredField("refundStore");
        refundStoreField.setAccessible(true);
        refundStore = (ConcurrentHashMap<String, Refund>) refundStoreField.get(refundService);
        refundStore.clear();
    }

    @Test
    void createRefund_ShouldCreateRefundSuccessfully() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 50.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        Payment updatedPayment = new Payment();
        updatedPayment.setId(paymentId);
        updatedPayment.setAmount(100.0);
        updatedPayment.setCurrency("USD");
        updatedPayment.setStatus("CAPTURED");
        updatedPayment.setCapturedAmount(50.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentService.updatePayment(any(Payment.class))).thenReturn(Mono.just(updatedPayment));

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .assertNext(refund -> {
                    assertThat(refund.getId()).isNotNull();
                    assertThat(refund.getPaymentId()).isEqualTo(paymentId);
                    assertThat(refund.getAmount()).isEqualTo(refundAmount);
                    assertThat(refund.getStatus()).isEqualTo("INITIATED");
                })
                .verifyComplete();

        verify(paymentService, times(1)).getPayment(paymentId);
        verify(paymentService, times(1)).updatePayment(any(Payment.class));
    }

    @Test
    void createRefund_ShouldFailWhenPaymentNotFound() {
        // Arrange
        String paymentId = "non-existent-id";
        double refundAmount = 50.0;

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .expectErrorMatches(throwable -> 
                    throwable instanceof ResourceNotFoundException &&
                    throwable.getMessage().equals("Payment not found: " + paymentId))
                .verify();

        verify(paymentService, times(1)).getPayment(paymentId);
        verify(paymentService, never()).updatePayment(any(Payment.class));
    }

    @Test
    void createRefund_ShouldFailWhenRefundAmountExceedsCapturedAmount() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 150.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .expectErrorMatches(throwable -> 
                    throwable instanceof InvalidRefundAmountException &&
                    throwable.getMessage().equals("Refund amount exceeds captured amount."))
                .verify();

        verify(paymentService, times(1)).getPayment(paymentId);
        verify(paymentService, never()).updatePayment(any(Payment.class));
    }

    @Test
    void createRefund_ShouldUpdatePaymentCapturedAmount() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 30.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentService.updatePayment(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            return Mono.just(payment);
        });

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .assertNext(refund -> {
                    assertThat(refund.getAmount()).isEqualTo(refundAmount);
                })
                .verifyComplete();

        verify(paymentService, times(1)).updatePayment(argThat(payment -> 
            payment.getCapturedAmount() == 70.0
        ));
    }

    @Test
    void createRefund_ShouldAllowFullRefund() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 100.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentService.updatePayment(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            return Mono.just(payment);
        });

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .assertNext(refund -> {
                    assertThat(refund.getAmount()).isEqualTo(refundAmount);
                    assertThat(refund.getStatus()).isEqualTo("INITIATED");
                })
                .verifyComplete();

        verify(paymentService, times(1)).updatePayment(argThat(payment -> 
            payment.getCapturedAmount() == 0.0
        ));
    }

    @Test
    void createRefund_ShouldStoreRefundInStore() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 50.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentService.updatePayment(any(Payment.class))).thenReturn(Mono.just(existingPayment));

        // Act
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .assertNext(refund -> {
                    // Verify the refund is stored in the store
                    assertThat(refundStore.containsKey(refund.getId())).isTrue();
                    Refund storedRefund = refundStore.get(refund.getId());
                    assertThat(storedRefund).isNotNull();
                    assertThat(storedRefund.getPaymentId()).isEqualTo(paymentId);
                    assertThat(storedRefund.getAmount()).isEqualTo(refundAmount);
                })
                .verifyComplete();
    }

    @Test
    void getRefund_ShouldReturnRefundWhenExists() {
        // Arrange
        String refundId = "test-refund-id";
        Refund existingRefund = new Refund(refundId, "payment-id", 50.0, "INITIATED");
        refundStore.put(refundId, existingRefund);

        // Act & Assert
        StepVerifier.create(refundService.getRefund(refundId))
                .assertNext(refund -> {
                    assertThat(refund.getId()).isEqualTo(refundId);
                    assertThat(refund.getPaymentId()).isEqualTo("payment-id");
                    assertThat(refund.getAmount()).isEqualTo(50.0);
                    assertThat(refund.getStatus()).isEqualTo("INITIATED");
                })
                .verifyComplete();
    }

    @Test
    void getRefund_ShouldReturnEmptyWhenNotFound() {
        // Arrange
        String refundId = "non-existent-id";

        // Act & Assert
        StepVerifier.create(refundService.getRefund(refundId))
                .verifyComplete();
    }

    @Test
    void createRefund_ShouldAllowPartialRefund() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = 25.5;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentService.updatePayment(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            return Mono.just(payment);
        });

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .assertNext(refund -> {
                    assertThat(refund.getAmount()).isEqualTo(refundAmount);
                    assertThat(refund.getStatus()).isEqualTo("INITIATED");
                })
                .verifyComplete();

        verify(paymentService, times(1)).updatePayment(argThat(payment -> 
            payment.getCapturedAmount() == 74.5
        ));
    }

    @Test
    void createRefund_ShouldFailWhenRefundAmountIsNegative() {
        // Arrange
        String paymentId = "test-payment-id";
        double refundAmount = -10.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(100.0);

        when(paymentService.getPayment(paymentId)).thenReturn(Mono.just(existingPayment));

        // Act & Assert
        StepVerifier.create(refundService.createRefund(paymentId, refundAmount))
                .expectErrorMatches(throwable -> 
                    throwable instanceof InvalidRefundAmountException)
                .verify();

        verify(paymentService, times(1)).getPayment(paymentId);
        verify(paymentService, never()).updatePayment(any(Payment.class));
    }
}

