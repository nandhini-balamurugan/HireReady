package com.hireready.service.impl;

import com.hireready.common.exception.ConflictException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.auth.*;
import com.hireready.entity.Notification;
import com.hireready.entity.RecruiterProfile;
import com.hireready.entity.StudentProfile;
import com.hireready.entity.User;
import com.hireready.entity.enums.ApprovalStatus;
import com.hireready.entity.enums.NotificationType;
import com.hireready.entity.enums.Role;
import com.hireready.repository.NotificationRepository;
import com.hireready.repository.RecruiterProfileRepository;
import com.hireready.repository.StudentProfileRepository;
import com.hireready.repository.UserRepository;
import com.hireready.security.JwtService;
import com.hireready.security.UserPrincipal;
import com.hireready.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = userRepository.save(User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .isActive(true)
                .build());

        StudentProfile profile = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .rollNumber(request.getRollNumber())
                .collegeName(request.getCollegeName().trim())
                .degree(request.getDegree().trim())
                .branch(request.getBranch().trim())
                .graduationYear(request.getGraduationYear())
                .cgpa(request.getCgpa())
                .phone(request.getPhone())
                .build());

        return buildAuthResponse(user, profile.getId(), null, null);
    }

    @Override
    @Transactional
    public AuthResponse registerRecruiter(RegisterRecruiterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = userRepository.save(User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.RECRUITER)
                .isActive(true)
                .build());

        RecruiterProfile profile = recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(user)
                .companyName(request.getCompanyName().trim())
                .companyWebsite(request.getCompanyWebsite())
                .industry(request.getIndustry())
                .companySize(request.getCompanySize())
                .location(request.getLocation())
                .designation(request.getDesignation())
                .companyDescription(request.getCompanyDescription())
                .approvalStatus(ApprovalStatus.PENDING)
                .build());

        // Notify administrators so pending recruiters appear in their approval queue
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            notificationRepository.save(Notification.builder()
                    .user(admin)
                    .title("New Recruiter Registration")
                    .message(profile.getCompanyName() + " (" + user.getFullName() + ") is awaiting approval.")
                    .type(NotificationType.RECRUITER_APPROVAL)
                    .referenceId(profile.getId())
                    .isRead(false)
                    .build());
        }

        return buildAuthResponse(user, null, profile.getId(), profile.getApprovalStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword()));

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserSummaryResponse summary = toUserSummary(user);
        UserPrincipal principal = new UserPrincipal(user);
        return AuthResponse.builder()
                .accessToken(jwtService.generateToken(principal))
                .expiresInMs(jwtService.getExpirationMs())
                .user(summary)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
        return toUserSummary(user);
    }

    private AuthResponse buildAuthResponse(
            User user, Long studentProfileId, Long recruiterProfileId, ApprovalStatus approvalStatus) {
        UserPrincipal principal = new UserPrincipal(user);
        UserSummaryResponse summary = UserSummaryResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .studentProfileId(studentProfileId)
                .recruiterProfileId(recruiterProfileId)
                .recruiterApprovalStatus(approvalStatus)
                .build();

        return AuthResponse.builder()
                .accessToken(jwtService.generateToken(principal))
                .expiresInMs(jwtService.getExpirationMs())
                .user(summary)
                .build();
    }

    private UserSummaryResponse toUserSummary(User user) {
        Long studentProfileId = null;
        Long recruiterProfileId = null;
        ApprovalStatus approvalStatus = null;

        if (user.getRole() == Role.STUDENT) {
            studentProfileId = studentProfileRepository.findByUserId(user.getId())
                    .map(StudentProfile::getId)
                    .orElse(null);
        } else if (user.getRole() == Role.RECRUITER) {
            RecruiterProfile rp = recruiterProfileRepository.findByUserId(user.getId()).orElse(null);
            if (rp != null) {
                recruiterProfileId = rp.getId();
                approvalStatus = rp.getApprovalStatus();
            }
        }

        return UserSummaryResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .studentProfileId(studentProfileId)
                .recruiterProfileId(recruiterProfileId)
                .recruiterApprovalStatus(approvalStatus)
                .build();
    }
}
