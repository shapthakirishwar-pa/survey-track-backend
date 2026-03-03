package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.Survey;
import com.example.reportAndAnalytics.enums.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {

    // This tells JPA: Find Survey -> getCreatedBy -> getDepartment
    List<Survey> findByCreatedBy_Department(Department department);
}
