package com.hireready.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.entity.Skill;
import com.hireready.entity.enums.AnalysisSource;
import com.hireready.entity.enums.ProficiencyHint;
import com.hireready.repository.SkillRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Performs deterministic NLP resume analysis:
 * - Normalizes and extracts technical skills using master DB skill aliases
 * - Segments Education, Projects, Experience, and Certifications
 * - Computes an explainable 0-100 resume quality score and actionable suggestions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SkillExtractionService {

    private final SkillRepository skillRepository;
    private final ObjectMapper objectMapper;

    @Data
    @Builder
    public static class DetectedSkill {
        private Skill skill;
        private ProficiencyHint proficiencyHint;
        private BigDecimal confidence;
    }

    @Data
    @Builder
    public static class ResumeAnalysisResult {
        private List<DetectedSkill> skills;
        private List<String> education;
        private List<String> projects;
        private List<String> experience;
        private List<String> certifications;
        private int qualityScore;
        private Map<String, Object> qualityReport;
        private AnalysisSource source;
    }

    public ResumeAnalysisResult analyze(String rawText) {
        String text = rawText == null ? "" : rawText;
        String lower = text.toLowerCase();

        List<DetectedSkill> detected = extractSkills(lower);
        List<String> education = extractSectionLines(text, List.of("education", "academic", "qualification"));
        List<String> projects = extractSectionLines(text, List.of("projects", "academic projects", "personal projects"));
        List<String> experience = extractSectionLines(text, List.of("experience", "internship", "work history", "employment"));
        List<String> certifications = extractSectionLines(text, List.of("certifications", "certificates", "achievements", "awards"));

        int score = 0;
        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();

        // 1. Contact & Links (15 pts)
        boolean hasEmail = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").matcher(text).find();
        boolean hasGithubOrLinkedin = lower.contains("github") || lower.contains("linkedin");
        if (hasEmail) score += 8; else weaknesses.add("No email address detected in resume text.");
        if (hasGithubOrLinkedin) {
            score += 7;
            strengths.add("Includes professional links (GitHub/LinkedIn).");
        } else {
            suggestions.add("Add clickable GitHub and LinkedIn URLs near your contact header.");
        }

        // 2. Skills breadth (30 pts)
        int skillCount = detected.size();
        if (skillCount >= 8) {
            score += 30;
            strengths.add("Strong technical breadth with " + skillCount + " recognized skills.");
        } else if (skillCount >= 4) {
            score += 20;
            strengths.add("Solid foundation with " + skillCount + " recognized technical skills.");
            suggestions.add("Add more concrete tools, frameworks, and CS fundamentals (e.g., Git, Docker, DSA, REST APIs).");
        } else if (skillCount > 0) {
            score += 10;
            weaknesses.add("Only " + skillCount + " technical skills were detected.");
            suggestions.add("Create a clearly labeled 'Technical Skills' section listing languages, frameworks, and databases.");
        } else {
            weaknesses.add("No technical skills were automatically matched from your resume.");
            suggestions.add("Upload a text-selectable PDF (not a scanned image) with an explicit Skills section.");
        }

        // 3. Education (15 pts)
        if (!education.isEmpty()) {
            score += 15;
            strengths.add("Education section clearly identified.");
        } else {
            weaknesses.add("Education section not clearly detected.");
            suggestions.add("Include a dedicated 'Education' heading with degree, branch, college, graduation year, and CGPA.");
        }

        // 4. Projects (20 pts)
        if (projects.size() >= 2) {
            score += 20;
            strengths.add("Projects section includes detailed entries.");
        } else if (!projects.isEmpty()) {
            score += 12;
            suggestions.add("Expand your projects with tech stack used, architecture decisions, and measurable outcomes.");
        } else {
            weaknesses.add("No Projects section detected.");
            suggestions.add("Add 2-3 technical projects demonstrating problem solving and deployment skills.");
        }

        // 5. Experience / Internships (10 pts)
        if (!experience.isEmpty()) {
            score += 10;
            strengths.add("Experience or internship history detected.");
        } else {
            suggestions.add("Include internships, open-source contributions, or teaching assistant roles under 'Experience'.");
        }

        // 6. Certifications & Quantified Impact (10 pts)
        boolean hasMetrics = Pattern.compile("\\b\\d+%\\b|\\b\\d+\\+?\\s*(users|requests|ms|x|hours|projects)").matcher(lower).find();
        if (!certifications.isEmpty()) score += 5;
        else suggestions.add("Add relevant certifications (e.g., AWS Cloud Practitioner, Java, SQL, React).");
        if (hasMetrics) {
            score += 5;
            strengths.add("Uses quantified impact metrics (percentages/numbers).");
        } else {
            suggestions.add("Quantify bullet points (e.g., 'Reduced API latency by 35%' instead of 'Improved performance').");
        }

        score = Math.min(100, Math.max(0, score));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("overallScore", score);
        report.put("wordCount", text.isBlank() ? 0 : text.split("\\s+").length);
        report.put("skillsDetected", skillCount);
        report.put("strengths", strengths);
        report.put("weaknesses", weaknesses);
        report.put("suggestions", suggestions);

        return ResumeAnalysisResult.builder()
                .skills(detected)
                .education(education)
                .projects(projects)
                .experience(experience)
                .certifications(certifications)
                .qualityScore(score)
                .qualityReport(report)
                .source(AnalysisSource.LOCAL_NLP)
                .build();
    }

    private List<DetectedSkill> extractSkills(String lowerText) {
        if (lowerText.isBlank()) {
            return Collections.emptyList();
        }
        List<Skill> catalog = skillRepository.findAll();
        List<DetectedSkill> found = new ArrayList<>();

        for (Skill skill : catalog) {
            List<String> terms = new ArrayList<>();
            terms.add(skill.getName());
            if (skill.getAliasesJson() != null && !skill.getAliasesJson().isBlank()) {
                try {
                    JsonNode arr = objectMapper.readTree(skill.getAliasesJson());
                    if (arr.isTextual()) {
                        arr = objectMapper.readTree(arr.asText());
                    }
                    if (arr.isArray()) {
                        for (JsonNode n : arr) {
                            terms.add(n.asText());
                        }
                    }
                } catch (Exception ignored) {
                    // Skip malformed alias JSON gracefully
                }
            }

            int hits = 0;
            for (String term : terms) {
                if (term == null || term.isBlank()) continue;
                String escaped = Pattern.quote(term.trim().toLowerCase());
                // Use non-alphanumeric boundaries so C/C++/React.js/Java match accurately without matching substrings like 'javascript' for 'java'
                String regex = "(?<![a-zA-Z0-9])" + escaped + "(?![a-zA-Z0-9])";
                Matcher matcher = Pattern.compile(regex).matcher(lowerText);
                while (matcher.find()) {
                    hits++;
                }
            }

            if (hits > 0) {
                ProficiencyHint hint = hits >= 4 ? ProficiencyHint.ADVANCED
                        : hits >= 2 ? ProficiencyHint.INTERMEDIATE
                        : ProficiencyHint.BEGINNER;
                double conf = Math.min(1.0, 0.78 + (hits - 1) * 0.08);
                found.add(DetectedSkill.builder()
                        .skill(skill)
                        .proficiencyHint(hint)
                        .confidence(BigDecimal.valueOf(Math.round(conf * 1000.0) / 1000.0))
                        .build());
            }
        }
        found.sort(Comparator.comparing(d -> d.getSkill().getName()));
        return found;
    }

    private List<String> extractSectionLines(String text, List<String> headings) {
        if (text.isBlank()) {
            return Collections.emptyList();
        }
        List<String> stopHeadings = List.of(
                "education", "academic", "qualification", "skills", "technical skills",
                "projects", "academic projects", "personal projects", "experience",
                "internship", "work history", "employment", "certifications",
                "certificates", "achievements", "awards", "summary", "objective",
                "languages", "hobbies", "interests", "references", "publications"
        );

        String[] lines = text.split("\\r?\\n");
        boolean capturing = false;
        List<String> results = new ArrayList<>();

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            String normalized = line.toLowerCase().replaceAll("[:\\-_•]+$", "").trim();

            if (headings.stream().anyMatch(h -> normalized.equals(h) || normalized.startsWith(h + " "))) {
                capturing = true;
                continue;
            }
            if (capturing && line.length() < 40 && stopHeadings.stream().anyMatch(normalized::equals)) {
                break;
            }
            if (capturing) {
                results.add(line);
                if (results.size() >= 12) break;
            }
        }
        return results;
    }
}
