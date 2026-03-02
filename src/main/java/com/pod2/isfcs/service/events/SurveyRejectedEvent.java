package com.pod2.isfcs.service.events;

public record SurveyRejectedEvent(
        Long creatorId,
        String title,
        String reason
) {}
