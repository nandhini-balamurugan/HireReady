package com.hireready;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.dto.auth.LoginRequest;
import com.hireready.dto.auth.RegisterRecruiterRequest;
import com.hireready.dto.auth.RegisterStudentRequest;
import com.hireready.entity.User;
import com.hireready.entity.enums.Role;
import com.hireready.repository.NotificationRepository;
import com.hireready.repository.RecruiterProfileRepository;
import com.hireready.repository.StudentProfileRepository;
import com.hireready.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User adminUser;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        recruiterProfileRepository.deleteAll();
        studentProfileRepository.deleteAll();
        userRepository.deleteAll();

        adminUser = userRepository.save(User.builder()
                .fullName("Test Admin")
                .email("admin@test.edu")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .isActive(true)
                .build());
    }

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"));
    }

    @Test
    void registerStudentLoginAndAccessMe() throws Exception {
        RegisterStudentRequest reg = RegisterStudentRequest.builder()
                .fullName("Ananya Verma")
                .email("ananya@college.edu")
                .password("Student@123")
                .collegeName("NIT Surathkal")
                .degree("B.Tech")
                .branch("CSE")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.75"))
                .build();

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.role").value("STUDENT"))
                .andExpect(jsonPath("$.data.user.studentProfileId").isNumber())
                .andReturn();

        // Duplicate email rejected with 409
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        // Login with valid credentials
        LoginRequest login = new LoginRequest("ananya@college.edu", "Student@123");
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        JsonNode body = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = body.path("data").path("accessToken").asText();

        // /auth/me succeeds with valid JWT
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("ananya@college.edu"))
                .andExpect(jsonPath("$.data.role").value("STUDENT"));

        // Student cannot access admin namespace -> 403
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        // Password is stored BCrypt-hashed, never plaintext
        User saved = userRepository.findByEmailIgnoreCase("ananya@college.edu").orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$2a$").isNotEqualTo("Student@123");
        assertThat(regResult.getResponse().getContentAsString()).doesNotContain("passwordHash");
    }

    @Test
    void registerRecruiterCreatesPendingProfileAndNotifiesAdmin() throws Exception {
        RegisterRecruiterRequest reg = RegisterRecruiterRequest.builder()
                .fullName("Vikram Rao")
                .email("vikram@acmecorp.com")
                .password("Recruiter@123")
                .companyName("Acme Corp")
                .industry("FinTech")
                .location("Mumbai")
                .build();

        mockMvc.perform(post("/api/v1/auth/register/recruiter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.role").value("RECRUITER"))
                .andExpect(jsonPath("$.data.user.recruiterApprovalStatus").value("PENDING"));

        assertThat(notificationRepository.countByUserIdAndIsReadFalse(adminUser.getId())).isEqualTo(1L);
    }

    @Test
    void unauthorizedAndValidationErrorsReturnCleanJson() throws Exception {
        // Missing token -> 401
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Wrong password -> 401
        LoginRequest badLogin = new LoginRequest("admin@test.edu", "WrongPassword");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Invalid registration payload -> 400 with field errors
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }
}
