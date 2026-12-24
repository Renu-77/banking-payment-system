package com.example.payment.service;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentSearchRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatus;
import com.example.payment.exception.*;
import com.example.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 64;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "amount", "updatedAt");

    private final PaymentRepository paymentRepository;

    // Constructor injection: no @Autowired needed, easy to unit test.
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentCreationResult create(String idempotencyKey, PaymentRequest request) {
        validateIdempotencyKey(idempotencyKey);

        if (request.fromAccount().equals(request.toAccount())) {
            throw new InvalidPaymentException("Source and destination accounts must be different");
        }

        // Same key seen before: return the original payment instead of paying twice.
        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Idempotent replay for paymentId={}", existing.get().getId());
            return new PaymentCreationResult(PaymentResponse.from(existing.get()), false);
        }

        Payment saved = paymentRepository.saveAndFlush(new Payment(
                idempotencyKey,
                request.fromAccount(),
                request.toAccount(),
                request.amount(),
                request.currency(),
                request.description()));

        // Never log full account numbers.
        log.info("Created payment id={}, amount={} {}, status={}",
                saved.getId(), saved.getAmount(), saved.getCurrency(), saved.getStatus());
        return new PaymentCreationResult(PaymentResponse.from(saved), true);
    }

    public PaymentResponse getById(UUID id) {
        return PaymentResponse.from(findOrThrow(id));
    }

    public Page<PaymentResponse> getAll(PaymentSearchRequest paymentSearchRequest) {
        validateSortByParameter(paymentSearchRequest.getSortBy());
        Sort sort = Sort.by(validateSortDirection(paymentSearchRequest.getSortDirection()), paymentSearchRequest.getSortBy()).and(Sort.by(Sort.Direction.ASC, "id"));
        Pageable pageable = PageRequest.of(paymentSearchRequest.getPage(), paymentSearchRequest.getSize(), sort);
        Page<Payment> payments = (paymentSearchRequest.getStatus() == null)
                ? paymentRepository.findAll(pageable)
                : paymentRepository.findByStatus(paymentSearchRequest.getStatus(), pageable);

        return payments.map(PaymentResponse::from);
    }

    @Transactional
    public PaymentResponse update(UUID id, PaymentUpdateRequest request) {
        Payment payment = findOrThrow(id);
        requirePending(payment, "updated");

        payment.updateDetails(request.amount(), request.description());
        // No save() needed: the entity is managed, so the transaction flushes the change on commit.
        log.info("Updated payment id={}", id);
        return PaymentResponse.from(payment);
    }

    /**
     * Payments are never physically deleted in banking (audit trail), so DELETE cancels.
     * Cancelling an already cancelled payment is a no-op, which keeps DELETE idempotent.
     */
    @Transactional
    public void cancel(UUID id) {
        Payment payment = findOrThrow(id);
        if (payment.getStatus() == PaymentStatus.CANCELLED) {
            return;
        }
        requirePending(payment, "cancelled");

        payment.cancel();
        log.info("Cancelled payment id={}", id);
    }

    private Sort.Direction validateSortDirection(String sortDirection) {
    try{
            return Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException e){
            throw new InvalidSortParameterException("Invalid sortDirection parameter. Allowed values: asc, desc");
        }
    }

    private Payment findOrThrow(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    private void requirePending(Payment payment, String action) {
        if (!payment.isPending()) {
            throw new InvalidPaymentStateException(
                    "Payment cannot be " + action + " because its status is " + payment.getStatus());
        }
    }

    private void validateSortByParameter(String sortBy) {
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidSortParameterException("Invalid sortBy parameter. Allowed fields: " + ALLOWED_SORT_FIELDS);
        }
    }

    private void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > MAX_IDEMPOTENCY_KEY_LENGTH) {
            throw new InvalidPaymentException(
                    "Idempotency-Key header must be between 1 and " + MAX_IDEMPOTENCY_KEY_LENGTH + " characters");
        }
    }
}
