package com.pod2.isfcs.service;

import com.pod2.isfcs.dto.request.LoginRequestDTO;
import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.AuthData;
import com.pod2.isfcs.entity.User;
import org.springframework.transaction.annotation.Transactional;

import javax.security.sasl.AuthenticationException;


public interface AuthService {
    AuthData login(LoginRequestDTO request) throws AuthenticationException;
    AuthData refreshAccessToken(String refreshTokenRequest);

    @Transactional
    void changePassword(Long userId, UpdateUserProfileDTO profileDTO) throws AuthenticationException;

    @Transactional
    void logout(String refreshToken);

    @Transactional
    void logoutAllSessions(User user);
}
