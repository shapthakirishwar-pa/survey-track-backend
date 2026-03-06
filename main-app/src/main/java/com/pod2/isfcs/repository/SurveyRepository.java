package com.pod2.isfcs.repository;

import com.pod2.isfcs.entity.Survey;
import com.pod2.isfcs.helper.enums.SurveyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {
    List<Survey> findByCreatedBy_Id(Long userId);
    List<Survey> findByStatus(SurveyStatus status);

    // Pagination-enabled methods
    Page<Survey> findByCreatedBy_Id(Long userId, Pageable pageable);
    Page<Survey> findByStatus(SurveyStatus status, Pageable pageable);
}