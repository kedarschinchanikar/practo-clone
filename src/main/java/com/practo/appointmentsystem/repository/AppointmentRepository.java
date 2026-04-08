package com.practo.appointmentsystem.repository;

import com.practo.appointmentsystem.entity.Appointment;
import com.practo.appointmentsystem.entity.Appointment.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Page<Appointment> findByPatientIdOrderByCreatedAtDesc(Long patientId, Pageable pageable);

    Page<Appointment> findByDoctorIdOrderByCreatedAtDesc(Long doctorId, Pageable pageable);

    Page<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status, Pageable pageable);

    @Query("""
        SELECT a FROM Appointment a
        JOIN a.slot s
        WHERE a.doctor.id = :doctorId
        AND s.slotDate = :date
        AND a.status = 'CONFIRMED'
        ORDER BY s.startTime
    """)
    List<Appointment> findDoctorAppointmentsForDate(
            @Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    long countByStatus(AppointmentStatus status);

    @Query("SELECT COUNT(a) FROM Appointment a JOIN a.slot s WHERE s.slotDate = :date")
    long countBySlotDate(@Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointment a JOIN a.slot s WHERE s.slotDate = :date AND a.status = :status")
    long countBySlotDateAndStatus(@Param("date") LocalDate date, @Param("status") AppointmentStatus status);

    @Query("""
        SELECT d.specialization, COUNT(a)
        FROM Appointment a JOIN a.doctor d
        GROUP BY d.specialization
    """)
    List<Object[]> countBySpecialization();

    @Query(value = """
        SELECT DATE(s.slot_date) as appt_date, COUNT(*) as cnt
        FROM appointments a
        JOIN availability_slots s ON a.slot_id = s.id
        WHERE s.slot_date >= :startDate
        GROUP BY DATE(s.slot_date)
        ORDER BY appt_date
    """, nativeQuery = true)
    List<Object[]> countAppointmentsPerDay(@Param("startDate") LocalDate startDate);
}
