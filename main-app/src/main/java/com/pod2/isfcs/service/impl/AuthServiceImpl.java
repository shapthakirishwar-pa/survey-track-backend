package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.helper.exception.TokenRefreshException;
import com.pod2.isfcs.repository.RefreshTokenRepository;
import com.pod2.isfcs.repository.UserRepository;
import com.pod2.isfcs.dto.request.LoginRequestDTO;
import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.AuthData;
import com.pod2.isfcs.entity.RefreshToken;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.service.AuthService;
import com.pod2.isfcs.util.JwtService;
import com.pod2.isfcs.security.SecurityUser;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.security.sasl.AuthenticationException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private String createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS)) // 7-day expiry
                .build();

        RefreshToken saved = refreshTokenRepository.save(refreshToken);
        log.debug("Refresh token created for user: {}", user.getEmail());
        return saved.getToken();
    }

    private RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            log.warn("Refresh token expired for user: {}, token deleted",
                    token.getUser().getEmail());
            throw new TokenRefreshException();
        }
        return token;
    }

    @Override
    public AuthData login(LoginRequestDTO request) throws AuthenticationException {
        log.debug("Login attempt for email: {}", request.email());

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                ));

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        if (securityUser == null) {
            log.error("Authentication succeeded but SecurityUser is null for email: {}",
                    request.email());
            throw new AuthenticationException("Authentication failed: Invalid user details");
        }

        User user = securityUser.getUser();

        String accessToken = jwtService.generateToken(securityUser);
        String refreshToken = createRefreshToken(user);

        log.info("User {} logged in successfully", user.getEmail());

        return new AuthData(
                accessToken,
                refreshToken,
                user.getEmail(),
                user.getRole().name()
        );
    }

    @Override
    public void changePassword(Long userId, UpdateUserProfileDTO profileDTO) throws AuthenticationException {
        log.debug("Password change attempt for user ID: {}", userId);

        if (!(profileDTO.getConfirmPassword().equals(profileDTO.getNewPassword()))) {
            log.warn("Password change failed for user ID: {} - Passwords do not match", userId);
            throw new AuthenticationException("New password and confirmation password do not match");
        }

        User user = ServiceUtil.getUser(userId, userRepository);

        if (!passwordEncoder.matches(profileDTO.getOldPassword(), user.getPassword())) {
            log.warn("Password change failed for user ID: {} - Old password is incorrect", userId);
            throw new AuthenticationException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(profileDTO.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getEmail());
    }

    @Override
    public AuthData refreshAccessToken(String refreshTokenRequest) {
        log.debug("Token refresh attempt");

        AuthData authData = refreshTokenRepository.findByToken(refreshTokenRequest)
                .map(this::verifyExpiration)
                .map(refreshToken -> {
                    User user = refreshToken.getUser();
                    String newAccessToken = jwtService.generateToken(new SecurityUser(user));
                    log.debug("Access token refreshed for user: {}", user.getEmail());
                    return new AuthData(
                            newAccessToken,
                            refreshTokenRequest,
                            user.getEmail(),
                            user.getRole().name()
                    );
                })
                .orElseThrow(() -> {
                    log.warn("Token refresh failed - Refresh token not found");
                    return new TokenRefreshException();
                });

        log.info("Token refreshed successfully");
        return authData;
    }

    @Override
    public void logout(String refreshToken) {
        log.debug("Logout attempt with refresh token");
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresentOrElse(
                        token -> {
                            refreshTokenRepository.delete(token);
                            log.info("User {} logged out successfully", token.getUser().getEmail());
                        },
                        () -> {
                            log.warn("Logout attempt with invalid refresh token");
                            throw new TokenRefreshException();
                        }
                );
    }

    @Override
    public void logoutAllSessions(User user) {
        log.debug("Logout all sessions for user: {}", user.getEmail());

        refreshTokenRepository.deleteByUser(user);
        log.info("All sessions logged out for user: {}", user.getEmail());
    }
}