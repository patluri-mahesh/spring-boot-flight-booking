package com.flights.notification.consumer;

import com.flights.notification.event.PaymentEvent;
import com.flights.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "payment-events", groupId = "notification-payment-group")
    public void onPaymentEvent(PaymentEvent event) {
        log.info("Received payment event: {} type: {}", event.getEventId(), event.getEventType());

        switch (event.getEventType()) {
            case "PAYMENT_SUCCESS" -> notificationService.sendPaymentSuccessEmail(event);
            case "PAYMENT_FAILED"  -> notificationService.sendPaymentFailedEmail(event);
            case "PAYMENT_REFUNDED"-> notificationService.sendRefundEmail(event);
            default -> log.warn("Unknown payment event type: {}", event.getEventType());
        }
    }
}