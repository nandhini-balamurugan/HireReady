package com.hireready;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.dto.admin.UpdateRecruiterApprovalRequest;
import com.hireready.dto.auth.LoginRequest;
import com.hireready.dto.auth.RegisterRecruiterRequest;
import com.hireready.dto.auth.RegisterStudentRequest;
import com.hireready.dto.job.CreateJobRequest;
import com.hireready.dto.job.JobRequirementRequest;
import com.hireready.dto.recruiter.UpdateApplicationStatusRequest;
import com.hireready.entity.Skill;
import com.hireready.entity.User;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Phase5WorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private ExtractedSkillRepository extractedSkillRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private JobRequirementRepository jobRequirementRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Skill javaSkill;
    private Skill reactSkill;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        notificationRepository.deleteAll();
        applicationRepository.deleteAll();
        jobRequirementRepository.deleteAll();
        jobRepository.deleteAll();
        extractedSkillRepository.deleteAll();
        resumeRepository.deleteAll();
        recruiterProfileRepository.deleteAll();
        studentProfileRepository.deleteAll();
        userRepository.deleteAll();
        skillRepository.deleteAll();

        javaSkill = skillRepository.save(Skill.builder()
                .name("Java").canonicalKey("java").category(SkillCategory.LANGUAGE).skillFamily("JVM").build());
        reactSkill = skillRepository.save(Skill.builder()
                .name("React.js").canonicalKey("react-js").category(SkillCategory.FRAMEWORK).skillFamily("REACT").build());

        userRepository.save(User.builder()
                .fullName("Admin User")
                .email("admin@hireready.test")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .isActive(true)
                .build());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@hireready.test", "Admin@123"))))
                .andExpect(status().isOk())
                .andReturn();
        adminToken = objectMapper.readTree(login.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    void fullPlacementWorkflowWorksEndToEnd() throws Exception {
        // 1. Register recruiter (PENDING)
        RegisterRecruiterRequest recReg = RegisterRecruiterRequest.builder()
                .fullName("Priya HR")
                .email("priya@techcorp.test")
                .password("Recruiter@123")
                .companyName("TechCorp")
                .industry("IT")
                .location("Bengaluru")
                .build();
        MvcResult recRes = mockMvc.perform(post("/api/v1/auth/register/recruiter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recReg)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode recJson = objectMapper.readTree(recRes.getResponse().getContentAsString());
        String recruiterToken = recJson.path("data").path("accessToken").asText();
        long recruiterId = recJson.path("data").path("user").path("recruiterProfileId").asLong();

        // 2. Unapproved recruiter blocked from posting a job
        CreateJobRequest jobReq = CreateJobRequest.builder()
                .title("Full Stack Java Developer")
                .description("Build scalable APIs and React dashboards")
                .location("Bengaluru")
                .workMode(WorkMode.HYBRID)
                .jobType(JobType.FULL_TIME)
                .minCgpa(new BigDecimal("7.0"))
                .eligibleBranches(List.of("CSE", "IT"))
                .eligibleGradYears(List.of(2026))
                .requirements(List.of(
                        JobRequirementRequest.builder().skillId(javaSkill.getId()).build(),
                        JobRequirementRequest.builder().skillId(reactSkill.getId()).build()))
                .build();

        mockMvc.perform(post("/api/v1/recruiter/jobs")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isBadRequest());

        // 3. Admin approves recruiter
        mockMvc.perform(patch("/api/v1/admin/recruiters/{id}/approval", recruiterId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateRecruiterApprovalRequest(ApprovalStatus.APPROVED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"));

        // 4. Approved recruiter posts job
        MvcResult jobRes = mockMvc.perform(post("/api/v1/recruiter/jobs")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Full Stack Java Developer"))
                .andExpect(jsonPath("$.data.eligibleBranches[0]").value("CSE"))
                .andExpect(jsonPath("$.data.eligibleGradYears[0]").value(2026))
                .andReturn();
        long jobId = objectMapper.readTree(jobRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 5. Public job search finds the posted job
        mockMvc.perform(get("/api/v1/jobs").param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(jobId));

        // 6. Register student
        RegisterStudentRequest stuReg = RegisterStudentRequest.builder()
                .fullName("Aarav Sharma")
                .email("aarav@college.test")
                .password("Student@123")
                .collegeName("NIT")
                .degree("B.Tech")
                .branch("CSE")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.50"))
                .build();
        MvcResult stuRes = mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stuReg)))
                .andExpect(status().isCreated())
                .andReturn();
        String studentToken = objectMapper.readTree(stuRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // 7. Reject fake non-PDF file content (magic byte check)
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", "not actually a pdf".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/student/resumes")
                        .file(fakePdf)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest());

        // 8. Upload valid PDF resume
        byte[] minimalPdf = "%PDF-1.4\n1 0 obj <<>> endobj\ntrailer <<>>\n%%EOF".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "aarav-resume.pdf", "application/pdf", minimalPdf);
        MvcResult uploadRes = mockMvc.perform(multipart("/api/v1/student/resumes")
                        .file(validPdf)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isActive").value(true))
                .andReturn();
        long resumeId = objectMapper.readTree(uploadRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 9. Student applies to job (and duplicate apply returns 409)
        MvcResult appRes = mockMvc.perform(post("/api/v1/student/jobs/{jobId}/apply", jobId)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("APPLIED"))
                .andExpect(jsonPath("$.data.missingSkills[0]").value("Java"))
                .andReturn();
        long applicationId = objectMapper.readTree(appRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/student/jobs/{jobId}/apply", jobId)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isConflict());

        // 10. Recruiter views candidates, downloads resume, and shortlists candidate
        mockMvc.perform(get("/api/v1/recruiter/jobs/{jobId}/candidates", jobId)
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].studentEmail").value("aarav@college.test"));

        mockMvc.perform(get("/api/v1/recruiter/resumes/{resumeId}/download", resumeId)
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        mockMvc.perform(patch("/api/v1/recruiter/applications/{id}/status", applicationId)
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateApplicationStatusRequest(ApplicationStatus.SHORTLISTED, "Strong profile"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SHORTLISTED"));

        // 11. Student sees unread notifications (resume upload + shortlist update) and marks all read
        MvcResult unreadRes = mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        long unread = objectMapper.readTree(unreadRes.getResponse().getContentAsString())
                .path("data").path("unreadCount").asLong();
        assertThat(unread).isEqualTo(2L);

        mockMvc.perform(patch("/api/v1/notifications/read-all")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());

        // 12. Admin dashboard & placement summary report reflect live database counts
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalStudents").value(1))
                .andExpect(jsonPath("$.data.approvedRecruiters").value(1))
                .andExpect(jsonPath("$.data.openJobs").value(1))
                .andExpect(jsonPath("$.data.totalApplications").value(1))
                .andExpect(jsonPath("$.data.shortlistedCount").value(1));

        mockMvc.perform(get("/api/v1/admin/reports/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.metrics.shortlistedCount").value(1));
    }
}
