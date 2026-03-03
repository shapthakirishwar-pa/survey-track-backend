package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySurvey_SurveyId(Long surveyId);
}