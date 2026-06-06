package com.flights.payment.dto;

import com.flights.payment.entity.Payment;
import com.flights.payment.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class PaymentResponse {
    private Long id;
    private Long bookingId;
    private BigDecimal amount;
    private PaymentStatus status;
    private String transactionId;
    private LocalDateTime createdAt;

    public static PaymentResponse from(Payment payment) {
        return PaymentResponse.builder()
            .id(payment.getId()).bookingId(payment.getBookingId())
            .amount(payment.getAmount()).status(payment.getStatus())
            .transactionId(payment.getTransactionId())
            .createdAt(payment.getCreatedAt()).build();
    }
}