package com.flights.flight.service;

import com.flights.flight.dto.FlightRequest;
import com.flights.flight.dto.FlightResponse;
import com.flights.flight.entity.Flight;
import com.flights.flight.exception.FlightNotFoundException;
import com.flights.flight.exception.InsufficientSeatsException;
import com.flights.flight.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightResponse createFlight(FlightRequest request) {
        Flight flight = Flight.builder()
            .flightNumber(request.getFlightNumber())
            .origin(request.getOrigin())
            .destination(request.getDestination())
            .departureTime(request.getDepartureTime())
            .arrivalTime(request.getArrivalTime())
            .totalSeats(request.getTotalSeats())
            .availableSeats(request.getTotalSeats())
            .pricePerSeat(request.getPricePerSeat())
            .build();
        return FlightResponse.from(flightRepository.save(flight));
    }

    public FlightResponse getFlightById(Long id) {
        return FlightResponse.from(findById(id));
    }

    public List<FlightResponse> searchFlights(String origin, String destination,
                                               LocalDateTime date, Integer seats) {
        return flightRepository.searchAvailableFlights(origin, destination, date, seats)
            .stream().map(FlightResponse::from).collect(Collectors.toList());
    }

    public List<FlightResponse> getAllFlights() {
        return flightRepository.findAll().stream()
            .map(FlightResponse::from).collect(Collectors.toList());
    }

    public Boolean checkAvailability(Long flightId, Integer seatCount) {
        Flight flight = findById(flightId);
        return flight.getAvailableSeats() >= seatCount;
    }

    @Transactional
    public void reserveSeats(Long flightId, Integer seatCount) {
        Flight flight = findById(flightId);
        if (flight.getAvailableSeats() < seatCount) {
            throw new InsufficientSeatsException(
                "Only " + flight.getAvailableSeats() + " seats available");
        }
        flight.setAvailableSeats(flight.getAvailableSeats() - seatCount);
        flightRepository.save(flight);
        log.info("Reserved {} seats for flight {}. Remaining: {}",
            seatCount, flightId, flight.getAvailableSeats());
    }

    @Transactional
    public void releaseSeats(Long flightId, Integer seatCount) {
        Flight flight = findById(flightId);
        int newCount = Math.min(flight.getAvailableSeats() + seatCount, flight.getTotalSeats());
        flight.setAvailableSeats(newCount);
        flightRepository.save(flight);
        log.info("Released {} seats for flight {}. Available: {}", seatCount, flightId, newCount);
    }

    private Flight findById(Long id) {
        return flightRepository.findById(id)
            .orElseThrow(() -> new FlightNotFoundException("Flight not found with id: " + id));
    }
}