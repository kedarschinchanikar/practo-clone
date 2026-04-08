package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.ReviewDto.*;
import com.practo.appointmentsystem.entity.*;
import com.practo.appointmentsystem.entity.Appointment.AppointmentStatus;
import com.practo.appointmentsystem.exception.*;
import com.practo.appointmentsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;

    @Transactional
    @CacheEvict(value = "doctorProfile", allEntries = true)
    public ReviewResponse createReview(String email, CreateReviewRequest request) {
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new BadRequestException("You can only review your own appointments");
        }

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Can only review completed appointments");
        }

        if (reviewRepository.existsByAppointmentId(request.getAppointmentId())) {
            throw new BadRequestException("Review already exists for this appointment");
        }

        Review review = Review.builder()
                .doctor(appointment.getDoctor())
                .patient(patient)
                .appointment(appointment)
                .rating(request.getRating())
                .comment(request.getComment())
                .verified(true) // real appointment = verified review
                .build();

        review = reviewRepository.save(review);

        // Update doctor average rating
        updateDoctorRating(appointment.getDoctor().getId());

        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getDoctorReviews(Long doctorId, int page, int size) {
        return reviewRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    private void updateDoctorRating(Long doctorId) {
        BigDecimal avgRating = reviewRepository.getAverageRatingByDoctorId(doctorId);
        long totalReviews = reviewRepository.countByDoctorId(doctorId);

        DoctorProfile doctor = doctorProfileRepository.findById(doctorId).orElseThrow();
        doctor.setAverageRating(avgRating != null ? avgRating : BigDecimal.ZERO);
        doctor.setTotalReviews((int) totalReviews);
        doctorProfileRepository.save(doctor);
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .patientName(review.getPatient().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .verified(review.isVerified())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
