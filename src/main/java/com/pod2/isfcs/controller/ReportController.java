package com.pod2.isfcs.controller;

import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.service.impl.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/participation/{surveyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getParticipationBySurvey(@PathVariable Long surveyId) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Participation data retrieved successfully!",
                reportService.getParticipationBySurveyId(surveyId)
        );
    }

    @GetMapping("/participation/department/{deptName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getDeptParticipation(@PathVariable String deptName) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Department participation report retrieved successfully!",
                reportService.getParticipationReport(deptName)
        );
    }

    @GetMapping("/analytics/{surveyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAnalytics(@PathVariable Long surveyId) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Survey analytics generated successfully!",
                reportService.getSurveyAnalytics(surveyId)
        );
    }

//    @PostMapping("/save/participation")
//    public ResponseEntity<?> saveParticipation(@RequestBody ParticipationDTO dto) {
//        reportService.saveParticipation(dto.getSurveyId(), dto);
//        return ResponseEntity.ok("Participation report saved successfully");
//    }
//
//    @PostMapping("/save/analytics/{surveyId}")
//    public ResponseEntity<?> saveAnalytics(@PathVariable Long surveyId, @RequestBody List<AnalyticsDTO> analyticsList) {
//        reportService.saveAnalytics(surveyId, analyticsList);
//        return ResponseEntity.ok("Question analytics saved successfully");
//    }
}