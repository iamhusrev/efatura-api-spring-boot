package com.efatura.service;

import com.efatura.model.dto.response.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EarsivApiClient apiClient;

    public TokenResponse login(String username, String password) {
        String token = apiClient.login(username, password);
        return new TokenResponse(token, username);
    }

    public TokenResponse loginWithTestCredentials() {
        Map<String, String> creds = apiClient.getTestCredentials();
        String username = creds.get("username");
        String password = creds.get("password");
        String token = apiClient.login(username, password);
        return new TokenResponse(token, username);
    }

    public void logout(String token) {
        apiClient.logout(token);
    }
}
