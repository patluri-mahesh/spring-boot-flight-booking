package com.flights.notification.service;

import com.flights.notification.entity.Notification;
import com.flights.notification.entity.NotificationStatus;
import com.flights.notification.event.BookingEvent;
import com.flights.notification.event.PaymentEvent;
import com.flights.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    public void sendBookingCreatedEmail(BookingEvent event) {
        String subject = "Booking Received - #" + event.getBookingId();
        String body = String.format(
            "Dear Passenger,\n\nYour booking #%d has been received.\n" +
            "Flight ID: %d | Seats: %d | Total: $%s\n\nWe will confirm once payment is processed.",
            event.getBookingId(), event.getFlightId(), event.getSeatCount(), event.getTotalAmount());
        sendEmail(event.getBookingId(), event.getPassengerEmail(), subject, body);
    }

    public void sendBookingConfirmedEmail(BookingEvent event) {
        String subject = "Booking Confirmed - #" + event.getBookingId();
        String body = String.format(
            "Dear Passenger,\n\nYour booking #%d is CONFIRMED!\n" +
            "Have a great flight!", event.getBookingId());
        sendEmail(event.getBookingId(), event.getPassengerEmail(), subject, body);
    }

    public void sendBookingCancelledEmail(BookingEvent event) {
        String subject = "Booking Cancelled - #" + event.getBookingId();
        String body = String.format(
            "Dear Passenger,\n\nYour booking #%d has been cancelled.\n" +
            "If a refund is applicable, it will be processed within 5-7 business days.",
            event.getBookingId());
        sendEmail(event.getBookingId(), event.getPassengerEmail(), subject, body);
    }

    public void sendPaymentSuccessEmail(PaymentEvent event) {
        String subject = "Payment Successful - Booking #" + event.getBookingId();
        String body = String.format(
            "Payment of $%s received.\nTransaction ID: %s",
            event.getAmount(), event.getTransactionId());
        sendEmail(event.getBookingId(), "passenger@example.com", subject, body);
    }

    public void sendPaymentFailedEmail(PaymentEvent event) {
        String subject = "Payment Failed - Booking #" + event.getBookingId();
        String body = "Your payment could not be processed. Please try again or contact support.";
        sendEmail(event.getBookingId(), "passenger@example.com", subject, body);
    }

    public void sendRefundEmail(PaymentEvent event) {
        String subject = "Refund Initiated - Booking #" + event.getBookingId();
        String body = String.format("Your refund of $%s has been initiated.", event.getAmount());
        sendEmail(event.getBookingId(), "passenger@example.com", subject, body);
    }

    private void sendEmail(Long bookingId, String to, String subject, String body) {
        Notification notification = Notification.builder()
            .bookingId(bookingId)
            .recipientEmail(to)
            .subject(subject)
            .body(body)
            .build();

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            notification.setStatus(NotificationStatus.SENT);
            log.info("Email sent to {} for booking {}", to, bookingId);
        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            log.error("Failed to send email to {} for booking {}: {}", to, bookingId, e.getMessage());
        }

        notificationRepository.save(notification);
    }
}