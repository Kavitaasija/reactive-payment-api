package org.pay.engine.reactivepaymentapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pay.engine.reactivepaymentapi.entity.Payment;
import org.pay.engine.reactivepaymentapi.repository.PaymentRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment testPayment;

    @BeforeEach
    void setUp() {
        testPayment = new Payment();
        testPayment.setAmount(100.0);
        testPayment.setCurrency("USD");
    }

    @Test
    void createPayment_ShouldCreatePaymentSuccessfully() {
        // Arrange
        Payment savedPayment = new Payment();
        savedPayment.setId("test-payment-id");
        savedPayment.setAmount(100.0);
        savedPayment.setCurrency("USD");
        savedPayment.setStatus("CREATED");
        savedPayment.setCapturedAmount(0.0);

        when(paymentRepository.save(any(Payment.class))).thenReturn(Mono.just(savedPayment));

        // Act & Assert
        StepVerifier.create(paymentService.createPayment(testPayment))
                .assertNext(payment -> {
                    assertThat(payment.getId()).isNotNull();
                    assertThat(payment.getStatus()).isEqualTo("CREATED");
                    assertThat(payment.getCapturedAmount()).isEqualTo(0.0);
                    assertThat(payment.getAmount()).isEqualTo(100.0);
                    assertThat(payment.getCurrency()).isEqualTo("USD");
                })
                .verifyComplete();

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void getPayment_ShouldReturnPaymentWhenExists() {
        // Arrange
        String paymentId = "test-payment-id";
        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CREATED");

        when(paymentRepository.findById(paymentId)).thenReturn(Mono.just(existingPayment));

        // Act & Assert
        StepVerifier.create(paymentService.getPayment(paymentId))
                .assertNext(payment -> {
                    assertThat(payment.getId()).isEqualTo(paymentId);
                    assertThat(payment.getAmount()).isEqualTo(100.0);
                    assertThat(payment.getCurrency()).isEqualTo("USD");
                })
                .verifyComplete();

        verify(paymentRepository, times(1)).findById(paymentId);
    }

    @Test
    void getPayment_ShouldReturnEmptyWhenNotFound() {
        // Arrange
        String paymentId = "non-existent-id";
        when(paymentRepository.findById(paymentId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(paymentService.getPayment(paymentId))
                .verifyComplete();

        verify(paymentRepository, times(1)).findById(paymentId);
    }

    @Test
    void updatePayment_ShouldUpdatePaymentSuccessfully() {
        // Arrange
        Payment existingPayment = new Payment();
        existingPayment.setId("test-payment-id");
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED");
        existingPayment.setCapturedAmount(50.0);
        existingPayment.withIsNew(false);

        when(paymentRepository.save(any(Payment.class))).thenReturn(Mono.just(existingPayment));

        // Act & Assert
        StepVerifier.create(paymentService.updatePayment(existingPayment))
                .assertNext(payment -> {
                    assertThat(payment.getId()).isEqualTo("test-payment-id");
                    assertThat(payment.getStatus()).isEqualTo("CAPTURED");
                    assertThat(payment.getCapturedAmount()).isEqualTo(50.0);
                    assertThat(payment.isNew()).isFalse();
                })
                .verifyComplete();

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void capturePayment_ShouldCapturePaymentSuccessfully() {
        // Arrange
        String paymentId = "test-payment-id";
        double captureAmount = 50.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CREATED");
        existingPayment.setCapturedAmount(0.0);

        Payment capturedPayment = new Payment();
        capturedPayment.setId(paymentId);
        capturedPayment.setAmount(100.0);
        capturedPayment.setCurrency("USD");
        capturedPayment.setStatus("CAPTURED");
        capturedPayment.setCapturedAmount(captureAmount);

        when(paymentRepository.findById(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(Mono.just(capturedPayment));

        // Act & Assert
        StepVerifier.create(paymentService.capturePayment(paymentId, captureAmount))
                .assertNext(payment -> {
                    assertThat(payment.getStatus()).isEqualTo("CAPTURED");
                    assertThat(payment.getCapturedAmount()).isEqualTo(captureAmount);
                })
                .verifyComplete();

        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void capturePayment_ShouldFailWhenPaymentNotInCreatedState() {
        // Arrange
        String paymentId = "test-payment-id";
        double captureAmount = 50.0;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CAPTURED"); // Already captured
        existingPayment.setCapturedAmount(100.0);

        when(paymentRepository.findById(paymentId)).thenReturn(Mono.just(existingPayment));

        // Act & Assert
        StepVerifier.create(paymentService.capturePayment(paymentId, captureAmount))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals("Payment is not in CREATED state."))
                .verify();

        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void capturePayment_ShouldFailWhenPaymentNotFound() {
        // Arrange
        String paymentId = "non-existent-id";
        double captureAmount = 50.0;

        when(paymentRepository.findById(paymentId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(paymentService.capturePayment(paymentId, captureAmount))
                .verifyComplete();

        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void capturePayment_ShouldUpdateCapturedAmountCorrectly() {
        // Arrange
        String paymentId = "test-payment-id";
        double captureAmount = 75.5;

        Payment existingPayment = new Payment();
        existingPayment.setId(paymentId);
        existingPayment.setAmount(100.0);
        existingPayment.setCurrency("USD");
        existingPayment.setStatus("CREATED");
        existingPayment.setCapturedAmount(0.0);

        when(paymentRepository.findById(paymentId)).thenReturn(Mono.just(existingPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            return Mono.just(payment);
        });

        // Act & Assert
        StepVerifier.create(paymentService.capturePayment(paymentId, captureAmount))
                .assertNext(payment -> {
                    assertThat(payment.getCapturedAmount()).isEqualTo(captureAmount);
                    assertThat(payment.getStatus()).isEqualTo("CAPTURED");
                })
                .verifyComplete();

        verify(paymentRepository, times(1)).findById(paymentId);
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }
}

