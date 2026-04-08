package com.practo.appointmentsystem.search;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.math.BigDecimal;

/**
 * Elasticsearch document for fast doctor search.
 * Synced from MySQL via application events or a scheduled job.
 */
@Document(indexName = "doctors")
@Setting(shards = 2, replicas = 1)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorSearchDocument {

    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String fullName;

    @Field(type = FieldType.Keyword)
    private String specialization;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String qualification;

    @Field(type = FieldType.Keyword)
    private String city;

    @Field(type = FieldType.Keyword)
    private String state;

    @Field(type = FieldType.Text)
    private String clinicName;

    @Field(type = FieldType.Double)
    private BigDecimal consultationFee;

    @Field(type = FieldType.Double)
    private BigDecimal averageRating;

    @Field(type = FieldType.Integer)
    private int totalReviews;

    @Field(type = FieldType.Integer)
    private int experienceYears;

    @Field(type = FieldType.Boolean)
    private boolean verified;

    @GeoPointField
    private GeoPoint location;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeoPoint {
        private double lat;
        private double lon;
    }
}
