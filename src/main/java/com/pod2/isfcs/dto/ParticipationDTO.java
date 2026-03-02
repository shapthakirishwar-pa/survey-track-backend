package com.pod2.isfcs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ParticipationDTO {
    private Long surveyId;
    private String surveyTitle;
    private long totalParticipants;
    private double participationPercentage;
    private List<String> participants;

}