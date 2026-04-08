package com.practo.appointmentsystem.search;

import com.practo.appointmentsystem.entity.DoctorProfile;
import com.practo.appointmentsystem.repository.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Syncs doctor data from MySQL to Elasticsearch.
 * Runs on a schedule and can be triggered manually after profile updates.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorSearchSyncService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorSearchRepository searchRepository;

    /**
     * Full sync every 5 minutes. In production, prefer event-driven sync
     * or use Debezium CDC for real-time MySQL -> Elasticsearch sync.
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void syncDoctorsToElasticsearch() {
        log.info("Syncing doctors to Elasticsearch...");
        List<DoctorProfile> doctors = doctorProfileRepository.findAll();

        List<DoctorSearchDocument> documents = doctors.stream()
                .map(this::toDocument)
                .collect(Collectors.toList());

        searchRepository.saveAll(documents);
        log.info("Synced {} doctors to Elasticsearch", documents.size());
    }

    public void syncSingleDoctor(DoctorProfile doctor) {
        searchRepository.save(toDocument(doctor));
    }

    private DoctorSearchDocument toDocument(DoctorProfile doctor) {
        DoctorSearchDocument.GeoPoint location = null;
        if (doctor.getLatitude() != null && doctor.getLongitude() != null) {
            location = new DoctorSearchDocument.GeoPoint(doctor.getLatitude(), doctor.getLongitude());
        }

        return DoctorSearchDocument.builder()
                .id(String.valueOf(doctor.getId()))
                .fullName(doctor.getUser().getFullName())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .city(doctor.getCity())
                .state(doctor.getState())
                .clinicName(doctor.getClinicName())
                .consultationFee(doctor.getConsultationFee())
                .averageRating(doctor.getAverageRating())
                .totalReviews(doctor.getTotalReviews())
                .experienceYears(doctor.getExperienceYears())
                .verified(doctor.isVerified())
                .location(location)
                .build();
    }
}
