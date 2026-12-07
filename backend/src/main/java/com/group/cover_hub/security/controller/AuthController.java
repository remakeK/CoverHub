package com.group.cover_hub.security.controller;

import com.group.cover_hub.model.dto.response.AccountResponse;
import com.group.cover_hub.security.dto.request.LoginRequest;
import com.group.cover_hub.security.dto.request.RegisterRequest;
import com.group.cover_hub.security.dto.response.TokenPair;
import com.group.cover_hub.security.service.AuthService;
import com.group.cover_hub.security.service.RefreshCookieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RefreshCookieService refreshCookieService;

    @GetMapping("/me")
    public AccountResponse getAccountInfo(){
        return authService.getAccountInfo();
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody @Valid LoginRequest request
    ){
        TokenPair tokens = authService.login(request.email(), request.password());
        ResponseCookie cookie = refreshCookieService.create(tokens.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of(
                        "accessToken", tokens.accessToken()
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ) {
        TokenPair tokens = authService.refresh(refreshToken);

        ResponseCookie cookie = refreshCookieService.create(tokens.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of(
                        "accessToken", tokens.accessToken()
                ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ){
        authService.logout(refreshToken);

        ResponseCookie cookie = refreshCookieService.clear();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }


    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody @Valid RegisterRequest request
    ) {
        authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Пользователь успешно зарегистрирован.");
    }
}
