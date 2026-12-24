package com.example.payment.controller;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentSearchRequest;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.PaymentStatus;
import com.example.payment.service.PaymentCreationResult;
import com.example.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody PaymentRequest request) {

        PaymentCreationResult result = paymentService.create(idempotencyKey, request);

        if (!result.created()) {
            return ResponseEntity.ok(result.payment()); // 200: replay of an earlier request
        }
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(result.payment().id())
                .toUri();
        return ResponseEntity.created(location).body(result.payment()); // 201 + Location header
    }

    @GetMapping("/{id}")
    public PaymentResponse getById(@PathVariable UUID id) {
        return paymentService.getById(id); // 200
    }

    @GetMapping
    public Page<PaymentResponse> getAll(@Valid @ModelAttribute PaymentSearchRequest paymentSearchRequest) {
        return paymentService.getAll(paymentSearchRequest);
    }

    @PutMapping("/{id}")
    public PaymentResponse update(@PathVariable UUID id, @Valid @RequestBody PaymentUpdateRequest request) {
        return paymentService.update(id, request); // 200
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        paymentService.cancel(id);
        return ResponseEntity.noContent().build(); // 204
    }
}
