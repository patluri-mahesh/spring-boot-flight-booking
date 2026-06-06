package com.flights.booking.client;

import com.flights.booking.dto.FlightResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FlightServiceClientFallback implements FlightServiceClient {

    @Override
    public FlightResponse getFlightById(Long id) {
        log.error("Flight service unavailable - getFlightById fallback for id: {}", id);
        throw new RuntimeException("Flight service is currently unavailable. Please try again later.");
    }

    @Override
    public Boolean checkAvailability(Long id, Integer seatCount) {
        log.error("Flight service unavailable - checkAvailability fallback");
        throw new RuntimeException("Cannot check availability. Flight service is currently unavailable.");
    }

    @Override
    public void reserveSeats(Long id, Integer seatCount) {
        log.error("Flight service unavailable - reserveSeats fallback");
        throw new RuntimeException("Cannot reserve seats. Flight service is currently unavailable.");
    }

    @Override
    public void releaseSeats(Long id, Integer seatCount) {
        log.error("Flight service unavailable - releaseSeats fallback");
    }
}