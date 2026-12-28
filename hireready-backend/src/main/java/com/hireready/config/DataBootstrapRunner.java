package com.hireready.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.entity.*;
import com.hireready.entity.enums.*;
import com.hireready.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Idempotent development data seeder. Ensures skills taxonomy, demo accounts,
 * sample jobs, and curated interview questions exist when booting against an empty DB.
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataBootstrapRunner implements CommandLineRunner {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobRepository jobRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (skillRepository.count() == 0) {
            try (InputStream is = new ClassPathResource("skills-taxonomy.json").getInputStream()) {
                JsonNode arr = objectMapper.readTree(is);
                for (JsonNode n : arr) {
                    skillRepository.save(Skill.builder()
                            .name(n.path("name").asText())
                            .canonicalKey(n.path("canonicalKey").asText())
                            .category(SkillCategory.valueOf(n.path("category").asText()))
                            .skillFamily(n.path("family").asText(null))
                            .aliasesJson(objectMapper.writeValueAsString(n.path("aliases")))
                            .build());
                }
                log.info("Bootstrapped {} skills from skills-taxonomy.json", skillRepository.count());
            }
        }

        if (userRepository.count() == 0) {
            User admin = userRepository.save(User.builder()
                    .fullName("Placement Admin")
                    .email("admin@hireready.edu")
                    .passwordHash(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN).isActive(true).build());

            User rec1User = userRepository.save(User.builder()
                    .fullName("Priya Nair")
                    .email("recruiter@techcorp.com")
                    .passwordHash(passwordEncoder.encode("Recruiter@123"))
                    .role(Role.RECRUITER).isActive(true).build());

            User rec2User = userRepository.save(User.builder()
                    .fullName("Rohan Mehta")
                    .email("hr@cloudnova.io")
                    .passwordHash(passwordEncoder.encode("Recruiter@123"))
                    .role(Role.RECRUITER).isActive(true).build());

            User stuUser = userRepository.save(User.builder()
                    .fullName("Aarav Sharma")
                    .email("aarav.sharma@college.edu")
                    .passwordHash(passwordEncoder.encode("Student@123"))
                    .role(Role.STUDENT).isActive(true).build());

            studentProfileRepository.save(StudentProfile.builder()
                    .user(stuUser).rollNumber("CS2026-042")
                    .collegeName("National Institute of Technology")
                    .degree("B.Tech").branch("CSE").graduationYear(2026)
                    .cgpa(new BigDecimal("8.45")).phone("+91-9876543210")
                    .bio("Final-year CSE student focused on full-stack Java & React engineering.")
                    .readinessScore(BigDecimal.ZERO).build());

            RecruiterProfile rp1 = recruiterProfileRepository.save(RecruiterProfile.builder()
                    .user(rec1User).companyName("TechCorp Solutions")
                    .companyWebsite("https://techcorp.example.com")
                    .industry("Information Technology").companySize("500-1000")
                    .location("Bengaluru, India").designation("Senior Technical Recruiter")
                    .approvalStatus(ApprovalStatus.APPROVED).approvedBy(admin)
                    .approvedAt(LocalDateTime.now()).build());

            recruiterProfileRepository.save(RecruiterProfile.builder()
                    .user(rec2User).companyName("CloudNova Labs")
                    .companyWebsite("https://cloudnova.example.com")
                    .industry("Cloud & DevOps").companySize("100-500")
                    .location("Hyderabad, India").designation("Campus Hiring Lead")
                    .approvalStatus(ApprovalStatus.PENDING).build());

            createSeedJob(rp1, "Full Stack Java Developer",
                    "Build scalable web applications using Java, Spring Boot, MySQL, React.js, and Microservices.",
                    "Bengaluru, India", WorkMode.HYBRID, JobType.FULL_TIME,
                    new BigDecimal("700000"), new BigDecimal("1200000"), new BigDecimal("7.00"),
                    List.of("java", "spring-boot", "mysql", "react-js", "microservices"));

            createSeedJob(rp1, "Frontend React Developer",
                    "Craft modern responsive SaaS dashboards with React.js, JavaScript, HTML, CSS, and Git.",
                    "Pune, India", WorkMode.REMOTE, JobType.FULL_TIME,
                    new BigDecimal("600000"), new BigDecimal("1000000"), new BigDecimal("6.50"),
                    List.of("html", "css", "javascript", "react-js", "git"));

            log.info("Bootstrapped demo users, profiles, and jobs.");
        }

        if (interviewQuestionRepository.count() == 0) {
            interviewQuestionRepository.saveAll(List.of(
                    InterviewQuestion.builder()
                            .category(QuestionCategory.TECHNICAL).topic("Java").difficulty(DifficultyLevel.MEDIUM)
                            .questionText("What is the difference between HashMap and ConcurrentHashMap in Java?")
                            .sampleAnswer("HashMap is not thread-safe and allows one null key. ConcurrentHashMap is thread-safe using fine-grained bucket locking/CAS and forbids null keys/values.")
                            .explanation("Prefer ConcurrentHashMap in concurrent Spring services.")
                            .source(QuestionSource.CURATED).build(),
                    InterviewQuestion.builder()
                            .category(QuestionCategory.TECHNICAL).topic("Spring Boot").companyName("TechCorp Solutions").difficulty(DifficultyLevel.MEDIUM)
                            .questionText("How does Spring Boot auto-configuration work?")
                            .sampleAnswer("Via @EnableAutoConfiguration, Spring Boot checks AutoConfiguration.imports and activates beans conditionally using @ConditionalOnClass/@ConditionalOnMissingBean.")
                            .explanation("Allows convention-over-configuration while letting developers override defaults.")
                            .source(QuestionSource.CURATED).build(),
                    InterviewQuestion.builder()
                            .category(QuestionCategory.TECHNICAL).topic("React.js").difficulty(DifficultyLevel.EASY)
                            .questionText("Explain the purpose of the dependency array in React useEffect.")
                            .sampleAnswer("Omit to run after every render, pass [] to run once on mount, or list values to re-run when any dependency changes.")
                            .explanation("Avoids unnecessary effects and stale closures.")
                            .source(QuestionSource.CURATED).build(),
                    InterviewQuestion.builder()
                            .category(QuestionCategory.APTITUDE).topic("Quantitative").difficulty(DifficultyLevel.EASY)
                            .questionText("A train 150 m long passes a pole in 15 seconds. What is its speed in km/h?")
                            .optionsJson("[\"30 km/h\",\"36 km/h\",\"45 km/h\",\"54 km/h\"]").correctOption("B")
                            .sampleAnswer("36 km/h")
                            .explanation("150/15 = 10 m/s; 10 * 18/5 = 36 km/h.")
                            .source(QuestionSource.CURATED).build(),
                    InterviewQuestion.builder()
                            .category(QuestionCategory.LOGICAL_REASONING).topic("Number Series").difficulty(DifficultyLevel.EASY)
                            .questionText("Find the next number in the series: 2, 6, 12, 20, 30, ?")
                            .optionsJson("[\"36\",\"40\",\"42\",\"48\"]").correctOption("C")
                            .sampleAnswer("42")
                            .explanation("Differences are +4, +6, +8, +10, so next is +12 => 42.")
                            .source(QuestionSource.CURATED).build()
            ));
        }
    }

    private void createSeedJob(RecruiterProfile rp, String title, String desc, String loc,
                               WorkMode mode, JobType type, BigDecimal minSal, BigDecimal maxSal,
                               BigDecimal minCgpa, List<String> skillKeys) {
        Job job = Job.builder()
                .recruiter(rp).title(title).description(desc).location(loc)
                .workMode(mode).jobType(type).salaryMin(minSal).salaryMax(maxSal)
                .minCgpa(minCgpa).eligibleBranches("[\"CSE\",\"IT\",\"ECE\"]")
                .eligibleGradYears("[2026,2027]").applicationDeadline(LocalDate.now().plusMonths(6))
                .status(JobStatus.OPEN).build();
        for (Skill s : skillRepository.findByCanonicalKeyIn(skillKeys)) {
            job.getRequirements().add(JobRequirement.builder()
                    .job(job).skill(s).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build());
        }
        jobRepository.save(job);
    }
}
