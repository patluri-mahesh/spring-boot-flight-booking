package com.flights.payment.event;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentEvent {
    private String eventId;
    private String eventType;
    private Long bookingId;
    private Long paymentId;
    private BigDecimal amount;
    private String transactionId;
    private LocalDateTime occurredAt;
}