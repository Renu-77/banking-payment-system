package com.example.payment.dto;

import com.example.payment.entity.PaymentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentSearchRequest {

    private PaymentStatus status;

    @PositiveOrZero
    private int page = 0;

    @Min(1)
    @Max(100)
    private int size = 1;

    private String sortBy = "createdAt";

    private String sortDirection = "desc";

    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must contain 3 uppercase letters")
    private String currency;

    @PositiveOrZero
    private BigDecimal minAmount;

    @PositiveOrZero
    private BigDecimal maxAmount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;
}
