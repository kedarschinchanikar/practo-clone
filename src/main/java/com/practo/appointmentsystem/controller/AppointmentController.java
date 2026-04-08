package com.practo.appointmentsystem.controller;

import com.practo.appointmentsystem.dto.ApiResponse;
import com.practo.appointmentsystem.dto.AppointmentDto.*;
import com.practo.appointmentsystem.dto.PaymentDto.*;
import com.practo.appointmentsystem.dto.ReviewDto.*;
import com.practo.appointmentsystem.service.AppointmentService;
import com.practo.appointmentsystem.service.PaymentService;
import com.practo.appointmentsystem.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PaymentService paymentService;
    private final ReviewService reviewService;

    /**
     * POST /api/appointments
     * Book an appointment.
     *
     * Request:  { "doctorId": 1, "slotId": 42, "symptoms": "headache and fever" }
     * Response: { appointment details }
     *
     * Concurrency: Uses pessimistic lock + optimistic lock.
     * Returns 409 CONFLICT if slot was already booked by another user.
     */
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            Authentication auth, @Valid @RequestBody BookingRequest request) {
        AppointmentResponse response = appointmentService.bookAppointment(auth.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment booked successfully", response));
    }

    /**
     * GET /api/appointments
     * Get logged-in patient's appointments.
     */
    @GetMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.getPatientAppointments(auth.getName(), page, size)));
    }

    /**
     * GET /api/appointments/{id}
     * Get single appointment (patient or doctor).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(
            Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.getAppointment(auth.getName(), id)));
    }

    /**
     * PUT /api/appointments/{id}/cancel
     * Cancel an appointment. Frees the slot for rebooking.
     *
     * Request:  { "reason": "cannot make it" }
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            Authentication auth, @PathVariable Long id,
            @Valid @RequestBody CancelRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Appointment cancelled",
                appointmentService.cancelAppointment(auth.getName(), id, request)));
    }

    /**
     * PUT /api/appointments/{id}/reschedule
     * Reschedule to a new slot (same doctor).
     *
     * Request:  { "newSlotId": 55 }
     */
    @PutMapping("/{id}/reschedule")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> rescheduleAppointment(
            Authentication auth, @PathVariable Long id,
            @Valid @RequestBody RescheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Appointment rescheduled",
                appointmentService.rescheduleAppointment(auth.getName(), id, request)));
    }

    /**
     * POST /api/appointments/pay
     * Create payment order (Razorpay).
     */
    @PostMapping("/pay")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<OrderResponse>> createPaymentOrder(
            Authentication auth, @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.createOrder(auth.getName(), request)));
    }

    /**
     * POST /api/appointments/pay/verify
     * Verify Razorpay payment.
     */
    @PostMapping("/pay/verify")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<Void>> verifyPayment(@Valid @RequestBody VerifyPaymentRequest request) {
        paymentService.verifyPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment verified", null));
    }

    /**
     * POST /api/appointments/reviews
     * Submit a review for a completed appointment.
     *
     * Request:  { "appointmentId": 1, "rating": 4.5, "comment": "Great doctor!" }
     */
    @PostMapping("/reviews")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            Authentication auth, @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reviewService.createReview(auth.getName(), request)));
    }
}
