package com.pod2.isfcs.controller;

import com.pod2.isfcs.dto.request.RegisterRequestDTO;
import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.RegisterResponseDTO;
import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.service.UserService;
import com.pod2.isfcs.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody RegisterRequestDTO request) {
        User savedUser = userService.createUser(request);

        RegisterResponseDTO data = new RegisterResponseDTO(
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getDepartment().name()
        );

        return SuccessResponse.response(
                HttpStatus.CREATED,
                "User registered successfully",
                data
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getUsers(@AuthenticationPrincipal SecurityUser currentUser) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Found the relevant users",
                userService.getUsers(currentUser.getUser())
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Found the user with ID " + id,
                userService.getUserById(id)
        );
    }

    @PatchMapping("/{id}/department")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserProfileDTO request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        userService.updateUserDepartment(id, request.getDepartment(), currentUser.getUser());

        return SuccessResponse.response(
                HttpStatus.OK,
                "User moved to " + request.getDepartment() + " successfully",
                null
        );
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserProfileDTO request
    ) {
        userService.updateUserRole(id, request.getRole());

        return SuccessResponse.response(
                HttpStatus.OK,
                "Role changed successfully",
                null
        );
    }

    @PatchMapping("/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateDepartment(
            @PathVariable Department department
    ) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "User moved to " + department + " successfully",
                userService.getUsersByDepartment(department)
        );
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRole(
            @PathVariable Role role
    ) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Role changed successfully",
                userService.getUsersByRole(role)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);

        return SuccessResponse.response(
                HttpStatus.OK,
                "User with ID " + id + " has been deactivated successfully",
                null
        );
    }
}
