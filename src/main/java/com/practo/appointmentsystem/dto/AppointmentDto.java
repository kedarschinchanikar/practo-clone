package com.practo.appointmentsystem.dto;

import com.practo.appointmentsystem.entity.Appointment.AppointmentStatus;
import com.practo.appointmentsystem.entity.Appointment.PaymentStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class AppointmentDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingRequest {
        @NotNull private Long doctorId;
        @NotNull private Long slotId;
        @Size(max = 1000) private String symptoms;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RescheduleRequest {
        @NotNull private Long newSlotId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CancelRequest {
        @Size(max = 500) private String reason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentResponse {
        private Long id;
        private Long patientId;
        private String patientName;
        private Long doctorId;
        private String doctorName;
        private String specialization;
        private LocalDate slotDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private AppointmentStatus status;
        private String symptoms;
        private String notes;
        private BigDecimal amountPaid;
        private PaymentStatus paymentStatus;
        private LocalDateTime createdAt;
    }
}
