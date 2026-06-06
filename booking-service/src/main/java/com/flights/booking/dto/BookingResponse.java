package com.flights.booking.dto;

import com.flights.booking.entity.Booking;
import com.flights.booking.entity.BookingStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private Long flightId;
    private String passengerName;
    private String passengerEmail;
    private Integer seatCount;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;

    public static BookingResponse from(Booking booking) {
        return BookingResponse.builder()
            .id(booking.getId())
            .flightId(booking.getFlightId())
            .passengerName(booking.getPassengerName())
            .passengerEmail(booking.getPassengerEmail())
            .seatCount(booking.getSeatCount())
            .totalAmount(booking.getTotalAmount())
            .status(booking.getStatus())
            .createdAt(booking.getCreatedAt())
            .build();
    }
}