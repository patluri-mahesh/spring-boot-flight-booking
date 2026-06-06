package com.flights.payment.service;

import com.flights.payment.dto.PaymentRequest;
import com.flights.payment.dto.PaymentResponse;
import com.flights.payment.entity.Payment;
import com.flights.payment.entity.PaymentStatus;
import com.flights.payment.event.PaymentEvent;
import com.flights.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment for booking: {}, amount: {}", request.getBookingId(), request.getAmount());

        // Idempotency check — prevent duplicate payments
        paymentRepository.findByBookingId(request.getBookingId()).ifPresent(existing -> {
            throw new IllegalStateException("Payment already processed for booking: " + request.getBookingId());
        });

        Payment payment = Payment.builder()
            .bookingId(request.getBookingId())
            .amount(request.getAmount())
            .status(PaymentStatus.PENDING)
            .build();

        payment = paymentRepository.save(payment);

        // Simulate payment gateway call
        boolean paymentSuccess = simulatePaymentGateway(request);

        if (paymentSuccess) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            payment = paymentRepository.save(payment);

            publishEvent(payment, "PAYMENT_SUCCESS");
            log.info("Payment successful for booking: {}, txn: {}", request.getBookingId(), payment.getTransactionId());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Payment declined by gateway");
            payment = paymentRepository.save(payment);

            publishEvent(payment, "PAYMENT_FAILED");
            log.warn("Payment failed for booking: {}", request.getBookingId());
        }

        return PaymentResponse.from(payment);
    }

    @Transactional
    public PaymentResponse refundPayment(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
            .orElseThrow(() -> new RuntimeException("Payment not found for booking: " + bookingId));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Only successful payments can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment = paymentRepository.save(payment);
        publishEvent(payment, "PAYMENT_REFUNDED");

        log.info("Payment refunded for booking: {}", bookingId);
        return PaymentResponse.from(payment);
    }

    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId)
            .map(PaymentResponse::from)
            .orElseThrow(() -> new RuntimeException("Payment not found for booking: " + bookingId));
    }

    private boolean simulatePaymentGateway(PaymentRequest request) {
        // Simulate: cards ending in 0000 are declined
        return !request.getCardNumber().endsWith("0000");
    }

    private void publishEvent(Payment payment, String eventType) {
        PaymentEvent event = PaymentEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventType(eventType)
            .bookingId(payment.getBookingId())
            .paymentId(payment.getId())
            .amount(payment.getAmount())
            .transactionId(payment.getTransactionId())
            .occurredAt(LocalDateTime.now())
            .build();
        kafkaTemplate.send("payment-events", payment.getBookingId().toString(), event);
    }
}