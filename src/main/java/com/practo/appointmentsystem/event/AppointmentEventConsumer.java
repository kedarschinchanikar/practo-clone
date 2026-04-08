package com.practo.appointmentsystem.event;

import com.practo.appointmentsystem.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "appointment.booked", groupId = "notification-group")
    public void handleAppointmentBooked(AppointmentEvent event) {
        log.info("Received BOOKED event for appointment {}", event.getAppointmentId());
        notificationService.sendBookingConfirmation(event);
    }

    @KafkaListener(topics = "appointment.cancelled", groupId = "notification-group")
    public void handleAppointmentCancelled(AppointmentEvent event) {
        log.info("Received CANCELLED event for appointment {}", event.getAppointmentId());
        notificationService.sendCancellationNotification(event);
    }

    @KafkaListener(topics = "appointment.rescheduled", groupId = "notification-group")
    public void handleAppointmentRescheduled(AppointmentEvent event) {
        log.info("Received RESCHEDULED event for appointment {}", event.getAppointmentId());
        notificationService.sendRescheduleNotification(event);
    }
}
