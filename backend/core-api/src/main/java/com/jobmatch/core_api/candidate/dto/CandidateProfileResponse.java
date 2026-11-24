
package com.jobmatch.core_api.candidate.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CandidateProfileResponse(
    UUID id,
    UUID userId,
    String headline,
    String location,
    String professionalSummary,
    BigDecimal yearsOfExperience,
    String linkedinUrl,
    String portfolioUrl,
    Instant createdAt,
    Instant updatedAt
) {}
