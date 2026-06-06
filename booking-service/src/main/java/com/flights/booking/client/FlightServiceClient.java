package com.flights.booking.client;

import com.flights.booking.dto.FlightResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "flight-service", fallback = FlightServiceClientFallback.class)
public interface FlightServiceClient {

    @GetMapping("/api/flights/{id}")
    FlightResponse getFlightById(@PathVariable Long id);

    @GetMapping("/api/flights/{id}/availability")
    Boolean checkAvailability(@PathVariable Long id, @RequestParam Integer seatCount);

    @PutMapping("/api/flights/{id}/reserve")
    void reserveSeats(@PathVariable Long id, @RequestParam Integer seatCount);

    @PutMapping("/api/flights/{id}/release")
    void releaseSeats(@PathVariable Long id, @RequestParam Integer seatCount);
}