package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.Response;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long> {
    // Navigates Response -> Survey -> surveyId
    List<Response> findBySurvey_SurveyId(Long surveyId);
}