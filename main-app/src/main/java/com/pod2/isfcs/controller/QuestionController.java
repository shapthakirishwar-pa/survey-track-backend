package com.pod2.isfcs.controller;

import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.security.SecurityUser;
import com.pod2.isfcs.service.QuestionService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/surveys/{surveyId}/questions")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> addQuestion(
            @PathVariable Long surveyId,
            @Valid @RequestBody Question question
    ) {
        return SuccessResponse.response(
                HttpStatus.CREATED,
                "Question added to survey successfully",
                questionService.addQuestion(surveyId, question)
        );
    }

    @PutMapping("/{questionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId,
            @Valid @RequestBody Question question,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Question updated successfully",
                questionService.updateQuestion(questionId, question, currentUser.getUser())
        );
    }

    @DeleteMapping("/{questionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deleteQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId
    ) {
        questionService.deleteQuestion(questionId);

        return SuccessResponse.response(
                HttpStatus.OK,
                "Question deleted successfully",
                null
        );
    }

    @GetMapping("/{questionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId
    ) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Question retrieved successfully",
                questionService.getQuestionById(surveyId, questionId)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getQuestions(
            @PathVariable Long surveyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "questionId,desc") String sort
    ) {
        Sort.Order order = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));

        return SuccessResponse.response(
                HttpStatus.OK,
                "Questions retrieved successfully",
                questionService.getQuestionsBySurveyPaginated(surveyId, pageable)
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
