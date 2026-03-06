package com.pod2.isfcs.feign;


import com.pod2.isfcs.config.FeignClientConfig;
import com.pod2.isfcs.dto.AnalyticsDTO;
import com.pod2.isfcs.dto.ParticipationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name="REPORT-SERVICE", configuration = FeignClientConfig.class)
public interface ReportInterface {
    @GetMapping("/api/reports/participation/{surveyId}")
    public ResponseEntity<ParticipationDTO> getParticipationBySurvey(@PathVariable Long surveyId);

    @GetMapping("/api/reports/participation/department/{deptName}")
    public ResponseEntity<List<ParticipationDTO>> getDeptParticipation(@PathVariable String deptName);

    @GetMapping("/api/reports/analytics/{surveyId}")
    public ResponseEntity<List<AnalyticsDTO>> getAnalytics(@PathVariable Long surveyId);

    @PostMapping("/api/reports/save/participation")
    public ResponseEntity<String> saveParticipation(@RequestBody ParticipationDTO dto);

    @PostMapping("/api/reports/save/analytics/{surveyId}")
    public ResponseEntity<String> saveAnalytics(@PathVariable Long surveyId, @RequestBody List<AnalyticsDTO> analyticsList);
}
