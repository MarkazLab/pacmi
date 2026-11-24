
package com.jobmatch.core_api.user.dto;

import com.jobmatch.core_api.user.entity.UserRole;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String firstName,
    String lastName,
    UserRole role,
    Instant createdAt
) {}
