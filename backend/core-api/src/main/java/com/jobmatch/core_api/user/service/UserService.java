
package com.jobmatch.core_api.user.service;

import com.jobmatch.core_api.candidate.entity.CandidateProfile;
import com.jobmatch.core_api.candidate.repository.CandidateProfileRepository;
import com.jobmatch.core_api.common.exception.EmailAlreadyUsedException;
import com.jobmatch.core_api.user.dto.RegisterRequest;
import com.jobmatch.core_api.user.dto.UserResponse;
import com.jobmatch.core_api.user.entity.AppUser;
import com.jobmatch.core_api.user.entity.UserRole;
import com.jobmatch.core_api.user.repository.AppUserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            AppUserRepository appUserRepository,
            CandidateProfileRepository candidateProfileRepository,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String normalizedEmail = request.email().trim().toLowerCase();

        if (appUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyUsedException(normalizedEmail);
        }

        AppUser user = new AppUser();

        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(UserRole.CANDIDATE);
        user.setEnabled(true);

        AppUser savedUser = appUserRepository.save(user);

        CandidateProfile profile = new CandidateProfile();
        profile.setUser(savedUser);

        candidateProfileRepository.save(profile);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }
}
