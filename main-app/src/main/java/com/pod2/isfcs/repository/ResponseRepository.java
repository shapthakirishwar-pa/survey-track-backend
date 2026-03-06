package com.pod2.isfcs.repository;

import com.pod2.isfcs.entity.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long> {
    List<Response> findBySurvey_SurveyId(Long surveyId);
    List<Response> findByUser_Id(Long userId);

    // Pagination-enabled methods
    Page<Response> findBySurvey_SurveyId(Long surveyId, Pageable pageable);
    Page<Response> findByUser_Id(Long userId, Pageable pageable);
}