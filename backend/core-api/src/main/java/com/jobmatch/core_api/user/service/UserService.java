
package com.jobmatch.core_api.user.service;

import com.jobmatch.core_api.candidate.entity.CandidateProfile;
import com.jobmatch.core_api.candidate.repository.CandidateProfileRepository;
import com.jobmatch.core_api.common.exception.EmailAlreadyUsedException;
import com.jobmatch.core_api.common.exception.ResourceNotFoundException;
import com.jobmatch.core_api.user.dto.RegisterRequest;
import com.jobmatch.core_api.user.dto.UserResponse;
import com.jobmatch.core_api.user.entity.AppUser;
import com.jobmatch.core_api.user.entity.UserRole;
import com.jobmatch.core_api.user.repository.AppUserRepository;
import com.jobmatch.core_api.user.dto.AuthResponse;
import com.jobmatch.core_api.user.dto.LoginRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(
            AppUserRepository appUserRepository,
            CandidateProfileRepository candidateProfileRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.appUserRepository = appUserRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        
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

    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        AppUser user = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        ));

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiration(),
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
