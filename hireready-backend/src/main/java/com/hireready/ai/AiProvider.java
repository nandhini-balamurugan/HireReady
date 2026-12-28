package com.hireready.ai;

import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import com.hireready.entity.enums.QuestionSource;

import java.util.List;

public interface AiProvider {

    record GeneratedQuestion(
            QuestionCategory category,
            String topic,
            String companyName,
            DifficultyLevel difficulty,
            String questionText,
            List<String> options,
            String correctOption,
            String sampleAnswer,
            String explanation,
            QuestionSource source
    ) {}

    List<GeneratedQuestion> generateQuestions(
            QuestionCategory category,
            String topic,
            DifficultyLevel difficulty,
            String companyName,
            List<String> resumeSkills,
            int count
    );
}
