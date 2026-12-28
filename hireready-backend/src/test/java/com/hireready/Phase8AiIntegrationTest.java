package com.hireready;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.dto.auth.RegisterStudentRequest;
import com.hireready.dto.interview.GenerateQuestionsRequest;
import com.hireready.dto.interview.SubmitAttemptRequest;
import com.hireready.entity.*;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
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

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Phase8AiIntegrationTest {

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
    @Autowired private SkillRecommendationRepository recommendationRepository;
    @Autowired private InterviewResultRepository interviewResultRepository;
    @Autowired private InterviewQuestionRepository interviewQuestionRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Job targetJob;

    @BeforeEach
    void setUp() {
        interviewResultRepository.deleteAll();
        interviewQuestionRepository.deleteAll();
        recommendationRepository.deleteAll();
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

        Skill java = skillRepository.save(Skill.builder().name("Java").canonicalKey("java").category(SkillCategory.LANGUAGE).skillFamily("JVM").aliasesJson("[\"Java\"]").build());
        skillRepository.save(Skill.builder().name("React.js").canonicalKey("react-js").category(SkillCategory.FRAMEWORK).skillFamily("REACT").aliasesJson("[\"React\",\"React.js\"]").build());
        skillRepository.save(Skill.builder().name("SQL").canonicalKey("sql").category(SkillCategory.DATABASE).skillFamily("SQL").aliasesJson("[\"SQL\"]").build());
        Skill springBoot = skillRepository.save(Skill.builder().name("Spring Boot").canonicalKey("spring-boot").category(SkillCategory.FRAMEWORK).skillFamily("SPRING").aliasesJson("[\"Spring Boot\"]").build());
        Skill mysql = skillRepository.save(Skill.builder().name("MySQL").canonicalKey("mysql").category(SkillCategory.DATABASE).skillFamily("SQL").aliasesJson("[\"MySQL\"]").build());

        User recUser = userRepository.save(User.builder()
                .fullName("Rec").email("rec@ai.test").passwordHash(passwordEncoder.encode("Pass@123"))
                .role(Role.RECRUITER).isActive(true).build());
        RecruiterProfile rp = recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(recUser).companyName("TechCorp").approvalStatus(ApprovalStatus.APPROVED).build());

        Job job = Job.builder().recruiter(rp).title("Java Backend Developer").description("Spring & MySQL")
                .location("Bengaluru").status(JobStatus.OPEN).minCgpa(new BigDecimal("7.0")).build();
        job.setRequirements(List.of(
                JobRequirement.builder().job(job).skill(java).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(springBoot).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(mysql).weight(BigDecimal.ONE).build()));
        targetJob = jobRepository.save(job);
    }

    @Test
    void pdfUploadExtractsSkillsRanksJobsAndGeneratesInterviewQuestions() throws Exception {
        // 1. Register student
        RegisterStudentRequest reg = RegisterStudentRequest.builder()
                .fullName("Dev Student").email("dev@ai.test").password("Student@123")
                .collegeName("NIT").degree("B.Tech").branch("CSE").graduationYear(2026)
                .cgpa(new BigDecimal("8.5")).build();
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated()).andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // 2. Build a real PDF using PDFBox containing skills & sections
        byte[] pdfBytes = createResumePdf(List.of(
                "Dev Student - dev@ai.test - github.com/dev",
                "TECHNICAL SKILLS",
                "Java, React.js, SQL",
                "EDUCATION",
                "B.Tech CSE, NIT 2026, CGPA 8.5",
                "PROJECTS",
                "Built Placement Portal improving efficiency by 40%"));

        mockMvc.perform(multipart("/api/v1/student/resumes")
                        .file(new MockMultipartFile("file", "dev.pdf", "application/pdf", pdfBytes))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.qualityScore").isNumber())
                .andExpect(jsonPath("$.data.skills.length()").value(3));

        // 3. Matching endpoint returns ranked job with exact + family-weighted score
        // Required: Java(1.0), Spring Boot(0.0), MySQL(0.6 related to SQL) => exact 33%, weighted 53%
        mockMvc.perform(get("/api/v1/student/matching/jobs")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].jobId").value(targetJob.getId()))
                .andExpect(jsonPath("$.data[0].exactMatchScore").value(33.0))
                .andExpect(jsonPath("$.data[0].weightedScore").value(53.0))
                .andExpect(jsonPath("$.data[0].missingSkills.length()").value(2));

        // 4. Generate recommendations for missing skills
        mockMvc.perform(post("/api/v1/student/matching/jobs/{jobId}/generate-recommendations", targetJob.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.created").value(2));

        // 5. Generate AI aptitude MCQ question & grade an attempt
        MvcResult genRes = mockMvc.perform(post("/api/v1/student/interview/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(GenerateQuestionsRequest.builder()
                                .category(QuestionCategory.APTITUDE).topic("Quantitative")
                                .difficulty(DifficultyLevel.EASY).count(1).build())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].correctOption").value("B"))
                .andReturn();
        long qId = objectMapper.readTree(genRes.getResponse().getContentAsString())
                .path("data").path(0).path("id").asLong();

        mockMvc.perform(post("/api/v1/student/interview/attempt")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmitAttemptRequest(qId, "B", null))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isCorrect").value(true))
                .andExpect(jsonPath("$.data.scoreAwarded").value(100.0));

        // 6. Generate resume-based question using extracted skills
        mockMvc.perform(post("/api/v1/student/interview/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(GenerateQuestionsRequest.builder()
                                .category(QuestionCategory.RESUME_BASED).difficulty(DifficultyLevel.MEDIUM).count(1).build())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data[0].category").value("RESUME_BASED"));
    }

    private byte[] createResumePdf(List<String> lines) throws Exception {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.beginText();
                cs.newLineAtOffset(50, 720);
                for (String line : lines) {
                    cs.showText(line);
                    cs.newLineAtOffset(0, -18);
                }
                cs.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}
