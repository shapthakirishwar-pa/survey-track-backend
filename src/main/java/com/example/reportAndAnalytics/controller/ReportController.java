package com.example.reportAndAnalytics.controller;

import com.example.reportAndAnalytics.dto.AnalyticsDTO;
import com.example.reportAndAnalytics.dto.ParticipationDTO;
import com.example.reportAndAnalytics.service.SurveyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final SurveyReportService reportService;

    @GetMapping("/participation/{surveyId}")
    public ResponseEntity<ParticipationDTO> getParticipationBySurvey(@PathVariable Long surveyId) {
        try {
            ParticipationDTO report = reportService.getParticipationBySurveyId(surveyId);
            return ResponseEntity.ok(report);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/participation/department/{deptName}")
    public ResponseEntity<List<ParticipationDTO>> getDeptParticipation(@PathVariable String deptName) {
        return ResponseEntity.ok(reportService.getParticipationReport(deptName));
    }

    @GetMapping("/analytics/{surveyId}")
    public ResponseEntity<List<AnalyticsDTO>> getAnalytics(@PathVariable Long surveyId) {
        return ResponseEntity.ok(reportService.getSurveyAnalytics(surveyId));
    }

    @PostMapping("/save/participation")
    public ResponseEntity<String> saveParticipation(@RequestBody ParticipationDTO dto) {
        reportService.saveParticipation(dto);
        return ResponseEntity.ok("Participation report saved successfully");
    }

    @PostMapping("/save/analytics/{surveyId}")
    public ResponseEntity<String> saveAnalytics(@PathVariable Long surveyId, @RequestBody List<AnalyticsDTO> analyticsList) {
        reportService.saveAnalytics(surveyId, analyticsList);
        return ResponseEntity.ok("Question analytics saved successfully");
    }
}