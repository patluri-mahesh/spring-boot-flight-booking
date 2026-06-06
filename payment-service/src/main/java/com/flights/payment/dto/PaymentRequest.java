package com.flights.payment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotNull private Long bookingId;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotBlank private String cardNumber;
    @NotBlank private String cardHolderName;
    @NotBlank private String expiryMonth;
    @NotBlank private String expiryYear;
    @NotBlank private String cvv;
}