package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.AdminDto.*;
import com.practo.appointmentsystem.entity.Appointment.AppointmentStatus;
import com.practo.appointmentsystem.entity.Role;
import com.practo.appointmentsystem.entity.User;
import com.practo.appointmentsystem.exception.ResourceNotFoundException;
import com.practo.appointmentsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public DashboardStats getDashboardStats() {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);

        Map<String, Long> bySpecialization = appointmentRepository.countBySpecialization().stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new));

        Map<String, Long> perDay = appointmentRepository.countAppointmentsPerDay(thirtyDaysAgo).stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).longValue(),
                        (a, b) -> a,
                        LinkedHashMap::new));

        return DashboardStats.builder()
                .totalPatients(userRepository.countByRole(Role.PATIENT))
                .totalDoctors(userRepository.countByRole(Role.DOCTOR))
                .totalAppointments(appointmentRepository.count())
                .appointmentsToday(appointmentRepository.countBySlotDate(today))
                .cancelledToday(appointmentRepository.countBySlotDateAndStatus(today, AppointmentStatus.CANCELLED))
                .appointmentsBySpecialization(bySpecialization)
                .appointmentsPerDay(perDay)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<UserListItem> getUsers(Role role, int page, int size) {
        Page<User> users = (role != null)
                ? userRepository.findByRole(role, PageRequest.of(page, size))
                : userRepository.findAll(PageRequest.of(page, size));

        return users.map(u -> UserListItem.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole().name())
                .enabled(u.isEnabled())
                .build());
    }

    @Transactional
    public void toggleUserStatus(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    @Transactional
    public void verifyDoctor(Long doctorId) {
        var doctor = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        doctor.setVerified(true);
        doctorProfileRepository.save(doctor);
    }
}
