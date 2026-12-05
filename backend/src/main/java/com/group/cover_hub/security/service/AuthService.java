package com.group.cover_hub.security.service;

import com.group.cover_hub.exception.ResourceAlreadyExistsException;
import com.group.cover_hub.exception.UnauthorizedException;
import com.group.cover_hub.model.dto.response.AccountResponse;
import com.group.cover_hub.security.dto.request.RegisterRequest;
import com.group.cover_hub.model.entity.RefreshSession;
import com.group.cover_hub.model.entity.User;
import com.group.cover_hub.model.enums.UserRole;
import com.group.cover_hub.repository.RefreshSessionRepository;
import com.group.cover_hub.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshSessionRepository refreshSessionRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public ResponseEntity<Map<String, String>> login(String email, String password){
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException(
                    "INVALID_CREDENTIALS",
                    "Неверный email или пароль"
            );
        }

        String username = authentication.getName();
        User user = userRepository.findByEmail(username).
                orElseThrow(() -> new UnauthorizedException(
                "INVALID_CREDENTIALS",
                "Неверный email или пароль"
            )
        );

        String accessToken = jwtService.generateAccessToken(username);
        String refreshToken = jwtService.generateRefreshToken(username);
        RefreshSession session = new RefreshSession();
        session.setUser(user);
        session.setTokenHash(jwtService.hashToken(refreshToken));
        session.setCreatedAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusDays(7));
        session.setRevoked(false);

        refreshSessionRepository.save(session);


        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken
        ));
    }


    @Transactional
    public void logout(Map<String, String> tokens) {
        RefreshSession session = validateRefreshSession(
                tokens.get("refreshToken")
        );

        session.setRevoked(true);
        refreshSessionRepository.save(session);
    }

    public AccountResponse getAccountInfo(){
        User user = currentUserService.getCurrentUser();
        return new AccountResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getDescription(),
                user.getRole(),
                user.getCreatedAt()
        );
    }


    @Transactional
    public ResponseEntity<Map<String, String>> refresh(
            Map<String, String> tokens
    ) {
        RefreshSession session = validateRefreshSession(
                tokens.get("refreshToken")
        );

        String username = session.getUser().getEmail();

        String newAccessToken =
                jwtService.generateAccessToken(username);

        String newRefreshToken =
                jwtService.generateRefreshToken(username);

        session.setTokenHash(
                jwtService.hashToken(newRefreshToken)
        );

        session.setExpiresAt(LocalDateTime.now().plusDays(7));

        refreshSessionRepository.save(session);

        return ResponseEntity.ok(Map.of(
                "accessToken", newAccessToken,
                "refreshToken", newRefreshToken
        ));
    }

    public void register(RegisterRequest request){
        if(userRepository.findByEmail(request.email()).isPresent()){
            throw new ResourceAlreadyExistsException(
                    "email", "EMAIL_ALREADY_EXISTS", "Пользователь с такой почтой уже зарегистрирован"
            );
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.ROLE_USER);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.saveAndFlush(user);

        System.out.println(
                "REGISTER SAVED: id=" + savedUser.getId()
                        + ", email=" + savedUser.getEmail()
        );
    }

    private RefreshSession validateRefreshSession(String refreshToken) {
        if (refreshToken == null ||
                !jwtService.isValidRefreshToken(refreshToken)) {

            throw new UnauthorizedException(
                    "INVALID_REFRESH_TOKEN",
                    "Недействительный refresh token"
            );
        }

        String tokenHash = jwtService.hashToken(refreshToken);

        RefreshSession session = refreshSessionRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException(
                        "INVALID_REFRESH_TOKEN",
                        "Недействительный refresh token"
                ));

        if (session.isRevoked()) {
            throw new UnauthorizedException(
                    "REFRESH_SESSION_REVOKED",
                    "Сессия была отозвана"
            );
        }

        if (!session.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new UnauthorizedException(
                    "REFRESH_SESSION_EXPIRED",
                    "Срок действия сессии истёк"
            );
        }

        String username = jwtService
                .extractUsernameFromRefreshToken(refreshToken);

        if (!session.getUser().getEmail().equals(username)) {
            throw new UnauthorizedException(
                    "INVALID_REFRESH_TOKEN",
                    "Недействительный refresh token"
            );
        }

        return session;
    }

}
