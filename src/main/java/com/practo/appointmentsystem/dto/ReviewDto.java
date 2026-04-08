package com.practo.appointmentsystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReviewDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReviewRequest {
        @NotNull private Long appointmentId;
        @NotNull @DecimalMin("1.0") @DecimalMax("5.0") private BigDecimal rating;
        @Size(max = 2000) private String comment;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewResponse {
        private Long id;
        private String patientName;
        private BigDecimal rating;
        private String comment;
        private boolean verified;
        private LocalDateTime createdAt;
    }
}
