package com.practo.appointmentsystem.event;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentEvent implements Serializable {

    private Long appointmentId;
    private String patientEmail;
    private String patientName;
    private String doctorName;
    private String doctorEmail;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private EventType eventType;

    public enum EventType {
        BOOKED,
        CANCELLED,
        RESCHEDULED,
        COMPLETED,
        REMINDER
    }
}
