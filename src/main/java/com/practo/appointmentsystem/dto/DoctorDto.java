package com.practo.appointmentsystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

public class DoctorDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateProfileRequest {
        @NotBlank private String specialization;
        private String qualification;
        @Min(0) private int experienceYears;
        @NotNull @DecimalMin("0.0") private BigDecimal consultationFee;
        private String bio;
        private String clinicName;
        private String clinicAddress;
        @NotBlank private String city;
        private String state;
        private String pincode;
        private Double latitude;
        private Double longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileResponse {
        private Long id;
        private Long userId;
        private String fullName;
        private String email;
        private String phone;
        private String specialization;
        private String qualification;
        private int experienceYears;
        private BigDecimal consultationFee;
        private String bio;
        private String clinicName;
        private String clinicAddress;
        private String city;
        private String state;
        private String pincode;
        private BigDecimal averageRating;
        private int totalReviews;
        private boolean verified;
        private String profileImageUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        private String specialization;
        private String city;
        private String name;
        private BigDecimal maxFee;
        private BigDecimal minRating;
        @Builder.Default private int page = 0;
        @Builder.Default private int size = 20;
        @Builder.Default private String sortBy = "averageRating";
        @Builder.Default private String sortDir = "desc";
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchResult {
        private Long id;
        private String fullName;
        private String specialization;
        private String city;
        private String clinicName;
        private BigDecimal consultationFee;
        private BigDecimal averageRating;
        private int totalReviews;
        private int experienceYears;
        private String profileImageUrl;
        private boolean verified;
    }
}
