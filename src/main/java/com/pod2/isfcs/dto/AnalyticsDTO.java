package com.pod2.isfcs.dto;

import lombok.Data;

@Data
public class AnalyticsDTO {
    private Long questionId;
    private String questionText;
    private String questionType;
    private Double averageRating;
    private String topMcqOption;
}