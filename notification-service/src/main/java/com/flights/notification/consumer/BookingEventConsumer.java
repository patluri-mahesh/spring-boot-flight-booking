package com.flights.notification.consumer;

import com.flights.notification.event.BookingEvent;
import com.flights.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "booking-events", groupId = "notification-consumer-group")
    public void onBookingEvent(BookingEvent event) {
        log.info("Received booking event: {} type: {}", event.getEventId(), event.getEventType());

        switch (event.getEventType()) {
            case "BOOKING_CREATED"   -> notificationService.sendBookingCreatedEmail(event);
            case "BOOKING_CONFIRMED" -> notificationService.sendBookingConfirmedEmail(event);
            case "BOOKING_CANCELLED" -> notificationService.sendBookingCancelledEmail(event);
            default -> log.warn("Unknown booking event type: {}", event.getEventType());
        }
    }
}