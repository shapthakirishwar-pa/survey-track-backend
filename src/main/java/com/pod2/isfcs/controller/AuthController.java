package com.pod2.isfcs.controller;

import com.pod2.isfcs.dto.request.LoginRequestDTO;
import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.AuthData;
import com.pod2.isfcs.dto.response.LoginResponseDTO;
import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.service.AuthService;
import com.pod2.isfcs.security.SecurityUser;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.security.sasl.AuthenticationException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request, HttpServletResponse response) throws AuthenticationException {
        AuthData authData = authService.login(request);
        setRefreshTokenCookie(response, authData.refreshToken(), 7 * 24 * 60 * 60);

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO(
                authData.accessToken(),
                authData.email(),
                authData.role()
        );

        return SuccessResponse.response(
                HttpStatus.OK,
                "Login Successful",
                loginResponseDTO
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refreshToken") String refreshToken
    ) {
        AuthData data = authService.refreshAccessToken(refreshToken);

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO(
                data.accessToken(),
                data.email(),
                data.role()
        );

        return SuccessResponse.response(
                HttpStatus.OK,
                "Refresh Successful",
                loginResponseDTO
        );
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken, HttpServletResponse response) {
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }

        setRefreshTokenCookie(response, "", 0);

        return SuccessResponse.response(
                HttpStatus.OK,
                "Logged out successfully. Session invalidated.",
                null
        );
    }

    @PatchMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> changePassword(@Valid @RequestBody UpdateUserProfileDTO userProfileDTO, @AuthenticationPrincipal SecurityUser currentUser) throws AuthenticationException {
        authService.changePassword(currentUser.getUser().getId(), userProfileDTO);

        return SuccessResponse.response(
                HttpStatus.OK,
                "Password changed successfully",
                null
        );
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String token, int maxAge) {
        ResponseCookie cookie = ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(maxAge)
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
