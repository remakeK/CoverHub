package com.group.cover_hub.service;

import com.group.cover_hub.model.dto.response.AccountResponse;
import com.group.cover_hub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<AccountResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new AccountResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getDescription(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();
    }
}
