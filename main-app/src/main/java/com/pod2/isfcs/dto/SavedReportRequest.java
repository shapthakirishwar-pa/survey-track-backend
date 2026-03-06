package com.pod2.isfcs.dto;

import lombok.Data;

@Data
public class SavedReportRequest {
    private Long surveyId;

    // Change Map<String, Object> to Object to accept nested JSON structures
    private Object reportData;
}