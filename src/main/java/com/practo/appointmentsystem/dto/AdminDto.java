package com.practo.appointmentsystem.dto;

import lombok.*;

import java.util.Map;

public class AdminDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardStats {
        private long totalPatients;
        private long totalDoctors;
        private long totalAppointments;
        private long appointmentsToday;
        private long cancelledToday;
        private Map<String, Long> appointmentsBySpecialization;
        private Map<String, Long> appointmentsPerDay; // last 30 days
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserListItem {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String role;
        private boolean enabled;
    }
}
