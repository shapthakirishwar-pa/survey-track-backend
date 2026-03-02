package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.dto.AnalyticsDTO;
import com.pod2.isfcs.dto.ParticipationDTO;
import com.pod2.isfcs.feign.ReportInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportInterface reportInterface;

    public ParticipationDTO getParticipationBySurveyId(Long surveyId) {
        ParticipationDTO participationDTO = reportInterface.getParticipationBySurvey(surveyId).getBody();
        reportInterface.saveParticipation(participationDTO);
        return participationDTO;
    }

    public List<ParticipationDTO> getParticipationReport(String deptName) {
        return reportInterface.getDeptParticipation(deptName).getBody();
    }

    public List<AnalyticsDTO> getSurveyAnalytics(Long surveyId) {
        List<AnalyticsDTO> analyticsDTOS = reportInterface.getAnalytics(surveyId).getBody();
        reportInterface.saveAnalytics(surveyId, analyticsDTOS);
        return  analyticsDTOS;
    }
}
