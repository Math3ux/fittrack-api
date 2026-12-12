package com.fittrack.api.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revokeToken(String token, Instant expiresAt) {
        limparExpirados();
        revokedTokens.put(token, expiresAt);
    }

    public boolean isRevoked(String token) {
        Instant exp = revokedTokens.get(token);
        if (exp == null) return false;
        if (exp.isBefore(Instant.now())) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }

    private void limparExpirados() {
        Instant agora = Instant.now();
        revokedTokens.entrySet().removeIf(entry -> entry.getValue().isBefore(agora));
    }
}