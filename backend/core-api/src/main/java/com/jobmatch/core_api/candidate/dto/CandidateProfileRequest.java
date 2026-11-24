
package com.jobmatch.core_api.candidate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CandidateProfileRequest(

    @Size(max = 255)
    String headline,

    @Size(max = 255)
    String location,

    String professionalSummary,

    @DecimalMin("0.0")
    @Digits(integer = 3, fraction = 1)
    BigDecimal yearsOfExperience,

    @Size(max = 500)
    String linkedinUrl,

    @Size(max = 500)
    String portfolioUrl

) {}
