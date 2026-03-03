package com.example.reportAndAnalytics.repository;

import com.example.reportAndAnalytics.entity.SavedParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavedParticipationRepository extends JpaRepository<SavedParticipation, Long> {

}