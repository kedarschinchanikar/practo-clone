package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.DoctorDto.*;
import com.practo.appointmentsystem.entity.DoctorProfile;
import com.practo.appointmentsystem.entity.Role;
import com.practo.appointmentsystem.entity.User;
import com.practo.appointmentsystem.exception.BadRequestException;
import com.practo.appointmentsystem.exception.ResourceNotFoundException;
import com.practo.appointmentsystem.repository.DoctorProfileRepository;
import com.practo.appointmentsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProfileResponse createProfile(String email, CreateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.DOCTOR) {
            throw new BadRequestException("Only users with DOCTOR role can create a doctor profile");
        }

        if (doctorProfileRepository.findByUserId(user.getId()).isPresent()) {
            throw new BadRequestException("Doctor profile already exists");
        }

        DoctorProfile profile = DoctorProfile.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .experienceYears(request.getExperienceYears())
                .consultationFee(request.getConsultationFee())
                .bio(request.getBio())
                .clinicName(request.getClinicName())
                .clinicAddress(request.getClinicAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        profile = doctorProfileRepository.save(profile);
        return toProfileResponse(profile);
    }

    @Transactional
    @CacheEvict(value = "doctorProfile", key = "#doctorId")
    public ProfileResponse updateProfile(Long doctorId, String email, CreateProfileRequest request) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        if (!profile.getUser().getEmail().equals(email)) {
            throw new BadRequestException("You can only update your own profile");
        }

        profile.setSpecialization(request.getSpecialization());
        profile.setQualification(request.getQualification());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setConsultationFee(request.getConsultationFee());
        profile.setBio(request.getBio());
        profile.setClinicName(request.getClinicName());
        profile.setClinicAddress(request.getClinicAddress());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setPincode(request.getPincode());
        profile.setLatitude(request.getLatitude());
        profile.setLongitude(request.getLongitude());

        profile = doctorProfileRepository.save(profile);
        return toProfileResponse(profile);
    }

    @Cacheable(value = "doctorProfile", key = "#doctorId")
    @Transactional(readOnly = true)
    public ProfileResponse getDoctorProfile(Long doctorId) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return toProfileResponse(profile);
    }

    @Transactional(readOnly = true)
    public Page<SearchResult> searchDoctors(SearchRequest request) {
        Sort sort = request.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(request.getSortBy()).ascending()
                : Sort.by(request.getSortBy()).descending();

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Page<DoctorProfile> doctors = doctorProfileRepository.searchDoctors(
                request.getSpecialization(),
                request.getCity(),
                request.getName(),
                request.getMaxFee(),
                request.getMinRating(),
                pageable);

        return doctors.map(this::toSearchResult);
    }

    private ProfileResponse toProfileResponse(DoctorProfile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .fullName(profile.getUser().getFullName())
                .email(profile.getUser().getEmail())
                .phone(profile.getUser().getPhone())
                .specialization(profile.getSpecialization())
                .qualification(profile.getQualification())
                .experienceYears(profile.getExperienceYears())
                .consultationFee(profile.getConsultationFee())
                .bio(profile.getBio())
                .clinicName(profile.getClinicName())
                .clinicAddress(profile.getClinicAddress())
                .city(profile.getCity())
                .state(profile.getState())
                .pincode(profile.getPincode())
                .averageRating(profile.getAverageRating())
                .totalReviews(profile.getTotalReviews())
                .verified(profile.isVerified())
                .profileImageUrl(profile.getUser().getProfileImageUrl())
                .build();
    }

    private SearchResult toSearchResult(DoctorProfile profile) {
        return SearchResult.builder()
                .id(profile.getId())
                .fullName(profile.getUser().getFullName())
                .specialization(profile.getSpecialization())
                .city(profile.getCity())
                .clinicName(profile.getClinicName())
                .consultationFee(profile.getConsultationFee())
                .averageRating(profile.getAverageRating())
                .totalReviews(profile.getTotalReviews())
                .experienceYears(profile.getExperienceYears())
                .profileImageUrl(profile.getUser().getProfileImageUrl())
                .verified(profile.isVerified())
                .build();
    }
}
