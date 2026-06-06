package com.flights.booking.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FlightResponse {
    private Long id;
    private String flightNumber;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private Integer availableSeats;
    private BigDecimal pricePerSeat;
}