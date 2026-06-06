package com.flights.flight.dto;

import com.flights.flight.entity.Flight;
import com.flights.flight.entity.FlightStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class FlightResponse {
    private Long id;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Integer totalSeats;
    private Integer availableSeats;
    private BigDecimal pricePerSeat;
    private FlightStatus status;

    public static FlightResponse from(Flight flight) {
        return FlightResponse.builder()
            .id(flight.getId())
            .flightNumber(flight.getFlightNumber())
            .origin(flight.getOrigin())
            .destination(flight.getDestination())
            .departureTime(flight.getDepartureTime())
            .arrivalTime(flight.getArrivalTime())
            .totalSeats(flight.getTotalSeats())
            .availableSeats(flight.getAvailableSeats())
            .pricePerSeat(flight.getPricePerSeat())
            .status(flight.getStatus())
            .build();
    }
}