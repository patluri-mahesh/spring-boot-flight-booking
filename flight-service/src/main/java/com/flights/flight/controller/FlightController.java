package com.flights.flight.controller;

import com.flights.flight.dto.FlightRequest;
import com.flights.flight.dto.FlightResponse;
import com.flights.flight.service.FlightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    public ResponseEntity<FlightResponse> createFlight(@Valid @RequestBody FlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flightService.createFlight(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightResponse> getFlightById(@PathVariable Long id) {
        return ResponseEntity.ok(flightService.getFlightById(id));
    }

    @GetMapping
    public ResponseEntity<List<FlightResponse>> getAllFlights() {
        return ResponseEntity.ok(flightService.getAllFlights());
    }

    @GetMapping("/search")
    public ResponseEntity<List<FlightResponse>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @RequestParam(defaultValue = "1") Integer seats) {
        return ResponseEntity.ok(flightService.searchFlights(origin, destination, date, seats));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long id, @RequestParam Integer seatCount) {
        return ResponseEntity.ok(flightService.checkAvailability(id, seatCount));
    }

    @PutMapping("/{id}/reserve")
    public ResponseEntity<Void> reserveSeats(
            @PathVariable Long id, @RequestParam Integer seatCount) {
        flightService.reserveSeats(id, seatCount);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/release")
    public ResponseEntity<Void> releaseSeats(
            @PathVariable Long id, @RequestParam Integer seatCount) {
        flightService.releaseSeats(id, seatCount);
        return ResponseEntity.ok().build();
    }
}