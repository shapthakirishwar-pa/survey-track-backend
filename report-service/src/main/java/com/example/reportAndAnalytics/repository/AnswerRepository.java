package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    // Navigates from Answer -> Question -> Survey
    List<Answer> findByQuestion_Survey_SurveyId(Long surveyId);
}
