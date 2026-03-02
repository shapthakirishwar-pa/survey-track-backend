package com.pod2.isfcs.service.events;

public record SurveySubmittedEvent(
        Long surveyId,
        String title,
        String creatorName
) {}
