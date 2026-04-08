package com.practo.appointmentsystem.dto;

import com.practo.appointmentsystem.entity.AvailabilitySlot.SlotStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SlotDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSlotRequest {
        @NotNull private LocalDate date;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        @Min(15) @Max(120) private int durationMinutes; // auto-split into slots
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkCreateRequest {
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        @Min(15) @Max(120) private int slotDurationMinutes;
        private List<String> daysOfWeek; // MON, TUE, etc.
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlotResponse {
        private Long id;
        private Long doctorId;
        private LocalDate slotDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private SlotStatus status;
    }
}
