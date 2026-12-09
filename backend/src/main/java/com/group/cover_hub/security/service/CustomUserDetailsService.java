package com.group.cover_hub.security.service;

import com.group.cover_hub.common.repository.UserRepository;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Пользователя с такой почтой не существует"
                ));

        return new CustomUserDetails(user);
    }
}