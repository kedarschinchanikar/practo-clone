package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.SlotDto.*;
import com.practo.appointmentsystem.entity.AvailabilitySlot;
import com.practo.appointmentsystem.entity.AvailabilitySlot.SlotStatus;
import com.practo.appointmentsystem.entity.DoctorProfile;
import com.practo.appointmentsystem.entity.User;
import com.practo.appointmentsystem.exception.BadRequestException;
import com.practo.appointmentsystem.exception.ResourceNotFoundException;
import com.practo.appointmentsystem.repository.AvailabilitySlotRepository;
import com.practo.appointmentsystem.repository.DoctorProfileRepository;
import com.practo.appointmentsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final AvailabilitySlotRepository slotRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;

    /**
     * Bulk create slots for a doctor across a date range.
     * Splits time ranges into individual slots based on slotDurationMinutes.
     */
    @Transactional
    @CacheEvict(value = "doctorSlots", allEntries = true)
    public List<SlotResponse> createBulkSlots(String email, BulkCreateRequest request) {
        DoctorProfile doctor = getDoctorByEmail(email);

        List<AvailabilitySlot> slots = new ArrayList<>();
        LocalDate current = request.getStartDate();

        while (!current.isAfter(request.getEndDate())) {
            // Check if this day is in the requested days of week
            if (request.getDaysOfWeek() == null ||
                request.getDaysOfWeek().contains(current.getDayOfWeek().name().substring(0, 3))) {

                LocalTime time = request.getStartTime();
                while (time.plusMinutes(request.getSlotDurationMinutes()).isBefore(request.getEndTime())
                       || time.plusMinutes(request.getSlotDurationMinutes()).equals(request.getEndTime())) {

                    AvailabilitySlot slot = AvailabilitySlot.builder()
                            .doctor(doctor)
                            .slotDate(current)
                            .startTime(time)
                            .endTime(time.plusMinutes(request.getSlotDurationMinutes()))
                            .status(SlotStatus.AVAILABLE)
                            .build();
                    slots.add(slot);
                    time = time.plusMinutes(request.getSlotDurationMinutes());
                }
            }
            current = current.plusDays(1);
        }

        List<AvailabilitySlot> saved = slotRepository.saveAll(slots);
        return saved.stream().map(this::toSlotResponse).collect(Collectors.toList());
    }

    /**
     * Get available slots for a doctor on a specific date.
     * Cached in Redis for fast lookup.
     */
    @Cacheable(value = "doctorSlots", key = "#doctorId + '-' + #date")
    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        return slotRepository.findByDoctorIdAndSlotDateAndStatus(doctorId, date, SlotStatus.AVAILABLE)
                .stream()
                .map(this::toSlotResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getDoctorSlots(String email, LocalDate startDate, LocalDate endDate) {
        DoctorProfile doctor = getDoctorByEmail(email);
        return slotRepository.findByDoctorIdAndSlotDateBetweenAndStatus(
                        doctor.getId(), startDate, endDate, SlotStatus.AVAILABLE)
                .stream()
                .map(this::toSlotResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "doctorSlots", allEntries = true)
    public void blockSlot(String email, Long slotId) {
        DoctorProfile doctor = getDoctorByEmail(email);
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));

        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new BadRequestException("You can only manage your own slots");
        }
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new BadRequestException("Slot is not available");
        }

        slot.setStatus(SlotStatus.BLOCKED);
        slotRepository.save(slot);
    }

    private DoctorProfile getDoctorByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
    }

    private SlotResponse toSlotResponse(AvailabilitySlot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .doctorId(slot.getDoctor().getId())
                .slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .status(slot.getStatus())
                .build();
    }
}
