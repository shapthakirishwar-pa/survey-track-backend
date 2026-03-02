package com.pod2.isfcs.controller;


import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.security.SecurityUser;
import com.pod2.isfcs.service.SurveyService;
import com.pod2.isfcs.service.UserService;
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
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final SurveyService surveyService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> profile(@AuthenticationPrincipal SecurityUser currentUser) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "User details retrieved successfully",
                userService.getUserById(currentUser.getUser().getId())
        );
    }

    @GetMapping("/surveys")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> getMySurveys(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "surveyId,desc") String sort
    ) {
        Sort.Order order = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));

        return SuccessResponse.response(
                HttpStatus.OK,
                "Surveys created by the user retrieved successfully",
                surveyService.getMySurveysPaginated(currentUser.getUser().getId(), pageable)
        );
    }

    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal SecurityUser currentUser) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Under Development",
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
