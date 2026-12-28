package com.hireready.ai;

import com.hireready.common.JsonHelper;
import com.hireready.dto.matching.JobMatchResponse;
import com.hireready.entity.Job;
import com.hireready.entity.JobRequirement;
import com.hireready.entity.Skill;
import com.hireready.entity.StudentProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Computes transparent, explainable job compatibility scores:
 * - Exact Match      = 1.00 * weight
 * - Family Match     = 0.60 * weight (e.g., SQL <-> MySQL)
 * - Missing Skill    = 0.00 * weight
 * WeightedScore (%)  = round(sum(weight_i * factor_i) / sum(weight_i) * 100)
 */
@Component
@RequiredArgsConstructor
public class JobMatchingEngine {

    private static final double PARTIAL_FAMILY_FACTOR = 0.60;

    private final JsonHelper jsonHelper;

    public JobMatchResponse evaluate(StudentProfile student, Collection<Skill> studentSkills, Job job) {
        Set<String> studentKeys = new HashSet<>();
        Map<String, List<String>> studentByFamily = new HashMap<>();

        for (Skill s : studentSkills) {
            studentKeys.add(s.getCanonicalKey());
            if (s.getSkillFamily() != null && !s.getSkillFamily().isBlank()) {
                studentByFamily.computeIfAbsent(s.getSkillFamily(), k -> new ArrayList<>()).add(s.getName());
            }
        }

        List<String> matched = new ArrayList<>();
        List<JobMatchResponse.PartialSkillMatch> partialMatches = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<Skill> missingSkillEntities = new ArrayList<>();

        double totalWeight = 0.0;
        double weightedScoreSum = 0.0;
        int exactCount = 0;

        List<JobRequirement> reqs = job.getRequirements() == null ? List.of() : job.getRequirements();
        for (JobRequirement req : reqs) {
            Skill reqSkill = req.getSkill();
            double weight = req.getWeight() == null ? 1.0 : req.getWeight().doubleValue();
            totalWeight += weight;

            if (studentKeys.contains(reqSkill.getCanonicalKey())) {
                exactCount++;
                weightedScoreSum += weight;
                matched.add(reqSkill.getName());
            } else if (reqSkill.getSkillFamily() != null && studentByFamily.containsKey(reqSkill.getSkillFamily())) {
                weightedScoreSum += weight * PARTIAL_FAMILY_FACTOR;
                String related = String.join(", ", studentByFamily.get(reqSkill.getSkillFamily()));
                partialMatches.add(JobMatchResponse.PartialSkillMatch.builder()
                        .requiredSkill(reqSkill.getName())
                        .studentRelatedSkill(related)
                        .credit(PARTIAL_FAMILY_FACTOR)
                        .build());
                missing.add(reqSkill.getName());
                missingSkillEntities.add(reqSkill);
            } else {
                missing.add(reqSkill.getName());
                missingSkillEntities.add(reqSkill);
            }
        }

        int exactPct = reqs.isEmpty() ? 0 : (int) Math.round((exactCount * 100.0) / reqs.size());
        int weightedPct = totalWeight == 0.0 ? 0 : (int) Math.round((weightedScoreSum * 100.0) / totalWeight);

        // Eligibility gates (reported transparently without distorting skill score)
        List<String> eligibilityNotes = new ArrayList<>();
        boolean eligible = true;
        if (student != null) {
            if (job.getMinCgpa() != null && student.getCgpa() != null
                    && student.getCgpa().compareTo(job.getMinCgpa()) < 0) {
                eligible = false;
                eligibilityNotes.add("CGPA " + student.getCgpa() + " is below minimum " + job.getMinCgpa());
            }
            List<String> branches = jsonHelper.toStringList(job.getEligibleBranches());
            if (!branches.isEmpty() && student.getBranch() != null
                    && branches.stream().noneMatch(b -> b.equalsIgnoreCase(student.getBranch()))) {
                eligible = false;
                eligibilityNotes.add("Branch " + student.getBranch() + " not in " + branches);
            }
            List<Integer> gradYears = jsonHelper.toIntList(job.getEligibleGradYears());
            if (!gradYears.isEmpty() && student.getGraduationYear() != null
                    && !gradYears.contains(student.getGraduationYear())) {
                eligible = false;
                eligibilityNotes.add("Graduation year " + student.getGraduationYear() + " not in " + gradYears);
            }
        }

        String explanation = String.format(
                "Exact match: %d/%d required skills (%d%%). Weighted semantic match: %d%% "
                        + "(exact=1.0, related skill family=0.6, missing=0.0).",
                exactCount, reqs.size(), exactPct, weightedPct);

        return JobMatchResponse.builder()
                .jobId(job.getId())
                .title(job.getTitle())
                .companyName(job.getRecruiter().getCompanyName())
                .location(job.getLocation())
                .workMode(job.getWorkMode())
                .jobType(job.getJobType())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .minCgpa(job.getMinCgpa())
                .eligibleBranches(jsonHelper.toStringList(job.getEligibleBranches()))
                .eligibleGradYears(jsonHelper.toIntList(job.getEligibleGradYears()))
                .applicationDeadline(job.getApplicationDeadline())
                .exactMatchScore(BigDecimal.valueOf(exactPct).setScale(2, RoundingMode.HALF_UP))
                .weightedScore(BigDecimal.valueOf(weightedPct).setScale(2, RoundingMode.HALF_UP))
                .matchedSkills(matched)
                .partialMatches(partialMatches)
                .missingSkills(missing)
                .formulaExplanation(explanation)
                .eligible(eligible)
                .eligibilityNotes(eligibilityNotes)
                .missingSkillIds(missingSkillEntities.stream().map(Skill::getId).toList())
                .build();
    }
}
