package com.example.reportAndAnalytics.dto;

import lombok.Data;
import java.util.Map;

@Data
public class SavedReportRequest {
    private Long surveyId;

    // Change Map<String, Object> to Object to accept nested JSON structures
    private Object reportData;
}