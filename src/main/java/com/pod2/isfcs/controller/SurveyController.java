package com.pod2.isfcs.controller;

import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.dto.request.SurveyDeclineRequestDTO;
import com.pod2.isfcs.dto.request.SurveyRequestDTO;
import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.service.SurveyService;
import com.pod2.isfcs.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/surveys")
@RequiredArgsConstructor
public class SurveyController {
    private final SurveyService surveyService;

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> create(@RequestBody SurveyRequestDTO survey, @AuthenticationPrincipal SecurityUser currentUser) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Created the survey successfully",
                surveyService.createSurvey(survey, currentUser)
        );
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<?> submit(@PathVariable Long id) {
        surveyService.submitSurvey(id);
        return SuccessResponse.response(
                HttpStatus.OK,
                "Survey submitted and notified to the ADMIN",
                null
        );
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> publish(@PathVariable Long id) {
        surveyService.publishSurvey(id);
        return SuccessResponse.response(
                HttpStatus.OK,
                "Survey published and notifications sent",
                null
        );
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestBody SurveyDeclineRequestDTO request) {
        surveyService.rejectSurvey(id, request);
        return SuccessResponse.response(
                HttpStatus.OK,
                "Survey publish request rejected",
                null
        );
    }

    @PutMapping("/{id}/questions")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> updateQuestions(
            @PathVariable Long id,
            @RequestBody List<Question> questions,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Questions updated successfully",
                surveyService.updateSurveyQuestions(id, questions, currentUser.getUser())
        );
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'ADMIN')")
    public ResponseEntity<?> getActiveSurveys(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "surveyId,desc") String sort
    ) {
        Sort.Order order = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));

        return SuccessResponse.response(
                HttpStatus.OK,
                "All surveys obtained successfully",
                surveyService.getAllActiveSurveysPaginated(pageable)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'ADMIN')")
    public ResponseEntity<?> getSurvey(@PathVariable Long id) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Survey with id " + id + " obtained successfully",
                surveyService.getSurveyById(id)
        );
    }

//    @PostMapping("/{id}/response")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<?> submitSurvey(
//            @PathVariable Long id,
//            @RequestBody ResponseRequestDTO request,
//            @AuthenticationPrincipal SecurityUser currentUser
//    ) {
//        return SuccessResponse.response(
//                HttpStatus.ACCEPTED,
//                "Response submitted successfully!",
//                responseService.submitResponse(id, request, currentUser.getUser())
//        );
//    }

//    @GetMapping("/{id}/responses")
//    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
//    public ResponseEntity<?> getResponses(@PathVariable Long id) {
//        return SuccessResponse.response(
//                HttpStatus.OK,
//                "Responses for Survey with id " + id + " obtained successfully",
//                responseService.getResponsesBySurveyId(id)
//        );
//    }

    @DeleteMapping("{id}/deleteSurvey")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id, @AuthenticationPrincipal SecurityUser currentUser) {
        surveyService.deleteSurvey(id, currentUser.getUser().getId());
        return SuccessResponse.response(
                HttpStatus.OK,
                "survey with id " + id + " is deleted",
                null
        );
    }

    private Sort.Order parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return new Sort.Order(direction, field);
    }
}
