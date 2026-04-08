package com.practo.appointmentsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "reviews", indexes = {
    @Index(name = "idx_review_doctor", columnList = "doctor_id"),
    @Index(name = "idx_review_patient", columnList = "patient_id")
},
uniqueConstraints = {
    @UniqueConstraint(name = "uk_review_appointment", columnNames = "appointment_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal rating; // 1.0 to 5.0

    @Column(length = 2000)
    private String comment;

    @Column(nullable = false)
    @Builder.Default
    private boolean verified = false; // verified = had a real appointment
}
