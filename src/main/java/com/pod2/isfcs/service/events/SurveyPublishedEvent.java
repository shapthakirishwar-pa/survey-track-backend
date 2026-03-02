package com.pod2.isfcs.service.events;

public record SurveyPublishedEvent(
        Long surveyId,
        String title,
        Long creatorId
) {}
