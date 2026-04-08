package com.practo.appointmentsystem.repository;

import com.practo.appointmentsystem.entity.DoctorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    Optional<DoctorProfile> findByUserId(Long userId);

    @Query("""
        SELECT d FROM DoctorProfile d JOIN FETCH d.user u
        WHERE (:specialization IS NULL OR LOWER(d.specialization) = LOWER(:specialization))
        AND (:city IS NULL OR LOWER(d.city) = LOWER(:city))
        AND (:name IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%')))
        AND (:maxFee IS NULL OR d.consultationFee <= :maxFee)
        AND (:minRating IS NULL OR d.averageRating >= :minRating)
        AND d.verified = true
    """)
    Page<DoctorProfile> searchDoctors(
            @Param("specialization") String specialization,
            @Param("city") String city,
            @Param("name") String name,
            @Param("maxFee") BigDecimal maxFee,
            @Param("minRating") BigDecimal minRating,
            Pageable pageable);

    Page<DoctorProfile> findBySpecializationIgnoreCase(String specialization, Pageable pageable);

    Page<DoctorProfile> findByCityIgnoreCase(String city, Pageable pageable);

    long countByVerified(boolean verified);
}
