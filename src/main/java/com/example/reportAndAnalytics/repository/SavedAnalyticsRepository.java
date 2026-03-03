package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.SavedAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavedAnalyticsRepository extends JpaRepository<SavedAnalytics, Long> {

}
