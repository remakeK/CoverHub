package com.group.cover_hub.user.service;

import com.group.cover_hub.user.dto.response.AccountResponse;
import com.group.cover_hub.user.dto.response.ExtendedUserProfileResponse;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.repository.UserRepository;
import com.group.cover_hub.cover.service.CoverService;
import com.group.cover_hub.common.service.CrudLookupService;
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
