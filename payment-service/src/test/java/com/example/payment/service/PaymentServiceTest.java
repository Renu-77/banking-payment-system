package com.example.payment.service;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatus;
import com.example.payment.exception.InvalidPaymentException;
import com.example.payment.exception.InvalidPaymentStateException;
import com.example.payment.exception.PaymentNotFoundException;
import com.example.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final String KEY = "key-123";

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private final PaymentRequest request = new PaymentRequest(
            "1234567890", "0987654321", new BigDecimal("2500.50"), "INR", "Rent");

    private Payment newPayment() {
        return new Payment(KEY, "1234567890", "0987654321", new BigDecimal("2500.50"), "INR", "Rent");
    }

    // ---------- create ----------

    @Test
    void create_savesPendingPaymentAndMasksAccounts() {
        when(paymentRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentCreationResult result = paymentService.create(KEY, request);

        assertThat(result.created()).isTrue();
        assertThat(result.payment().status()).isEqualTo(PaymentStatus.PENDING);
        assertThat(result.payment().fromAccount()).isEqualTo("******7890");
        assertThat(result.payment().toAccount()).isEqualTo("******4321");
        assertThat(result.payment().amount()).isEqualByComparingTo("2500.50");
    }

    @Test
    void create_withSameKeyReturnsExistingPaymentWithoutSavingAgain() {
        when(paymentRepository.findByIdempotencyKey(KEY)).thenReturn(Optional.of(newPayment()));

        PaymentCreationResult result = paymentService.create(KEY, request);

        assertThat(result.created()).isFalse();
        verify(paymentRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejectsSameSourceAndDestination() {
        PaymentRequest sameAccount = new PaymentRequest(
                "1234567890", "1234567890", new BigDecimal("10.00"), "INR", null);

        assertThatThrownBy(() -> paymentService.create(KEY, sameAccount))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("must be different");

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void create_rejectsBlankIdempotencyKey() {
        assertThatThrownBy(() -> paymentService.create("  ", request))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("Idempotency-Key");

        verifyNoInteractions(paymentRepository);
    }

    // ---------- read ----------

    @Test
    void getById_returnsPayment() {
        UUID id = UUID.randomUUID();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(newPayment()));

        PaymentResponse response = paymentService.getById(id);

        assertThat(response.currency()).isEqualTo("INR");
    }

    @Test
    void getById_throwsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(paymentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.getById(id))
                .isInstanceOf(PaymentNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

//    @Test
//    void getAll_withoutStatusReturnsEverything() {
//        when(paymentRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(newPayment()));
//
//        assertThat(paymentService.getAll(null)).hasSize(1);
//    }
//
//    @Test
//    void getAll_withStatusFilters() {
//        when(paymentRepository.findByStatusOrderByCreatedAtDesc(PaymentStatus.COMPLETED))
//                .thenReturn(List.of());
//
//        assertThat(paymentService.getAll(PaymentStatus.COMPLETED)).isEmpty();
//    }

    // ---------- update ----------

    @Test
    void update_changesAmountAndDescriptionWhenPending() {
        UUID id = UUID.randomUUID();
        Payment existing = newPayment();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(existing));

        PaymentResponse response = paymentService.update(
                id, new PaymentUpdateRequest(new BigDecimal("3000.00"), "Rent + maintenance"));

        assertThat(response.amount()).isEqualByComparingTo("3000.00");
        assertThat(response.description()).isEqualTo("Rent + maintenance");
    }

    @Test
    void update_isRejectedOnceCompleted() {
        UUID id = UUID.randomUUID();
        Payment existing = newPayment();
        existing.markCompleted();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> paymentService.update(
                id, new PaymentUpdateRequest(new BigDecimal("1.00"), "x")))
                .isInstanceOf(InvalidPaymentStateException.class)
                .hasMessageContaining("COMPLETED");

        assertThat(existing.getAmount()).isEqualByComparingTo("2500.50");
    }

    // ---------- cancel ----------

    @Test
    void cancel_marksPendingPaymentAsCancelled() {
        UUID id = UUID.randomUUID();
        Payment existing = newPayment();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(existing));

        paymentService.cancel(id);

        assertThat(existing.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
        verify(paymentRepository, never()).delete(any());
    }

    @Test
    void cancel_isIdempotentWhenAlreadyCancelled() {
        UUID id = UUID.randomUUID();
        Payment existing = newPayment();
        existing.cancel();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThatCode(() -> paymentService.cancel(id)).doesNotThrowAnyException();
        assertThat(existing.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
    }

    @Test
    void cancel_isRejectedOnceCompleted() {
        UUID id = UUID.randomUUID();
        Payment existing = newPayment();
        existing.markCompleted();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> paymentService.cancel(id))
                .isInstanceOf(InvalidPaymentStateException.class);

        assertThat(existing.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
    }

    @Test
    void cancel_throwsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(paymentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.cancel(id))
                .isInstanceOf(PaymentNotFoundException.class);
    }
}
