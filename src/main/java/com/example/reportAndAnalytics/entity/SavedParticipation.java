package com.example.reportAndAnalytics.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_participation_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedParticipation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long surveyId;
    private String surveyTitle;
    private int totalParticipants;
    private double participationPercentage;

    // Since 'participants' is a list of names, we still use a string or a separate table.
    // Let's store it as a comma-separated string for simplicity here.
    @Column(columnDefinition = "TEXT")
    private String participantNames;

    private LocalDateTime savedAt;
}