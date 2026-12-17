package com.group.cover_hub.security.service;

import org.springframework.http.ResponseCookie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RefreshCookieService {
    private static final String COOKIE_NAME = "refreshToken";
    private final boolean secure;

    public RefreshCookieService(
            @Value("${app.security.refresh-cookie.secure}") boolean secure
    ) {
        this.secure = secure;
    }

    public ResponseCookie create(String refreshToken){
        return ResponseCookie
                .from(COOKIE_NAME, refreshToken)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofDays(7))
                .build();
    }

    public ResponseCookie clear(){
        return ResponseCookie
                .from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();
    }
}
