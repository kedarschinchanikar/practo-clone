package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.AppointmentDto.*;
import com.practo.appointmentsystem.entity.*;
import com.practo.appointmentsystem.entity.Appointment.AppointmentStatus;
import com.practo.appointmentsystem.entity.AvailabilitySlot.SlotStatus;
import com.practo.appointmentsystem.event.AppointmentEvent;
import com.practo.appointmentsystem.event.EventPublisher;
import com.practo.appointmentsystem.exception.*;
import com.practo.appointmentsystem.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AvailabilitySlotRepository slotRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    /**
     * Book an appointment with concurrency protection.
     *
     * Strategy: PESSIMISTIC_WRITE lock on the slot row + @Version optimistic lock.
     * - Pessimistic lock prevents two transactions from reading the same available slot.
     * - Optimistic lock (@Version) is a second safety net for edge cases.
     * - If slot is already booked, throw SlotAlreadyBookedException (HTTP 409).
     */
    @Transactional
    @CacheEvict(value = "doctorSlots", allEntries = true)
    public AppointmentResponse bookAppointment(String patientEmail, BookingRequest request) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        DoctorProfile doctor = doctorProfileRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        // Acquire pessimistic lock on the slot
        AvailabilitySlot slot = slotRepository.findAvailableSlotForBooking(request.getSlotId())
                .orElseThrow(() -> new SlotAlreadyBookedException(
                        "Slot is no longer available. Please select another slot."));

        // Double-check: slot belongs to the requested doctor
        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new BadRequestException("Slot does not belong to the specified doctor");
        }

        // Mark slot as booked
        slot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot);

        // Create appointment
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .slot(slot)
                .status(AppointmentStatus.CONFIRMED)
                .symptoms(request.getSymptoms())
                .amountPaid(doctor.getConsultationFee())
                .build();

        appointment = appointmentRepository.save(appointment);

        // Publish event for async notification
        eventPublisher.publishAppointmentBooked(AppointmentEvent.builder()
                .appointmentId(appointment.getId())
                .patientEmail(patient.getEmail())
                .patientName(patient.getFullName())
                .doctorName(doctor.getUser().getFullName())
                .doctorEmail(doctor.getUser().getEmail())
                .slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .eventType(AppointmentEvent.EventType.BOOKED)
                .build());

        log.info("Appointment booked: id={}, patient={}, doctor={}, slot={}",
                appointment.getId(), patient.getEmail(),
                doctor.getUser().getFullName(), slot.getId());

        return toResponse(appointment);
    }

    @Transactional
    @CacheEvict(value = "doctorSlots", allEntries = true)
    public AppointmentResponse cancelAppointment(String email, Long appointmentId, CancelRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // Only the patient or doctor can cancel
        boolean isPatient = appointment.getPatient().getEmail().equals(email);
        boolean isDoctor = appointment.getDoctor().getUser().getEmail().equals(email);
        if (!isPatient && !isDoctor) {
            throw new BadRequestException("You are not authorized to cancel this appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(request.getReason());
        appointment.setCancelledAt(java.time.LocalDateTime.now());

        // Free the slot
        AvailabilitySlot slot = appointment.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(slot);

        appointment = appointmentRepository.save(appointment);

        // Publish cancellation event
        eventPublisher.publishAppointmentCancelled(AppointmentEvent.builder()
                .appointmentId(appointment.getId())
                .patientEmail(appointment.getPatient().getEmail())
                .patientName(appointment.getPatient().getFullName())
                .doctorName(appointment.getDoctor().getUser().getFullName())
                .doctorEmail(appointment.getDoctor().getUser().getEmail())
                .slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .eventType(AppointmentEvent.EventType.CANCELLED)
                .build());

        return toResponse(appointment);
    }

    @Transactional
    @CacheEvict(value = "doctorSlots", allEntries = true)
    public AppointmentResponse rescheduleAppointment(String email, Long appointmentId,
                                                      RescheduleRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getPatient().getEmail().equals(email)) {
            throw new BadRequestException("Only the patient can reschedule");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed appointments can be rescheduled");
        }

        // Free old slot
        AvailabilitySlot oldSlot = appointment.getSlot();
        oldSlot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(oldSlot);

        // Lock and book new slot
        AvailabilitySlot newSlot = slotRepository.findAvailableSlotForBooking(request.getNewSlotId())
                .orElseThrow(() -> new SlotAlreadyBookedException("New slot is not available"));

        if (!newSlot.getDoctor().getId().equals(appointment.getDoctor().getId())) {
            throw new BadRequestException("New slot must be from the same doctor");
        }

        newSlot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(newSlot);

        appointment.setSlot(newSlot);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment = appointmentRepository.save(appointment);

        eventPublisher.publishAppointmentRescheduled(AppointmentEvent.builder()
                .appointmentId(appointment.getId())
                .patientEmail(appointment.getPatient().getEmail())
                .patientName(appointment.getPatient().getFullName())
                .doctorName(appointment.getDoctor().getUser().getFullName())
                .doctorEmail(appointment.getDoctor().getUser().getEmail())
                .slotDate(newSlot.getSlotDate())
                .startTime(newSlot.getStartTime())
                .endTime(newSlot.getEndTime())
                .eventType(AppointmentEvent.EventType.RESCHEDULED)
                .build());

        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getPatientAppointments(String email, int page, int size) {
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return appointmentRepository.findByPatientIdOrderByCreatedAtDesc(
                        patient.getId(), PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getDoctorAppointments(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        DoctorProfile doctor = doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
        return appointmentRepository.findByDoctorIdOrderByCreatedAtDesc(
                        doctor.getId(), PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(String email, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        boolean isPatient = appointment.getPatient().getEmail().equals(email);
        boolean isDoctor = appointment.getDoctor().getUser().getEmail().equals(email);
        if (!isPatient && !isDoctor) {
            throw new BadRequestException("Access denied");
        }

        return toResponse(appointment);
    }

    private AppointmentResponse toResponse(Appointment appt) {
        return AppointmentResponse.builder()
                .id(appt.getId())
                .patientId(appt.getPatient().getId())
                .patientName(appt.getPatient().getFullName())
                .doctorId(appt.getDoctor().getId())
                .doctorName(appt.getDoctor().getUser().getFullName())
                .specialization(appt.getDoctor().getSpecialization())
                .slotDate(appt.getSlot().getSlotDate())
                .startTime(appt.getSlot().getStartTime())
                .endTime(appt.getSlot().getEndTime())
                .status(appt.getStatus())
                .symptoms(appt.getSymptoms())
                .notes(appt.getNotes())
                .amountPaid(appt.getAmountPaid())
                .paymentStatus(appt.getPaymentStatus())
                .createdAt(appt.getCreatedAt())
                .build();
    }
}
