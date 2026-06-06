package com.flights.booking.service;

import com.flights.booking.client.FlightServiceClient;
import com.flights.booking.dto.*;
import com.flights.booking.entity.Booking;
import com.flights.booking.entity.BookingStatus;
import com.flights.booking.event.BookingEvent;
import com.flights.booking.exception.BookingNotFoundException;
import com.flights.booking.exception.SeatUnavailableException;
import com.flights.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightServiceClient flightServiceClient;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for flight: {}, passenger: {}", request.getFlightId(), request.getPassengerEmail());

        // 1. Check flight exists and has seats
        FlightResponse flight = flightServiceClient.getFlightById(request.getFlightId());
        Boolean available = flightServiceClient.checkAvailability(request.getFlightId(), request.getSeatCount());

        if (!available) {
            throw new SeatUnavailableException("Not enough seats available on flight: " + flight.getFlightNumber());
        }

        // 2. Calculate total amount
        BigDecimal totalAmount = flight.getPricePerSeat().multiply(BigDecimal.valueOf(request.getSeatCount()));

        // 3. Reserve seats in flight-service
        flightServiceClient.reserveSeats(request.getFlightId(), request.getSeatCount());

        // 4. Persist booking
        Booking booking = Booking.builder()
            .flightId(request.getFlightId())
            .passengerName(request.getPassengerName())
            .passengerEmail(request.getPassengerEmail())
            .seatCount(request.getSeatCount())
            .totalAmount(totalAmount)
            .status(BookingStatus.PENDING)
            .build();

        booking = bookingRepository.save(booking);

        // 5. Publish event to Kafka
        publishEvent(booking, "BOOKING_CREATED");

        log.info("Booking created successfully with id: {}", booking.getId());
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = findBookingById(bookingId);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking = bookingRepository.save(booking);
        publishEvent(booking, "BOOKING_CONFIRMED");
        log.info("Booking confirmed: {}", bookingId);
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = findBookingById(bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled: " + bookingId);
        }

        // Release seats back
        flightServiceClient.releaseSeats(booking.getFlightId(), booking.getSeatCount());

        booking.setStatus(BookingStatus.CANCELLED);
        booking = bookingRepository.save(booking);
        publishEvent(booking, "BOOKING_CANCELLED");

        log.info("Booking cancelled: {}", bookingId);
        return BookingResponse.from(booking);
    }

    public BookingResponse getBooking(Long bookingId) {
        return BookingResponse.from(findBookingById(bookingId));
    }

    public List<BookingResponse> getBookingsByEmail(String email) {
        return bookingRepository.findByPassengerEmail(email).stream()
            .map(BookingResponse::from)
            .collect(Collectors.toList());
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
            .map(BookingResponse::from)
            .collect(Collectors.toList());
    }

    private Booking findBookingById(Long id) {
        return bookingRepository.findById(id)
            .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + id));
    }

    private void publishEvent(Booking booking, String eventType) {
        BookingEvent event = BookingEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventType(eventType)
            .bookingId(booking.getId())
            .flightId(booking.getFlightId())
            .passengerEmail(booking.getPassengerEmail())
            .seatCount(booking.getSeatCount())
            .totalAmount(booking.getTotalAmount())
            .occurredAt(LocalDateTime.now())
            .build();

        kafkaTemplate.send("booking-events", booking.getId().toString(), event);
        log.info("Published event: {} for booking: {}", eventType, booking.getId());
    }
}