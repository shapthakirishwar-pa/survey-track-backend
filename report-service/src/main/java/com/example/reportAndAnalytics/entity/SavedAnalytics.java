package com.example.reportAndAnalytics.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_question_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long surveyId; // Used to group all questions for one survey
    private Long questionId;
    private String questionText;
    private String questionType;
    private Double averageRating; // Nullable for MCQ
    private String topMcqOption;  // Nullable for Rating

    private LocalDateTime savedAt;
}