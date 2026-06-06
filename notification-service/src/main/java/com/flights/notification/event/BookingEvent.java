package com.flights.notification.event;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class BookingEvent {
    private String eventId;
    private String eventType;
    private Long bookingId;
    private Long flightId;
    private String passengerEmail;
    private Integer seatCount;
    private BigDecimal totalAmount;
    private LocalDateTime occurredAt;
}