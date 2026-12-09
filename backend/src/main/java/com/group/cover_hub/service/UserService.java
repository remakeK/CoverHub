package com.group.cover_hub.service;

import com.group.cover_hub.model.dto.response.AccountResponse;
import com.group.cover_hub.model.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.model.entity.User;
import com.group.cover_hub.repository.UserRepository;
import com.group.cover_hub.service.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final CrudLookupService crudLookupService;
    private final CoverService coverService;
    private final UserMapper userMapper;

    //для тестов, не использовать в проде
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

    public ExtendedUserProfileResponse getProfileById(Long userId){
        User user = crudLookupService.findUser(userId);
        Long coverCount = coverService.countPublishedCoversByUserId(userId);
        Long viewCount = coverService.getAllViews(userId);
        Long likeCount = coverService.getAllLikes(userId);

        return userMapper.toExtendedUserProfileResponse(
                user, coverCount, viewCount, likeCount
        );
    }
}
