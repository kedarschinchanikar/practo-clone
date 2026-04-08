package com.practo.appointmentsystem.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private static final String TOPIC_APPOINTMENT_BOOKED = "appointment.booked";
    private static final String TOPIC_APPOINTMENT_CANCELLED = "appointment.cancelled";
    private static final String TOPIC_APPOINTMENT_RESCHEDULED = "appointment.rescheduled";

    private final KafkaTemplate<String, AppointmentEvent> kafkaTemplate;

    public void publishAppointmentBooked(AppointmentEvent event) {
        publish(TOPIC_APPOINTMENT_BOOKED, event);
    }

    public void publishAppointmentCancelled(AppointmentEvent event) {
        publish(TOPIC_APPOINTMENT_CANCELLED, event);
    }

    public void publishAppointmentRescheduled(AppointmentEvent event) {
        publish(TOPIC_APPOINTMENT_RESCHEDULED, event);
    }

    private void publish(String topic, AppointmentEvent event) {
        kafkaTemplate.send(topic, String.valueOf(event.getAppointmentId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event to {}: {}", topic, ex.getMessage());
                    } else {
                        log.info("Published {} event for appointment {}", event.getEventType(),
                                event.getAppointmentId());
                    }
                });
    }
}
