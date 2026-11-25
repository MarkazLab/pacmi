
package com.jobmatch.core_api.candidate.service;

import com.jobmatch.core_api.candidate.dto.CandidateProfileRequest;
import com.jobmatch.core_api.candidate.dto.CandidateProfileResponse;
import com.jobmatch.core_api.candidate.entity.CandidateProfile;
import com.jobmatch.core_api.candidate.repository.CandidateProfileRepository;
import com.jobmatch.core_api.common.exception.ResourceNotFoundException;
import com.jobmatch.core_api.user.entity.AppUser;
import com.jobmatch.core_api.user.repository.AppUserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CandidateService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final AppUserRepository appUserRepository;

    public CandidateService(
            CandidateProfileRepository candidateProfileRepository,
            AppUserRepository appUserRepository) {
        this.candidateProfileRepository = candidateProfileRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public CandidateProfileResponse createProfile(
            UUID userId,
            CandidateProfileRequest request) {

        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable : " + userId));

        if (candidateProfileRepository.existsByUserId(userId)) {
            throw new IllegalStateException(
                    "Un profil candidat existe déjà pour cet utilisateur.");
        }

        CandidateProfile profile = new CandidateProfile();

        profile.setUser(user);
        profile.setHeadline(request.headline());
        profile.setLocation(request.location());
        profile.setProfessionalSummary(request.professionalSummary());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setLinkedinUrl(request.linkedinUrl());
        profile.setPortfolioUrl(request.portfolioUrl());

        CandidateProfile savedProfile =
                candidateProfileRepository.save(profile);

        return toResponse(savedProfile);
    }

    public CandidateProfileResponse getProfile(UUID profileId) {

        CandidateProfile profile = candidateProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil candidat introuvable : " + profileId));

        return toResponse(profile);
    }

    public CandidateProfileResponse getProfileByUserId(UUID userId) {

        CandidateProfile profile =
                candidateProfileRepository.findByUserId(userId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Aucun profil trouvé pour cet utilisateur."));

        return toResponse(profile);
    }

    private CandidateProfileResponse toResponse(CandidateProfile profile) {

        return new CandidateProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getHeadline(),
                profile.getLocation(),
                profile.getProfessionalSummary(),
                profile.getYearsOfExperience(),
                profile.getLinkedinUrl(),
                profile.getPortfolioUrl(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }


        @Transactional
        public CandidateProfileResponse updateProfileByUserId(
                UUID userId,
                CandidateProfileRequest request) {

        CandidateProfile profile = candidateProfileRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil candidat introuvable."
                ));

        profile.setHeadline(request.headline());
        profile.setLocation(request.location());
        profile.setProfessionalSummary(request.professionalSummary());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setLinkedinUrl(request.linkedinUrl());
        profile.setPortfolioUrl(request.portfolioUrl());

        CandidateProfile updatedProfile =
                candidateProfileRepository.save(profile);

        return new CandidateProfileResponse(
                updatedProfile.getId(),
                updatedProfile.getUser().getId(),
                updatedProfile.getHeadline(),
                updatedProfile.getLocation(),
                updatedProfile.getProfessionalSummary(),
                updatedProfile.getYearsOfExperience(),
                updatedProfile.getLinkedinUrl(),
                updatedProfile.getPortfolioUrl(),
                updatedProfile.getCreatedAt(),
                updatedProfile.getUpdatedAt()
        );
        }


        @Transactional
        public CandidateProfileResponse patchProfileByUserId(
                UUID userId,
                CandidateProfileRequest request) {

        CandidateProfile profile = candidateProfileRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil candidat introuvable."
                ));

        if (request.headline() != null) {
                profile.setHeadline(request.headline());
        }

        if (request.location() != null) {
                profile.setLocation(request.location());
        }

        if (request.professionalSummary() != null) {
                profile.setProfessionalSummary(request.professionalSummary());
        }

        if (request.yearsOfExperience() != null) {
                profile.setYearsOfExperience(request.yearsOfExperience());
        }

        if (request.linkedinUrl() != null) {
                profile.setLinkedinUrl(request.linkedinUrl());
        }

        if (request.portfolioUrl() != null) {
                profile.setPortfolioUrl(request.portfolioUrl());
        }

        CandidateProfile updatedProfile =
                candidateProfileRepository.save(profile);

        return new CandidateProfileResponse(
                updatedProfile.getId(),
                updatedProfile.getUser().getId(),
                updatedProfile.getHeadline(),
                updatedProfile.getLocation(),
                updatedProfile.getProfessionalSummary(),
                updatedProfile.getYearsOfExperience(),
                updatedProfile.getLinkedinUrl(),
                updatedProfile.getPortfolioUrl(),
                updatedProfile.getCreatedAt(),
                updatedProfile.getUpdatedAt()
        );
        }


}
