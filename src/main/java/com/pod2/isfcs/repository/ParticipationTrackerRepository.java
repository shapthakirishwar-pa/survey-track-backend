package com.pod2.isfcs.repository;

import com.pod2.isfcs.entity.ParticipationTracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParticipationTrackerRepository extends JpaRepository<ParticipationTracker, Long> {
    boolean existsBySurvey_SurveyIdAndUser_Id(Long surveyId, Long userId);

    Optional<ParticipationTracker> findBySurvey_SurveyIdAndUser_Id(Long surveyId, Long userId);

    long countBySurvey_SurveyId(Long surveyId);
}
