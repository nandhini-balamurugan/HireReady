package com.hireready.service.impl;

import com.hireready.ai.AiProvider;
import com.hireready.common.JsonHelper;
import com.hireready.common.exception.BadRequestException;
import com.hireready.common.exception.ResourceNotFoundException;
import com.hireready.dto.interview.*;
import com.hireready.entity.*;
import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import com.hireready.entity.enums.SelfConfidence;
import com.hireready.repository.*;
import com.hireready.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewQuestionRepository questionRepository;
    private final InterviewResultRepository resultRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ResumeRepository resumeRepository;
    private final ExtractedSkillRepository extractedSkillRepository;
    private final AiProvider aiProvider;
    private final JsonHelper jsonHelper;

    @Override
    @Transactional(readOnly = true)
    public List<InterviewQuestionResponse> getQuestions(
            String studentEmail, QuestionCategory category, String topic, DifficultyLevel difficulty, String company) {
        StudentProfile student = getStudent(studentEmail);
        String t = (topic == null || topic.isBlank()) ? null : topic.trim();
        String c = (company == null || company.isBlank()) ? null : company.trim();
        return questionRepository.searchQuestions(student.getId(), category, t, difficulty, c)
                .stream().map(this::toQuestionResponse).toList();
    }

    @Override
    @Transactional
    public List<InterviewQuestionResponse> generateQuestions(String studentEmail, GenerateQuestionsRequest req) {
        StudentProfile student = getStudent(studentEmail);
        Optional<Resume> activeResume = resumeRepository
                .findFirstByStudentIdAndIsActiveTrueOrderByUploadedAtDesc(student.getId());

        List<String> resumeSkills = activeResume
                .map(r -> extractedSkillRepository.findByResumeId(r.getId()).stream()
                        .map(es -> es.getSkill().getName()).toList())
                .orElse(List.of());

        if (req.getCategory() == QuestionCategory.RESUME_BASED && resumeSkills.isEmpty()) {
            throw new BadRequestException("Upload a resume with detected skills before generating resume-based questions");
        }

        String topic = (req.getTopic() == null || req.getTopic().isBlank())
                ? (req.getCategory() == QuestionCategory.RESUME_BASED ? resumeSkills.get(0) : "General CS")
                : req.getTopic().trim();

        List<AiProvider.GeneratedQuestion> generated = aiProvider.generateQuestions(
                req.getCategory(), topic,
                req.getDifficulty() == null ? DifficultyLevel.MEDIUM : req.getDifficulty(),
                req.getCompanyName(), resumeSkills,
                req.getCount() == null ? 3 : req.getCount());

        List<InterviewQuestion> saved = new ArrayList<>();
        for (AiProvider.GeneratedQuestion g : generated) {
            InterviewQuestion entity = questionRepository.save(InterviewQuestion.builder()
                    .student(student)
                    .resume(req.getCategory() == QuestionCategory.RESUME_BASED ? activeResume.orElse(null) : null)
                    .category(g.category())
                    .topic(g.topic())
                    .companyName(g.companyName())
                    .difficulty(g.difficulty())
                    .questionText(g.questionText())
                    .optionsJson(g.options() == null ? null : jsonHelper.toJson(g.options()))
                    .correctOption(g.correctOption())
                    .sampleAnswer(g.sampleAnswer())
                    .explanation(g.explanation())
                    .source(g.source())
                    .build());
            saved.add(entity);
        }
        return saved.stream().map(this::toQuestionResponse).toList();
    }

    @Override
    @Transactional
    public InterviewResultResponse submitAttempt(String studentEmail, SubmitAttemptRequest req) {
        StudentProfile student = getStudent(studentEmail);
        InterviewQuestion question = questionRepository.findById(req.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException("Interview question not found"));

        Boolean isCorrect = null;
        BigDecimal score;
        String feedback;

        if (question.getCorrectOption() != null && !question.getCorrectOption().isBlank()) {
            isCorrect = question.getCorrectOption().trim().equalsIgnoreCase(
                    req.getStudentAnswer() == null ? "" : req.getStudentAnswer().trim());
            score = isCorrect ? new BigDecimal("100.00") : BigDecimal.ZERO;
            feedback = isCorrect
                    ? "Correct! " + (question.getExplanation() == null ? "" : question.getExplanation())
                    : "Incorrect. Expected option " + question.getCorrectOption() + ". "
                    + (question.getExplanation() == null ? "" : question.getExplanation());
        } else {
            SelfConfidence conf = req.getSelfConfidence() == null ? SelfConfidence.MEDIUM : req.getSelfConfidence();
            score = switch (conf) {
                case HIGH -> new BigDecimal("90.00");
                case MEDIUM -> new BigDecimal("65.00");
                case LOW -> new BigDecimal("35.00");
            };
            feedback = "Self-evaluation recorded (" + conf.name() + "). Compare your response against the sample answer.";
        }

        InterviewResult saved = resultRepository.save(InterviewResult.builder()
                .student(student)
                .question(question)
                .studentAnswer(req.getStudentAnswer())
                .isCorrect(isCorrect)
                .selfConfidence(req.getSelfConfidence())
                .scoreAwarded(score)
                .feedback(feedback)
                .build());

        return toResultResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResultResponse> getAttemptHistory(String studentEmail) {
        StudentProfile student = getStudent(studentEmail);
        return resultRepository.findByStudentIdOrderByAttemptedAtDesc(student.getId())
                .stream().map(this::toResultResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPrepStats(String studentEmail) {
        StudentProfile student = getStudent(studentEmail);
        List<InterviewResult> results = resultRepository.findByStudentIdOrderByAttemptedAtDesc(student.getId());
        long mcqTotal = results.stream().filter(r -> r.getIsCorrect() != null).count();
        long mcqCorrect = results.stream().filter(r -> Boolean.TRUE.equals(r.getIsCorrect())).count();
        double avgScore = results.isEmpty() ? 0.0 :
                results.stream().mapToDouble(r -> r.getScoreAwarded().doubleValue()).average().orElse(0.0);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalAttempts", results.size());
        stats.put("mcqTotal", mcqTotal);
        stats.put("mcqCorrect", mcqCorrect);
        stats.put("mcqAccuracyPercent", mcqTotal == 0 ? 0.0 : Math.round((mcqCorrect * 1000.0) / mcqTotal) / 10.0);
        stats.put("averageScore", Math.round(avgScore * 10.0) / 10.0);
        return stats;
    }

    private StudentProfile getStudent(String email) {
        return studentProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }

    private InterviewQuestionResponse toQuestionResponse(InterviewQuestion q) {
        return InterviewQuestionResponse.builder()
                .id(q.getId())
                .category(q.getCategory())
                .topic(q.getTopic())
                .companyName(q.getCompanyName())
                .difficulty(q.getDifficulty())
                .questionText(q.getQuestionText())
                .options(jsonHelper.toStringList(q.getOptionsJson()))
                .correctOption(q.getCorrectOption())
                .sampleAnswer(q.getSampleAnswer())
                .explanation(q.getExplanation())
                .source(q.getSource())
                .createdAt(q.getCreatedAt())
                .build();
    }

    private InterviewResultResponse toResultResponse(InterviewResult r) {
        return InterviewResultResponse.builder()
                .id(r.getId())
                .questionId(r.getQuestion().getId())
                .topic(r.getQuestion().getTopic())
                .questionText(r.getQuestion().getQuestionText())
                .studentAnswer(r.getStudentAnswer())
                .isCorrect(r.getIsCorrect())
                .selfConfidence(r.getSelfConfidence())
                .scoreAwarded(r.getScoreAwarded())
                .feedback(r.getFeedback())
                .attemptedAt(r.getAttemptedAt())
                .build();
    }
}
