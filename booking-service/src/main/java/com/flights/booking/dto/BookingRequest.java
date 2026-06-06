package com.flights.booking.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    @NotBlank(message = "Passenger email is required")
    @Email(message = "Invalid email format")
    private String passengerEmail;

    @NotNull(message = "Seat count is required")
    @Min(value = 1, message = "At least 1 seat required")
    @Max(value = 9, message = "Maximum 9 seats per booking")
    private Integer seatCount;
}