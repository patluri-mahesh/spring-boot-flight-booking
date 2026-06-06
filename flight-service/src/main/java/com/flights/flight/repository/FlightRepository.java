package com.flights.flight.repository;

import com.flights.flight.entity.Flight;
import com.flights.flight.entity.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumber(String flightNumber);

    @Query("SELECT f FROM Flight f WHERE f.origin = :origin AND f.destination = :destination " +
           "AND DATE(f.departureTime) = DATE(:date) AND f.availableSeats >= :seats " +
           "AND f.status = 'SCHEDULED'")
    List<Flight> searchAvailableFlights(
        @Param("origin") String origin,
        @Param("destination") String destination,
        @Param("date") LocalDateTime date,
        @Param("seats") Integer seats);

    List<Flight> findByStatus(FlightStatus status);
}