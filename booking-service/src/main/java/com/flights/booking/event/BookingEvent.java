package com.flights.booking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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