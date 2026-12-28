package com.hireready.service;

import com.hireready.dto.auth.*;

public interface AuthService {
    AuthResponse registerStudent(RegisterStudentRequest request);
    AuthResponse registerRecruiter(RegisterRecruiterRequest request);
    AuthResponse login(LoginRequest request);
    UserSummaryResponse getCurrentUser(String email);
}
