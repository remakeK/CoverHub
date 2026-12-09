package com.group.cover_hub.controller;

import com.group.cover_hub.model.dto.response.AccountResponse;
import com.group.cover_hub.model.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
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
}
