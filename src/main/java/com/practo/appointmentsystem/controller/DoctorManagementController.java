package com.practo.appointmentsystem.controller;

import com.practo.appointmentsystem.dto.ApiResponse;
import com.practo.appointmentsystem.dto.DoctorDto.*;
import com.practo.appointmentsystem.dto.SlotDto.*;
import com.practo.appointmentsystem.service.DoctorService;
import com.practo.appointmentsystem.service.SlotService;
import com.practo.appointmentsystem.service.AppointmentService;
import com.practo.appointmentsystem.dto.AppointmentDto.AppointmentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@PreAuthorize("hasRole('DOCTOR')")
@RequiredArgsConstructor
public class DoctorManagementController {

    private final DoctorService doctorService;
    private final SlotService slotService;
    private final AppointmentService appointmentService;

    /**
     * POST /api/doctor/profile
     * Create doctor profile (after registration with DOCTOR role).
     */
    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> createProfile(
            Authentication auth, @Valid @RequestBody CreateProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(doctorService.createProfile(auth.getName(), request)));
    }

    /**
     * PUT /api/doctor/profile/{id}
     * Update own doctor profile.
     */
    @PutMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            Authentication auth, @PathVariable Long id,
            @Valid @RequestBody CreateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.updateProfile(id, auth.getName(), request)));
    }

    /**
     * POST /api/doctor/slots/bulk
     * Create availability slots in bulk.
     *
     * Request: { "startDate": "2026-04-10", "endDate": "2026-04-20",
     *            "startTime": "09:00", "endTime": "17:00",
     *            "slotDurationMinutes": 30, "daysOfWeek": ["MON","TUE","WED","THU","FRI"] }
     */
    @PostMapping("/slots/bulk")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> createBulkSlots(
            Authentication auth, @Valid @RequestBody BulkCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(slotService.createBulkSlots(auth.getName(), request)));
    }

    /**
     * GET /api/doctor/slots?start=2026-04-10&end=2026-04-17
     * View own slots in a date range.
     */
    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getMySlots(
            Authentication auth,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(ApiResponse.success(slotService.getDoctorSlots(auth.getName(), start, end)));
    }

    /**
     * PUT /api/doctor/slots/{id}/block
     * Block a specific slot.
     */
    @PutMapping("/slots/{id}/block")
    public ResponseEntity<ApiResponse<Void>> blockSlot(Authentication auth, @PathVariable Long id) {
        slotService.blockSlot(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Slot blocked", null));
    }

    /**
     * GET /api/doctor/appointments?page=0&size=20
     * View upcoming appointments.
     */
    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.getDoctorAppointments(auth.getName(), page, size)));
    }
}
