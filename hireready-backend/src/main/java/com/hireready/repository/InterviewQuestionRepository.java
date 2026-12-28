package com.hireready.repository;

import com.hireready.entity.InterviewQuestion;
import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    @Query("""
            SELECT q FROM InterviewQuestion q
            WHERE (q.student IS NULL OR q.student.id = :studentId)
              AND (:category IS NULL OR q.category = :category)
              AND (:topic IS NULL OR LOWER(q.topic) LIKE LOWER(CONCAT('%', :topic, '%')))
              AND (:difficulty IS NULL OR q.difficulty = :difficulty)
              AND (:company IS NULL OR LOWER(q.companyName) LIKE LOWER(CONCAT('%', :company, '%')))
            ORDER BY q.createdAt DESC
            """)
    List<InterviewQuestion> searchQuestions(
            @Param("studentId") Long studentId,
            @Param("category") QuestionCategory category,
            @Param("topic") String topic,
            @Param("difficulty") DifficultyLevel difficulty,
            @Param("company") String company);

    List<InterviewQuestion> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}
