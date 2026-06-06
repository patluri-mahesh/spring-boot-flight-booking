package com.flights.booking;

import com.flights.booking.client.FlightServiceClient;
import com.flights.booking.dto.BookingRequest;
import com.flights.booking.dto.BookingResponse;
import com.flights.booking.dto.FlightResponse;
import com.flights.booking.entity.Booking;
import com.flights.booking.entity.BookingStatus;
import com.flights.booking.event.BookingEvent;
import com.flights.booking.exception.BookingNotFoundException;
import com.flights.booking.exception.SeatUnavailableException;
import com.flights.booking.repository.BookingRepository;
import com.flights.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private FlightServiceClient flightServiceClient;
    @Mock private KafkaTemplate<String, BookingEvent> kafkaTemplate;

    @InjectMocks private BookingService bookingService;

    private FlightResponse mockFlight;
    private BookingRequest bookingRequest;

    @BeforeEach
    void setUp() {
        mockFlight = new FlightResponse();
        mockFlight.setId(1L);
        mockFlight.setFlightNumber("AI-101");
        mockFlight.setAvailableSeats(50);
        mockFlight.setPricePerSeat(new BigDecimal("150.00"));

        bookingRequest = new BookingRequest();
        bookingRequest.setFlightId(1L);
        bookingRequest.setPassengerName("John Doe");
        bookingRequest.setPassengerEmail("john@example.com");
        bookingRequest.setSeatCount(2);
    }

    @Test
    void createBooking_Success() {
        when(flightServiceClient.getFlightById(1L)).thenReturn(mockFlight);
        when(flightServiceClient.checkAvailability(1L, 2)).thenReturn(true);
        doNothing().when(flightServiceClient).reserveSeats(1L, 2);

        Booking savedBooking = Booking.builder()
            .id(1L)
            .flightId(1L)
            .passengerName("John Doe")
            .passengerEmail("john@example.com")
            .seatCount(2)
            .totalAmount(new BigDecimal("300.00"))
            .status(BookingStatus.PENDING)
            .build();

        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        BookingResponse response = bookingService.createBooking(bookingRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("300.00");
        assertThat(response.getStatus()).isEqualTo(BookingStatus.PENDING);

        verify(flightServiceClient).reserveSeats(1L, 2);
        verify(bookingRepository).save(any(Booking.class));
        verify(kafkaTemplate).send(eq("booking-events"), anyString(), any(BookingEvent.class));
    }

    @Test
    void createBooking_SeatsUnavailable_ThrowsException() {
        when(flightServiceClient.getFlightById(1L)).thenReturn(mockFlight);
        when(flightServiceClient.checkAvailability(1L, 2)).thenReturn(false);

        assertThatThrownBy(() -> bookingService.createBooking(bookingRequest))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("Not enough seats");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void getBooking_NotFound_ThrowsException() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getBooking(999L))
            .isInstanceOf(BookingNotFoundException.class)
            .hasMessageContaining("999");
    }

    @Test
    void cancelBooking_Success() {
        Booking existing = Booking.builder()
            .id(1L).flightId(1L).seatCount(2)
            .status(BookingStatus.CONFIRMED).build();

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(existing));
        doNothing().when(flightServiceClient).releaseSeats(1L, 2);
        when(bookingRepository.save(any())).thenReturn(existing);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(null);

        BookingResponse response = bookingService.cancelBooking(1L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        verify(flightServiceClient).releaseSeats(1L, 2);
    }
}