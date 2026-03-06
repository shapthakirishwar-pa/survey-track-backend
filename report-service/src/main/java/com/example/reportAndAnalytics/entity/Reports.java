package com.example.reportAndAnalytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reports {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String reportType; // e.g., "PARTICIPATION" or "ANALYTICS"
    private Long surveyId;
    @Column(columnDefinition = "JSON")
    private String reportData; // Stores the DTO as a JSON string
    private LocalDateTime generatedAt = LocalDateTime.now();

}
