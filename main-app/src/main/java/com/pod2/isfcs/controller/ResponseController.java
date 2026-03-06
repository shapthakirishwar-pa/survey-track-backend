package com.pod2.isfcs.controller;


import com.pod2.isfcs.dto.request.ResponseRequestDTO;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.security.SecurityUser;
import com.pod2.isfcs.service.ResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/surveys/{surveyId}/responses")
@RequiredArgsConstructor
public class ResponseController {
    private final ResponseService responseService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> submitSurvey(
            @PathVariable Long surveyId,
            @RequestBody ResponseRequestDTO request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        User user = request.getIsAnonymous() ? null : currentUser.getUser();

        return SuccessResponse.response(
                HttpStatus.OK,
                "Response submitted successfully!",
                responseService.submitResponse(surveyId, request, user)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> getResponses(
            @PathVariable Long surveyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "responseId,desc") String sort
    ) {
        Sort.Order order = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));

        return SuccessResponse.response(
                HttpStatus.OK,
                "Responses for Survey with id " + surveyId + " obtained successfully",
                responseService.getResponsesBySurveyIdPaginated(surveyId, pageable)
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
