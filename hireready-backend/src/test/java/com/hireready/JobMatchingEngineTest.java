package com.hireready;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.ai.JobMatchingEngine;
import com.hireready.common.JsonHelper;
import com.hireready.dto.matching.JobMatchResponse;
import com.hireready.entity.*;
import com.hireready.entity.enums.RequirementType;
import com.hireready.entity.enums.SkillCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobMatchingEngineTest {

    @Test
    void specExampleProducesExact40AndWeighted52() {
        JobMatchingEngine engine = new JobMatchingEngine(new JsonHelper(new ObjectMapper()));

        Skill java = Skill.builder().id(1L).name("Java").canonicalKey("java").category(SkillCategory.LANGUAGE).skillFamily("JVM").build();
        Skill html = Skill.builder().id(2L).name("HTML").canonicalKey("html").category(SkillCategory.WEB).skillFamily("WEB_CORE").build();
        Skill css = Skill.builder().id(3L).name("CSS").canonicalKey("css").category(SkillCategory.WEB).skillFamily("WEB_CORE").build();
        Skill js = Skill.builder().id(4L).name("JavaScript").canonicalKey("javascript").category(SkillCategory.LANGUAGE).skillFamily("JS_TS").build();
        Skill react = Skill.builder().id(5L).name("React.js").canonicalKey("react-js").category(SkillCategory.FRAMEWORK).skillFamily("REACT").build();
        Skill sql = Skill.builder().id(6L).name("SQL").canonicalKey("sql").category(SkillCategory.DATABASE).skillFamily("SQL").build();
        Skill springBoot = Skill.builder().id(7L).name("Spring Boot").canonicalKey("spring-boot").category(SkillCategory.FRAMEWORK).skillFamily("SPRING").build();
        Skill mysql = Skill.builder().id(8L).name("MySQL").canonicalKey("mysql").category(SkillCategory.DATABASE).skillFamily("SQL").build();
        Skill microservices = Skill.builder().id(9L).name("Microservices").canonicalKey("microservices").category(SkillCategory.CS_FUNDAMENTAL).skillFamily("DISTRIBUTED").build();

        List<Skill> studentSkills = List.of(java, html, css, js, react, sql);
        StudentProfile student = StudentProfile.builder().branch("CSE").graduationYear(2026).cgpa(new BigDecimal("8.2")).build();
        RecruiterProfile recruiter = RecruiterProfile.builder().companyName("TechCorp").build();
        Job job = Job.builder()
                .id(1L).title("Full Stack Java Developer").recruiter(recruiter)
                .minCgpa(new BigDecimal("7.0")).eligibleBranches("[\"CSE\",\"IT\"]").eligibleGradYears("[2026]")
                .build();
        job.setRequirements(List.of(
                JobRequirement.builder().job(job).skill(java).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(springBoot).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(mysql).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(react).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build(),
                JobRequirement.builder().job(job).skill(microservices).requirementType(RequirementType.REQUIRED).weight(BigDecimal.ONE).build()
        ));

        JobMatchResponse res = engine.evaluate(student, studentSkills, job);

        assertThat(res.getExactMatchScore()).isEqualByComparingTo("40.00");
        assertThat(res.getWeightedScore()).isEqualByComparingTo("52.00");
        assertThat(res.getMatchedSkills()).containsExactlyInAnyOrder("Java", "React.js");
        assertThat(res.getPartialMatches()).hasSize(1);
        assertThat(res.getPartialMatches().get(0).getRequiredSkill()).isEqualTo("MySQL");
        assertThat(res.getMissingSkills()).containsExactlyInAnyOrder("Spring Boot", "MySQL", "Microservices");
        assertThat(res.isEligible()).isTrue();
    }
}
