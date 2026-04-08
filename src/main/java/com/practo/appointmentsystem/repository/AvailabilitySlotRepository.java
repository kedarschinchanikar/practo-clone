package com.practo.appointmentsystem.repository;

import com.practo.appointmentsystem.entity.AvailabilitySlot;
import com.practo.appointmentsystem.entity.AvailabilitySlot.SlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByDoctorIdAndSlotDateAndStatus(
            Long doctorId, LocalDate date, SlotStatus status);

    List<AvailabilitySlot> findByDoctorIdAndSlotDateBetweenAndStatus(
            Long doctorId, LocalDate startDate, LocalDate endDate, SlotStatus status);

    List<AvailabilitySlot> findByDoctorIdAndSlotDate(Long doctorId, LocalDate date);

    /**
     * Pessimistic write lock for concurrent booking safety.
     * Used alongside optimistic locking (@Version) as double protection.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM AvailabilitySlot s WHERE s.id = :slotId AND s.status = 'AVAILABLE'")
    Optional<AvailabilitySlot> findAvailableSlotForBooking(@Param("slotId") Long slotId);
}
