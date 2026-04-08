package com.practo.appointmentsystem.controller;

import com.practo.appointmentsystem.dto.ApiResponse;
import com.practo.appointmentsystem.dto.DoctorDto.*;
import com.practo.appointmentsystem.dto.ReviewDto.ReviewResponse;
import com.practo.appointmentsystem.dto.SlotDto.SlotResponse;
import com.practo.appointmentsystem.service.DoctorService;
import com.practo.appointmentsystem.service.ReviewService;
import com.practo.appointmentsystem.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final SlotService slotService;
    private final ReviewService reviewService;

    /**
     * GET /api/doctors/search?specialization=Cardiology&city=Mumbai&page=0&size=20
     * Public endpoint for searching doctors.
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<SearchResult>>> searchDoctors(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "averageRating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        SearchRequest request = SearchRequest.builder()
                .specialization(specialization)
                .city(city)
                .name(name)
                .maxFee(maxFee)
                .minRating(minRating)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();

        return ResponseEntity.ok(ApiResponse.success(doctorService.searchDoctors(request)));
    }

    /**
     * GET /api/doctors/{id}
     * Public endpoint for viewing a doctor's profile.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProfileResponse>> getDoctorProfile(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorProfile(id)));
    }

    /**
     * GET /api/doctors/{id}/slots?date=2026-04-15
     * Public endpoint for viewing available slots.
     */
    @GetMapping("/{id}/slots")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success(slotService.getAvailableSlots(id, date)));
    }

    /**
     * GET /api/doctors/{id}/reviews?page=0&size=10
     * Public endpoint for viewing doctor reviews.
     */
    @GetMapping("/{id}/reviews")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getDoctorReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getDoctorReviews(id, page, size)));
    }
}
