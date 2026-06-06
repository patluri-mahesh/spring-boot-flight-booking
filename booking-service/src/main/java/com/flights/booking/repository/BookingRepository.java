package com.flights.booking.repository;

import com.flights.booking.entity.Booking;
import com.flights.booking.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByPassengerEmail(String email);
    List<Booking> findByFlightId(Long flightId);
    List<Booking> findByStatus(BookingStatus status);
}