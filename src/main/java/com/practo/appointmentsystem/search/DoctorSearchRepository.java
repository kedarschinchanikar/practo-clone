package com.practo.appointmentsystem.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DoctorSearchRepository extends ElasticsearchRepository<DoctorSearchDocument, String> {

    List<DoctorSearchDocument> findBySpecializationAndCity(String specialization, String city);

    List<DoctorSearchDocument> findByFullNameContainingIgnoreCase(String name);

    List<DoctorSearchDocument> findBySpecializationAndAverageRatingGreaterThanEqual(
            String specialization, BigDecimal minRating);

    List<DoctorSearchDocument> findByCityAndVerifiedTrue(String city);
}
