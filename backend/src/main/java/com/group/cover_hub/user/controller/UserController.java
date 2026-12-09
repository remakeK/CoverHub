package com.group.cover_hub.user.controller;

import com.group.cover_hub.user.dto.request.UpdateProfileInfoRequest;
import com.group.cover_hub.user.dto.response.AccountResponse;
import com.group.cover_hub.user.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public List<AccountResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{userId}")
    public ExtendedUserProfileResponse getUserProfileById(@PathVariable Long userId){
        return userService.getProfileById(userId);
    }

    @PatchMapping("/me")
    public ResponseEntity<String> updateProfile(@Valid @RequestBody UpdateProfileInfoRequest request){
        userService.updateProfileInfo(request);

        return ResponseEntity.ok("Профиль успешно обноввлен.");
    }
}
