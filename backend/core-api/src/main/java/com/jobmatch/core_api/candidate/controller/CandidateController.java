
package com.jobmatch.core_api.candidate.controller;

import com.jobmatch.core_api.candidate.dto.CandidateProfileRequest;
import com.jobmatch.core_api.candidate.dto.CandidateProfileResponse;
import com.jobmatch.core_api.candidate.service.CandidateService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PatchMapping;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/me")
    public ResponseEntity<CandidateProfileResponse> getMyProfile(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        CandidateProfileResponse profile =
                candidateService.getProfileByUserId(userId);

        return ResponseEntity.ok(profile);
    }


    @PutMapping("/me")
    public ResponseEntity<CandidateProfileResponse> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CandidateProfileRequest request) {

        UUID userId = UUID.fromString(jwt.getSubject());

        CandidateProfileResponse updatedProfile =
                candidateService.updateProfileByUserId(userId, request);

        return ResponseEntity.ok(updatedProfile);
    }


    @PatchMapping("/me")
    public ResponseEntity<CandidateProfileResponse> patchMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CandidateProfileRequest request) {

        UUID userId = UUID.fromString(jwt.getSubject());

        CandidateProfileResponse updatedProfile =
                candidateService.patchProfileByUserId(userId, request);

        return ResponseEntity.ok(updatedProfile);
    }


    

}
