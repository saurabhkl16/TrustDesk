
package com.airtribe.trustdesk.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DemoTokenService {

    @Value("${trustdesk.auth.username}")
    private String configuredUsername;

    @Value("${trustdesk.auth.password}")
    private String configuredPassword;

    private final SecureRandom secureRandom = new SecureRandom();

    private final Map<String, String> activeTokens =
            new ConcurrentHashMap<>();

    public String authenticate(String username, String password) {

        if (!configuredUsername.equals(username)
                || !configuredPassword.equals(password)) {
            return null;
        }

        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        activeTokens.put(token, username);

        return token;
    }

    public boolean isValid(String token) {
        return token != null && activeTokens.containsKey(token);
    }

    public String getUsername(String token) {
        return activeTokens.get(token);
    }

    public void revokeToken(String token) {
        if (token != null) {
            activeTokens.remove(token);
        }
    }
}
