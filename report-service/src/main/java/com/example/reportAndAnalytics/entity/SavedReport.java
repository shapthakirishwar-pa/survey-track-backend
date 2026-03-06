package com.example.reportAndAnalytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_reports")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SavedReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long surveyId;

    // Stores the entire report DTO as one long string
    @Column(columnDefinition = "TEXT")
    private String reportData;

    private LocalDateTime generatedAt;
}